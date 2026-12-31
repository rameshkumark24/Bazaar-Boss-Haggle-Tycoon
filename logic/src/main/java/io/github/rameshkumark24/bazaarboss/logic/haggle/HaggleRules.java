package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The haggle's rules, in one place (LLD §2.4): which offers may be made, and how the customer answers, buying
 * from a seller or selling to a buyer. {@link Side} mirrors every price rule, so each is written once.
 */
public final class HaggleRules {

    /** What an Inspect costs the customer mid-haggle, in points of patience (Q4, decided 2026-12-15). */
    public static final int INSPECT_PATIENCE = 1;

    private HaggleRules() {
    }

    /**
     * Null if the player may offer this price now; otherwise why not. It sits on the bazaar grid (K8). It's
     * better for the player than the price on the table, or it's Accept's job (HE-1). Offers only move toward
     * the deal (PRD F2): buying, never below your own last offer; selling, never above your own last price. And
     * buying, it's never more than your cash (DR2); selling has no cash limit.
     */
    public static Rejected refuseOffer(Visit visit, Haggle haggle, BazaarSteps steps, long offer, long cash) {
        Side side = Side.of(visit.direction());
        if (offer < 1) {
            return Rejected.TOO_LOW;
        }
        if (!steps.isOnGrid(offer)) {
            return Rejected.OFF_GRID;
        }
        long last = haggle.lastPlayerOffer();
        if (last >= 0 && side.better(offer, last)) {
            return side == Side.BUYING ? Rejected.TOO_LOW : Rejected.TOO_HIGH;
        }
        if (!side.better(offer, haggle.tablePrice())) {
            return Rejected.WORSE_THAN_TABLE;
        }
        return side == Side.BUYING && offer > cash ? Rejected.OVER_CASH : null;
    }

    /** Null if the player may take the price on the table now; otherwise why not: buying, past their cash (DR2). */
    public static Rejected refuseAccept(Visit visit, Haggle haggle, long cash) {
        return Side.of(visit.direction()) == Side.BUYING && haggle.tablePrice() > cash ? Rejected.OVER_CASH : null;
    }

    /**
     * Null if the player has room to buy what a seller brings; otherwise {@link Rejected#GODOWN_FULL} (HE-8). Selling
     * makes room, so it's never refused.
     */
    public static Rejected refuseBuying(Visit visit, boolean godownFull) {
        return Side.of(visit.direction()) == Side.BUYING && godownFull ? Rejected.GODOWN_FULL : null;
    }

    /**
     * The customer's answer to an offer {@link #refuseOffer} allowed (DR8, DR10, DR12). The round costs
     * patience, moves mood with the line that says why, and ends in a counter, a deal or a walk-away:
     * <ul>
     *   <li>a deal at the offer when it meets the line and is within a step of the table, or when patience
     *       runs out with the offer meeting the line (DR8);</li>
     *   <li>a walk-away when patience runs out short of the line, or when they're too upset;</li>
     *   <li>otherwise a counter: part of the gap toward the line, or toward the offer if it's past the line,
     *       rounded to a bazaar step on the customer's side, so never past the line (DR8). After "Last
     *       price?", the firm price holds: they don't counter below it (DR13).</li>
     * </ul>
     *
     * @param loved whether the customer loves the item's category (F3)
     */
    public static Response respond(Visit visit, Haggle haggle, PersonalityDef def, boolean loved, BazaarSteps steps,
            long offer) {
        Check.arg(steps.isOnGrid(offer), "an offer sits on the bazaar grid: ₹" + offer);
        Side side = Side.of(visit.direction());
        Personality personality = Personalities.of(def);
        long table = haggle.tablePrice();
        Judgement judgement = personality.judge(new Round(side, table, offer, haggle.lastPlayerOffer(),
                haggle.round(), loved));
        visit.mood = Math.max(-100, Math.min(100, visit.mood + judgement.moodDelta));
        visit.patience = Math.max(0, visit.patience - judgement.patienceCost);
        haggle.round++;
        haggle.add(new Offer(Party.PLAYER, offer, visit.mood, judgement.reasonId));
        boolean meetsLine = side.customerAgrees(offer, visit.walkAway());
        if (meetsLine && Side.gap(table, offer) <= steps.stepAt(table)) {
            return deal(visit, offer);
        }
        if (visit.patience == 0) {
            return meetsLine ? deal(visit, offer) : walk(visit, outOfPatienceLesson(side, judgement));
        }
        if (!meetsLine && personality.leavesAt(visit.mood)) {
            return walk(visit, tooFarLesson(side));
        }
        long counter = haggle.lastPriceUsed() ? table
                : toward(side, steps, table, side.worst(offer, visit.walkAway()), personality.concedeBp(visit.mood));
        if (!side.better(offer, counter)) {
            return deal(visit, offer);
        }
        haggle.add(new Offer(Party.CUSTOMER, counter, visit.mood, !side.better(counter, table)
                ? (side == Side.BUYING ? LineId.REASON_HOLDS : LineId.REASON_BUYER_HOLDS) : LineId.REASON_COUNTER));
        return Response.counter(counter);
    }

    /** The player takes the price on the table: a deal there, on the customer's side of the line by construction (DR8). */
    public static Response accept(Visit visit, Haggle haggle) {
        Check.state(Side.of(visit.direction()).customerAgrees(haggle.tablePrice(), visit.walkAway()),
                "the table price never passes the line (DR8)");
        return deal(visit, haggle.tablePrice());
    }

    /**
     * The player inspected the item, mid-haggle (Q4): the customer waits, for a point of patience. It isn't a round
     * or an offer, so mood and the table stay as they are. The last point ends the haggle: they walk away, with
     * its Lesson (HE-12). Which clue was found is {@code stock.Clues}'s.
     */
    public static Response inspected(Visit visit, Haggle haggle) {
        Check.state(visit.patience >= INSPECT_PATIENCE, "a customer still haggling has patience left");
        boolean last = inspectEndsHaggle(visit.patience);
        visit.patience -= INSPECT_PATIENCE;
        if (last) {
            return walk(visit, LineId.LESSON_INSPECTED);
        }
        return Response.counter(haggle.tablePrice());
    }

    /**
     * Whether an Inspect, with this much patience left, takes the customer's last point, so they leave (HE-12): what
     * {@link #inspected} does, and what Inspect warns of before the tap, through the view.
     */
    public static boolean inspectEndsHaggle(int patience) {
        return patience <= INSPECT_PATIENCE;
    }

    /** Null if the player may ask "Last price?" now; otherwise why not: it's once per haggle (DR13). */
    public static Rejected refuseLastPrice(Haggle haggle) {
        return haggle.lastPriceUsed() ? Rejected.ALREADY_USED : null;
    }

    /**
     * "Last price?" (DR13): the customer names a firm price, the player's to accept at once. It gives up the
     * personality's share of the gap between the table and their line, rounded on the customer's side, so it
     * never passes the line (HE-10). It's never better for the player than their own last offer: there, they'd
     * simply take that. It isn't a round, so it costs no patience (DR12 counts offers), and from now on their
     * counters hold at it.
     */
    public static Response lastPrice(Visit visit, Haggle haggle, PersonalityDef def, BazaarSteps steps) {
        Check.state(refuseLastPrice(haggle) == null, "\"Last price?\" is once per haggle (DR13)");
        long firm = promised(visit, haggle, steps, Personalities.of(def).lastPriceBp());
        haggle.lastPriceUsed = true;
        haggle.add(new Offer(Party.CUSTOMER, firm, visit.mood, LineId.REASON_LAST_PRICE));
        return Response.counter(firm);
    }

    /**
     * The player walks away (F2 AC7). Once per visit, the customer may call them back with a better price
     * (DR14): a counter, so the haggle goes on. Their chance is the personality's, scaled by the patience they
     * have left, so walking away late rarely brings them back; the rushed buyer never does (HE-3). Otherwise,
     * or when the better price rounds back to the table's, the haggle ends with a lesson (F2 AC8).
     *
     * @param rng the game's own, drawn only when a call-back is possible, so a replay draws the same
     */
    public static Response playerWalksAway(Visit visit, Haggle haggle, PersonalityDef def, BazaarSteps steps,
            Rng rng) {
        Side side = Side.of(visit.direction());
        Personality personality = Personalities.of(def);
        int chance = callBackChanceBp(personality, visit.patience, visit.patienceMax());
        if (!visit.calledBack && chance > 0 && rng.nextInt(Bp.WHOLE) < chance) {
            long better = promised(visit, haggle, steps, personality.callBackConcedeBp());
            if (side.better(better, haggle.tablePrice())) {
                visit.calledBack = true;
                haggle.add(new Offer(Party.CUSTOMER, better, visit.mood, LineId.REASON_CALL_BACK));
                return Response.counter(better);
            }
        }
        return walk(visit, side == Side.BUYING ? LineId.LESSON_YOU_WALKED : LineId.LESSON_YOU_WALKED_SELLING);
    }

    /**
     * The chance of a call-back, in basis points: the personality's own, times the share of the patience they
     * arrived with that's left (HE-3).
     */
    static int callBackChanceBp(Personality personality, int patience, int patienceMax) {
        return (int) ((long) personality.callBackChanceBp() * Math.min(patience, patienceMax) / patienceMax);
    }

    /** The word under the face, for a mood. */
    public static String moodWordId(PersonalityDef def, int mood) {
        return Personalities.of(def).moodWordId(mood);
    }

    /**
     * Why the game can't play a personality, or nothing, for the content validator (TRD §4.11): no rules for its
     * id, or a number its rules read that's missing or out of their range; then its lines: a moment it can reach
     * with none (Phase 26). Content that passes never trips a rule's own check the first time a customer is served.
     *
     * @param pack whose regulars may have this personality: they greet the player in its words (Phase 27)
     */
    public static List<String> contentProblems(PersonalityDef def, ContentPack pack) {
        List<String> problems = Personalities.problems(def);
        return problems.isEmpty() ? Dialogue.problems(def, Personalities.of(def), pack) : problems;
    }

    /**
     * Why customers of this type can't be served: their personality doesn't trade the way they do. Nothing if
     * they can, or if the personality itself has problems ({@link #contentProblems(PersonalityDef, ContentPack)} says
     * those).
     */
    public static List<String> contentProblems(CustomerTypeDef type, PersonalityDef def) {
        if (!Personalities.problems(def).isEmpty()) {
            return Collections.emptyList();
        }
        Personality personality = Personalities.of(def);
        List<String> problems = new ArrayList<>();
        if (type.sells() && !personality.plays(Direction.SELLS)) {
            problems.add("sells to the player, but " + def.id() + " only buys: make \"sells\" false, or pick a"
                    + " personality who sells");
        }
        if (type.buys() && !personality.plays(Direction.BUYS)) {
            problems.add("buys from the player, but " + def.id() + " only sells: make \"buys\" false, or pick a"
                    + " personality who buys");
        }
        return problems;
    }

    /**
     * The table price moved {@code bp} of the way to {@code target}, rounded onto the grid on the customer's side.
     * A target on the customer's side of the line gives a price there too, after rounding (DR8, HE-10).
     */
    private static long toward(Side side, BazaarSteps steps, long table, long target, int bp) {
        return side.roundForCustomer(steps, side.towardPlayer(table, Money.applyBp(Side.gap(table, target), bp)));
    }

    /**
     * A price the customer promises (DR13, DR14): {@code bp} of the way from the table to their line, and never
     * better for the player than the player's own last offer.
     */
    private static long promised(Visit visit, Haggle haggle, BazaarSteps steps, int bp) {
        Side side = Side.of(visit.direction());
        long price = toward(side, steps, haggle.tablePrice(), visit.walkAway(), bp);
        long last = haggle.lastPlayerOffer();
        return last >= 0 ? side.worst(price, last) : price;
    }

    /**
     * Why the customer left when the last of their patience ran out short of their line (F2 AC8). A first offer or
     * an insult was too far from their price: start nearer it. Otherwise the player was moving, too slowly: bigger
     * moves close a deal sooner (Phase 12a, when the rushed buyer came to take one counter).
     */
    private static String outOfPatienceLesson(Side side, Judgement judgement) {
        String reason = judgement.reasonId;
        boolean tooFar = reason.equals(LineId.REASON_FIRST_OFFER) || reason.equals(LineId.REASON_INSULT)
                || reason.equals(LineId.REASON_INSULT_LOVED);
        return tooFar ? tooFarLesson(side) : LineId.LESSON_OUT_OF_PATIENCE;
    }

    /** An offer too far from the customer's price: buying, too low; selling, too high. */
    private static String tooFarLesson(Side side) {
        return side == Side.BUYING ? LineId.LESSON_INSULTED : LineId.LESSON_ASKED_TOO_MUCH;
    }

    private static Response deal(Visit visit, long price) {
        Check.state(Side.of(visit.direction()).customerAgrees(price, visit.walkAway()), "no deal past the line (DR8)");
        visit.status = VisitStatus.DONE;
        return Response.deal(price);
    }

    private static Response walk(Visit visit, String lessonLineId) {
        visit.status = VisitStatus.LEFT;
        return Response.walk(lessonLineId);
    }
}
