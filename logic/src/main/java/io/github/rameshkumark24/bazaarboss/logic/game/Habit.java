package io.github.rameshkumark24.bazaarboss.logic.game;

/**
 * A habit, played the same way against everyone (DR11): one move a turn, from what's on the table. The
 * simulator's tournament and the haggle lab play the same habits (moved here from {@code sim} in Phase 11;
 * LLD §5).
 */
public interface Habit {

    /** The name in the report and the lab. */
    String id();

    Move next(HabitTable table);

    /** One move: an offer at a price, Accept, "Last price?", or Walk away. */
    final class Move {

        /** What the move is. */
        public enum Kind {
            OFFER,
            ACCEPT,
            LAST_PRICE,
            WALK
        }

        static final Move ACCEPT = new Move(Kind.ACCEPT, -1);
        static final Move LAST_PRICE = new Move(Kind.LAST_PRICE, -1);
        static final Move WALK = new Move(Kind.WALK, -1);

        final Kind kind;
        final long price;

        private Move(Kind kind, long price) {
            this.kind = kind;
            this.price = price;
        }

        /** An offer at this price; when the rules would take none, the habit accepts instead. */
        static Move offerOrAccept(long legalPrice) {
            return legalPrice < 0 ? ACCEPT : new Move(Kind.OFFER, legalPrice);
        }

        public Kind kind() {
            return kind;
        }

        /** An offer's price; −1 for any other move. */
        public long price() {
            return price;
        }
    }
}
