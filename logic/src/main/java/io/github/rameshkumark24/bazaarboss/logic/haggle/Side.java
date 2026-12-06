package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;

/**
 * Which side of the table the player is on, and so which way every price rule points (PRD F2). Buying from a
 * seller, a lower price is better for the player, the seller won't go below their walk-away price, and the
 * player's offers only rise. Selling to a buyer, each of those is mirrored. The rules ask this, so no rule is
 * written twice.
 */
public enum Side {
    /** The customer sells; the player buys. */
    BUYING,
    /** The customer buys; the player sells. */
    SELLING;

    /** The player's side, for a customer who trades this way. */
    public static Side of(Direction customer) {
        return customer == Direction.SELLS ? BUYING : SELLING;
    }

    /** Whether {@code a} is better for the player than {@code b}: lower when buying, higher when selling. */
    public boolean better(long a, long b) {
        return this == BUYING ? a < b : a > b;
    }

    /** The better of two prices for the player. */
    public long best(long a, long b) {
        return better(a, b) ? a : b;
    }

    /** The worse of two prices for the player: the customer's choice. */
    public long worst(long a, long b) {
        return better(a, b) ? b : a;
    }

    /**
     * Whether the customer would deal at this price: a seller at or above their walk-away price, a buyer at or
     * below it (DR8).
     */
    public boolean customerAgrees(long price, long walkAway) {
        return !better(price, walkAway);
    }

    /** A price moved this far in the player's favour. */
    public long towardPlayer(long price, long amount) {
        return this == BUYING ? Money.subtract(price, amount) : Money.add(price, amount);
    }

    /** A price moved this far in the customer's favour. */
    public long towardCustomer(long price, long amount) {
        return towardPlayer(price, -amount);
    }

    /** The price this share of itself away from {@code price}, in the player's favour: 10% under, or over. */
    public long shareTowardPlayer(long price, int bp) {
        return Money.applyBp(price, this == BUYING ? Bp.WHOLE - bp : Bp.WHOLE + bp);
    }

    /** Onto the bazaar grid on the customer's side: up for a seller, down for a buyer, so never past their line. */
    public long roundForCustomer(BazaarSteps steps, long price) {
        return this == BUYING ? steps.ceil(price) : steps.floor(price);
    }

    /** Onto the bazaar grid in the player's favour: down when buying, up when selling (F2 AC10). */
    public long roundForPlayer(BazaarSteps steps, long price) {
        return this == BUYING ? steps.floor(price) : steps.ceil(price);
    }

    /**
     * The grid price one step past this one in the player's favour, or −1 when buying from ₹0, where there's
     * none.
     */
    public long stepTowardPlayer(BazaarSteps steps, long price) {
        if (this == BUYING) {
            return price < 1 ? -1 : steps.previous(price);
        }
        return steps.next(price);
    }

    /** How far apart two prices are, whichever is higher. */
    public static long gap(long a, long b) {
        return Math.abs(Money.subtract(a, b));
    }
}
