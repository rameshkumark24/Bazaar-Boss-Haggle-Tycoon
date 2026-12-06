package io.github.rameshkumark24.bazaarboss.sim;

/** A habit, played the same way against everyone (DR11): one move a turn, from what's on the table. */
interface Bot {

    /** The name in the report. */
    String id();

    Move next(Table table);

    /** One move: an offer at a price, Accept, "Last price?", or Walk away. */
    final class Move {

        enum Kind {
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

        /** An offer at this price; when the rules would take none, the bot accepts instead. */
        static Move offerOrAccept(long legalPrice) {
            return legalPrice < 0 ? ACCEPT : new Move(Kind.OFFER, legalPrice);
        }
    }
}
