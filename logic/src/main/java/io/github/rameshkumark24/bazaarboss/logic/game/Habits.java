package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The seven habits of DR11 and HE-3, each played the same way buying and selling (the {@link HabitTable}
 * mirrors the prices). The first five are F3 AC1's; the walker and the last-price habit try the two shortcuts a
 * player finds next: walking away for the call-back (DR14), and asking "Last price?" first (DR13). They were
 * the simulator's bots until Phase 11, when the haggle lab needed the very same ones.
 */
public final class Habits {

    /** Every habit, in the tournament report's order. */
    public static final List<Habit> ALL = Collections.unmodifiableList(Arrays.<Habit>asList(
            new Lowballer(), new Creeper(), new Splitter(), new Impatient(), new Honest(), new Walker(),
            new LastPriceFirst()));

    private Habits() {
    }

    public static Habit byId(String id) {
        for (Habit habit : ALL) {
            if (habit.id().equals(id)) {
                return habit;
            }
        }
        throw new IllegalArgumentException("no habit " + id);
    }

    /**
     * The habit's next move at the haggle that's open in this game, seeing only what a player sees ({@link HabitTable}):
     * for the simulator's whole days (F11 AC4; Phase 20). Its cash may not cover the move, which the command refuses.
     */
    public static Habit.Move nextIn(Game game, Habit habit) {
        Haggle haggle = game.state().day().haggle();
        Check.arg(haggle != null, "a habit moves at an open haggle");
        return habit.next(new HabitTable(game.state().day().visit(haggle.visitId()), haggle, game.pack().steps()));
    }

    /** Opens with an insult, 60% past the customer's price, then gives up a tenth of the gap a round. */
    static final class Lowballer implements Habit {
        static final int OPENING_BP = 6_000;
        static final int MOVE_BP = 1_000;

        @Override
        public String id() {
            return "lowballer";
        }

        @Override
        public Move next(HabitTable t) {
            if (t.lastOffer < 0) {
                return Move.offerOrAccept(t.legal(t.side.shareTowardPlayer(t.price, OPENING_BP)));
            }
            return Move.offerOrAccept(t.legal(t.toward(t.lastOffer, MOVE_BP)));
        }
    }

    /** Opens at the bigger quick chip, then creeps one bazaar step a round. */
    static final class Creeper implements Habit {
        @Override
        public String id() {
            return "creeper";
        }

        @Override
        public Move next(HabitTable t) {
            if (t.lastOffer < 0) {
                return Move.offerOrAccept(t.legal(t.chip(25)));
            }
            return Move.offerOrAccept(t.legal(t.stepFrom(t.lastOffer)));
        }
    }

    /** Opens at the bigger quick chip, then splits the difference every round. */
    static final class Splitter implements Habit {
        @Override
        public String id() {
            return "splitter";
        }

        @Override
        public Move next(HabitTable t) {
            if (t.lastOffer < 0) {
                return Move.offerOrAccept(t.legal(t.chip(25)));
            }
            long half = t.toward(t.lastOffer, 5_000);
            return Move.offerOrAccept(t.legal(half == t.lastOffer ? t.stepFrom(t.lastOffer) : half));
        }
    }

    /** One small quick offer, then takes whatever comes back. */
    static final class Impatient implements Habit {
        @Override
        public String id() {
            return "impatient";
        }

        @Override
        public Move next(HabitTable t) {
            return t.lastOffer < 0 ? Move.offerOrAccept(t.legal(t.chip(10))) : Move.ACCEPT;
        }
    }

    /** Takes the first price: no haggling at all. */
    static final class Honest implements Habit {
        @Override
        public String id() {
            return "honest";
        }

        @Override
        public Move next(HabitTable t) {
            return Move.ACCEPT;
        }
    }

    /** Walks away at once and waits for the call-back; takes it if it comes (HE-3). */
    static final class Walker implements Habit {
        @Override
        public String id() {
            return "walker";
        }

        @Override
        public Move next(HabitTable t) {
            return t.calledBack ? Move.ACCEPT : Move.WALK;
        }
    }

    /** Asks "Last price?" first, and takes the firm price (HE-3). */
    static final class LastPriceFirst implements Habit {
        @Override
        public String id() {
            return "last-price-first";
        }

        @Override
        public Move next(HabitTable t) {
            return t.lastPriceAvailable ? Move.LAST_PRICE : Move.ACCEPT;
        }
    }
}
