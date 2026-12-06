package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The haggle's rules, in one place (LLD §2.4): which offers may be made, and how the customer answers. The
 * slice haggles with walk-in sellers only, so the player is always buying; selling arrives in Phase 9.
 */
public final class HaggleRules {

    private HaggleRules() {
    }

    /**
     * Null if the player may offer this price now; otherwise why not. An offer must be better for the player
     * than the price on the table, or it's Accept's job (HE-1); it can't be more than their cash (DR2); and
     * offers only rise, so it can't be below their own last offer.
     */
    public static Rejected refuseOffer(Visit visit, Haggle haggle, long offer, long cash) {
        Check.state(visit.direction() == Direction.SELLS, "selling to customers arrives in Phase 9");
        if (offer < 1 || offer < haggle.lastPlayerOffer()) {
            return Rejected.TOO_LOW;
        }
        if (offer >= haggle.tablePrice()) {
            return Rejected.WORSE_THAN_TABLE;
        }
        return offer > cash ? Rejected.OVER_CASH : null;
    }

    /** Null if the player may take the price on the table now; otherwise why not (DR2). */
    public static Rejected refuseAccept(Haggle haggle, long cash) {
        return haggle.tablePrice() > cash ? Rejected.OVER_CASH : null;
    }

    /**
     * The customer's answer to an offer {@link #refuseOffer} allowed (DR8, DR10, DR12). The round costs
     * patience, moves mood with the line that says why, and ends in a counter, a deal or a walk-away:
     * <ul>
     *   <li>a deal at the offer when it meets the line and is within a step of the table, or when patience
     *       runs out with the offer meeting the line (DR8);</li>
     *   <li>a walk-away when patience runs out below the line, or when they're too upset;</li>
     *   <li>otherwise a counter: part of the gap toward the higher of the offer and the line, rounded up to a
     *       bazaar step, so never past the line (DR8).</li>
     * </ul>
     */
    public static Response respond(Visit visit, Haggle haggle, PersonalityDef def, BazaarSteps steps, long offer) {
        Check.arg(steps.isOnGrid(offer), "an offer sits on the bazaar grid: ₹" + offer);
        Personality personality = Personalities.of(def);
        long table = haggle.tablePrice();
        Judgement judgement = personality.judge(table, offer, haggle.lastPlayerOffer());
        visit.mood = Math.max(-100, Math.min(100, visit.mood + judgement.moodDelta));
        visit.patience = Math.max(0, visit.patience - judgement.patienceCost);
        haggle.round++;
        haggle.add(new Offer(Party.PLAYER, offer, visit.mood, judgement.reasonId));
        boolean meetsLine = offer >= visit.walkAway();
        if (meetsLine && table - offer <= steps.stepAt(table)) {
            return deal(visit, offer);
        }
        if (visit.patience == 0) {
            return meetsLine ? deal(visit, offer) : walk(visit, LineId.LESSON_OUT_OF_PATIENCE);
        }
        if (!meetsLine && personality.leavesAt(visit.mood)) {
            return walk(visit, LineId.LESSON_INSULTED);
        }
        long target = Math.max(offer, visit.walkAway());
        long counter = steps.ceil(table - Money.applyBp(table - target, personality.concedeBp(visit.mood)));
        if (counter <= offer) {
            return deal(visit, offer);
        }
        haggle.add(new Offer(Party.CUSTOMER, counter, visit.mood,
                counter < table ? LineId.REASON_COUNTER : LineId.REASON_HOLDS));
        return Response.counter(counter);
    }

    /** The player takes the price on the table: a deal there, at or above the line by construction (DR8). */
    public static Response accept(Visit visit, Haggle haggle) {
        Check.state(haggle.tablePrice() >= visit.walkAway(), "the table price never passes the line (DR8)");
        return deal(visit, haggle.tablePrice());
    }

    /** The player walks away. Without the call-back (Phase 9), the haggle simply ends, with a lesson (F2 AC8). */
    public static Response playerWalksAway(Visit visit) {
        return walk(visit, LineId.LESSON_YOU_WALKED);
    }

    /** The word under the face, for a mood. */
    public static String moodWordId(PersonalityDef def, int mood) {
        return Personalities.of(def).moodWordId(mood);
    }

    /**
     * Why the game can't play a personality, or nothing, for the content validator (TRD §4.11): no rules for its
     * id, or a number its rules read that's missing or out of their range. Content that passes never trips a
     * rule's own check the first time a customer is served.
     */
    public static List<String> contentProblems(PersonalityDef def) {
        return Personalities.problems(def);
    }

    /**
     * Why customers of this type can't be served: their personality doesn't trade the way they do. Nothing if
     * they can, or if the personality itself has problems ({@link #contentProblems(PersonalityDef)} says those).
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

    private static Response deal(Visit visit, long price) {
        Check.state(price >= visit.walkAway(), "no deal past the line (DR8)");
        visit.status = VisitStatus.DONE;
        return Response.deal(price);
    }

    private static Response walk(Visit visit, String lessonLineId) {
        visit.status = VisitStatus.LEFT;
        return Response.walk(lessonLineId);
    }
}
