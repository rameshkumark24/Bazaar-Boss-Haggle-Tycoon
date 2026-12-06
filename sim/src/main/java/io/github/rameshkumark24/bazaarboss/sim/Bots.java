package io.github.rameshkumark24.bazaarboss.sim;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The seven habits of DR11 and HE-3, each played the same way buying and selling (the {@link Table} mirrors
 * the prices). The first five are F3 AC1's; the walker and the last-price bot try the two shortcuts a player
 * finds next: walking away for the call-back (DR14), and asking "Last price?" first (DR13).
 */
final class Bots {

    /** The tournament's bots, in the report's order. */
    static final List<Bot> ALL = Collections.unmodifiableList(Arrays.asList(
            new Lowballer(), new Creeper(), new Splitter(), new Impatient(), new Honest(), new Walker(),
            new LastPriceFirst()));

    private Bots() {
    }

    static Bot byId(String id) {
        for (Bot bot : ALL) {
            if (bot.id().equals(id)) {
                return bot;
            }
        }
        throw new IllegalArgumentException("no bot " + id);
    }

    /** Opens with an insult, 60% past the customer's price, then gives up a tenth of the gap a round. */
    static final class Lowballer implements Bot {
        static final int OPENING_BP = 6_000;
        static final int MOVE_BP = 1_000;

        @Override
        public String id() {
            return "lowballer";
        }

        @Override
        public Move next(Table t) {
            if (t.lastOffer < 0) {
                return Move.offerOrAccept(t.legal(t.side.shareTowardPlayer(t.price, OPENING_BP)));
            }
            return Move.offerOrAccept(t.legal(t.toward(t.lastOffer, MOVE_BP)));
        }
    }

    /** Opens at the bigger quick chip, then creeps one bazaar step a round. */
    static final class Creeper implements Bot {
        @Override
        public String id() {
            return "creeper";
        }

        @Override
        public Move next(Table t) {
            if (t.lastOffer < 0) {
                return Move.offerOrAccept(t.legal(t.chip(25)));
            }
            return Move.offerOrAccept(t.legal(t.stepFrom(t.lastOffer)));
        }
    }

    /** Opens at the bigger quick chip, then splits the difference every round. */
    static final class Splitter implements Bot {
        @Override
        public String id() {
            return "splitter";
        }

        @Override
        public Move next(Table t) {
            if (t.lastOffer < 0) {
                return Move.offerOrAccept(t.legal(t.chip(25)));
            }
            long half = t.toward(t.lastOffer, 5_000);
            return Move.offerOrAccept(t.legal(half == t.lastOffer ? t.stepFrom(t.lastOffer) : half));
        }
    }

    /** One small quick offer, then takes whatever comes back. */
    static final class Impatient implements Bot {
        @Override
        public String id() {
            return "impatient";
        }

        @Override
        public Move next(Table t) {
            return t.lastOffer < 0 ? Move.offerOrAccept(t.legal(t.chip(10))) : Move.ACCEPT;
        }
    }

    /** Takes the first price: no haggling at all. */
    static final class Honest implements Bot {
        @Override
        public String id() {
            return "honest";
        }

        @Override
        public Move next(Table t) {
            return Move.ACCEPT;
        }
    }

    /** Walks away at once and waits for the call-back; takes it if it comes (HE-3). */
    static final class Walker implements Bot {
        @Override
        public String id() {
            return "walker";
        }

        @Override
        public Move next(Table t) {
            return t.calledBack ? Move.ACCEPT : Move.WALK;
        }
    }

    /** Asks "Last price?" first, and takes the firm price (HE-3). */
    static final class LastPriceFirst implements Bot {
        @Override
        public String id() {
            return "last-price-first";
        }

        @Override
        public Move next(Table t) {
            return t.lastPriceAvailable ? Move.LAST_PRICE : Move.ACCEPT;
        }
    }
}
