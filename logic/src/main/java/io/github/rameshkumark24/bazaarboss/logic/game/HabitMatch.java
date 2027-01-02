package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.haggle.BadFaith;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;

/**
 * One haggle, one habit, through the real rules, exactly as {@code HaggleCommands} calls them; and the seeded
 * customer it's played against. The habit's cash never limits it: the tournament and the lab measure the habit,
 * not the purse. The simulator's {@code Match} until Phase 11.
 */
public final class HabitMatch {

    /** More than any patience allows: a haggle still open after this many moves is a bug, not a result. */
    public static final int MAX_MOVES = 100;
    static final long CASH = Long.MAX_VALUE / 4;

    private HabitMatch() {
    }

    /** How a haggle ended: at a price, or with no deal (−1); and whether the player dealt in bad faith (DR22). */
    public static final class Result {
        private final long price;
        private final boolean badFaith;
        private final int moves;

        Result(long price, boolean badFaith, int moves) {
            this.price = price;
            this.badFaith = badFaith;
            this.moves = moves;
        }

        /** The deal's price, or −1. */
        public long price() {
            return price;
        }

        public boolean badFaith() {
            return badFaith;
        }

        public int moves() {
            return moves;
        }

        public boolean deal() {
            return price >= 0;
        }
    }

    /** Told after each move, with the haggle as the customer's answer left it: the lab's rounds. */
    interface Observer {
        void moved(Habit.Move move, Response response, Visit visit, Haggle haggle);
    }

    /**
     * Plays the visit to its end.
     *
     * @param loved whether the customer loves the item's category (F3)
     * @param worth the item's market price, which no lowball that costs reputation reaches (DR22)
     * @param callBack the game's randomness, for the call-back's draw (DR14)
     */
    public static Result play(Habit habit, Visit visit, PersonalityDef personality, boolean loved, long worth,
            BazaarSteps steps, Rng callBack) {
        return play(habit, visit, personality, loved, worth, steps, callBack, null);
    }

    static Result play(Habit habit, Visit visit, PersonalityDef personality, boolean loved, long worth,
            BazaarSteps steps, Rng callBack, Observer observer) {
        Haggle haggle = VisitFactory.openHaggle(visit);
        for (int move = 1; move <= MAX_MOVES; move++) {
            Habit.Move next = habit.next(new HabitTable(visit, haggle, steps));
            Response response = answer(habit, next, visit, haggle, personality, loved, steps, callBack);
            if (observer != null) {
                observer.moved(next, response, visit, haggle);
            }
            if (response.kind() == Response.Kind.DEAL) {
                return new Result(response.price(), BadFaith.in(visit, haggle, worth, steps), move);
            }
            if (response.kind() == Response.Kind.WALK) {
                return new Result(-1, BadFaith.in(visit, haggle, worth, steps), move);
            }
        }
        throw new IllegalStateException(habit.id() + "'s haggle never ended: patience must count rounds (DR12)");
    }

    /**
     * The customer for this seed: a seller as the game draws one, or a buyer for an item in the seed's
     * condition, their walk-away price drawn from the same seed (DR6). At the middle of the reputation meter,
     * before bohni, so only the habit differs.
     */
    public static Visit customer(ContentPack pack, CustomerTypeDef type, Direction direction, ItemDef item,
            long seed) {
        PersonalityDef personality = pack.personality(type.personalityId());
        if (direction == Direction.SELLS) {
            Visit seller = VisitFactory.walkInSeller(1, type, personality, item, pack.tuning(), pack.steps(),
                    Rng.seeded(seed), Tuning.REPUTATION_MIDDLE);
            if (seller.brings().condition() != condition(item, seed)) {
                throw new IllegalStateException("the seller's condition is drawn as VisitFactory draws it");
            }
            return seller;
        }
        Rng rng = Rng.seeded(seed);
        int condition = item.conditionMin() + rng.nextInt(item.conditionMax() - item.conditionMin() + 1);
        return VisitFactory.buyer(1, type, personality, item, condition, 1, pack.tuning(), pack.steps(), rng,
                Tuning.REPUTATION_MIDDLE, false);
    }

    /** The item's condition for this seed: a seller's, as VisitFactory draws it, or a buyer's item's. */
    public static int condition(ItemDef item, long seed) {
        return item.conditionMin() + Rng.seeded(seed).nextInt(item.conditionMax() - item.conditionMin() + 1);
    }

    /** The randomness for this seed's call-back draw (DR14): the same for every habit. */
    public static Rng callBack(long seed) {
        return Rng.seeded(seed * 7_919 + 17);
    }

    private static Response answer(Habit habit, Habit.Move move, Visit visit, Haggle haggle,
            PersonalityDef personality, boolean loved, BazaarSteps steps, Rng callBack) {
        switch (move.kind) {
            case ACCEPT:
                return HaggleRules.accept(visit, haggle);
            case LAST_PRICE:
                check(habit, HaggleRules.refuseLastPrice(haggle), "asked for the last price");
                return HaggleRules.lastPrice(visit, haggle, personality, steps);
            case WALK:
                return HaggleRules.playerWalksAway(visit, haggle, personality, steps, callBack);
            case OFFER:
                check(habit, HaggleRules.refuseOffer(visit, haggle, steps, move.price, CASH),
                        "offered " + move.price);
                return HaggleRules.respond(visit, haggle, personality, loved, steps, move.price);
            default:
                throw new IllegalStateException("no move " + move.kind);
        }
    }

    /** A habit only makes moves the screen would allow: a refused one is a bug in the habit. */
    private static void check(Habit habit, Rejected refused, String what) {
        if (refused != null) {
            throw new IllegalStateException(habit.id() + " " + what + ", which the rules refuse: " + refused);
        }
    }
}
