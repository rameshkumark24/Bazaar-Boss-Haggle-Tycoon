package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;

/**
 * One offer, as a personality judges it (DR10): which side the player is on, the price on the table, the
 * offer, the player's last one, how many rounds came before, and whether the customer loves the item (F3).
 * Every distance is measured the same way buying or selling, so a personality's rules are written once.
 */
final class Round {

    final Side side;
    final long table;
    final long offer;
    /** The player's offer before this one, or −1 for their first. */
    final long lastPlayerOffer;
    /** Rounds played before this one (DR12). */
    final int before;
    final boolean loved;

    Round(Side side, long table, long offer, long lastPlayerOffer, int before, boolean loved) {
        this.side = side;
        this.table = table;
        this.offer = offer;
        this.lastPlayerOffer = lastPlayerOffer;
        this.before = before;
        this.loved = loved;
    }

    boolean first() {
        return lastPlayerOffer < 0;
    }

    /** Whether the offer is further than this share of the table price from it, in the player's favour. */
    boolean beyond(int gapBp) {
        return side.better(offer, side.shareTowardPlayer(table, gapBp));
    }

    /** Whether the offer moved toward the deal by less than this share of the table price. Never on the first. */
    boolean movedLessThan(int bp) {
        return !first() && Side.gap(offer, lastPlayerOffer) < Money.applyBp(table, bp);
    }
}
