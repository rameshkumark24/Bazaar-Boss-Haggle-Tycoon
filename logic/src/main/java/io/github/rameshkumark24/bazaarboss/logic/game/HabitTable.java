package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.QuickButtons;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;

/**
 * What a habit sees of a haggle: what a player sees on the screen, and nothing more. The walk-away price isn't
 * here (DR7), so a habit plays as a player does.
 */
public final class HabitTable {

    final Side side;
    final BazaarSteps steps;
    /** The customer's price now. */
    final long price;
    /** The player's own last price, or −1 before the first. */
    final long lastOffer;
    final boolean lastPriceAvailable;
    final boolean calledBack;

    HabitTable(Visit visit, Haggle haggle, BazaarSteps steps) {
        this.side = Side.of(visit.direction());
        this.steps = steps;
        this.price = haggle.tablePrice();
        this.lastOffer = haggle.lastPlayerOffer();
        this.lastPriceAvailable = !haggle.lastPriceUsed();
        this.calledBack = visit.calledBack();
    }

    boolean firstMove() {
        return lastOffer < 0 && lastPriceAvailable && !calledBack;
    }

    /** A quick chip's price: −10% or −25% buying, +10% or +25% selling (F2 AC10). */
    long chip(int percent) {
        return QuickButtons.priceFor(side, side == Side.BUYING ? -percent : percent, price, steps);
    }

    /** {@code bp} of the way from the player's last price to the customer's, on the grid in the player's favour. */
    long toward(long from, int bp) {
        long moved = side.towardCustomer(from, Money.applyBp(Side.gap(from, price), bp));
        return side.roundForPlayer(steps, moved);
    }

    /** One bazaar step from the player's last price toward the customer's. */
    long stepFrom(long from) {
        return side == Side.BUYING ? steps.next(from) : steps.previous(from);
    }

    /**
     * The price a habit means to offer, made one the rules take: on the grid, never back past its own last price
     * (offers only move toward the deal, PRD F2), and better for the player than the table; −1 when nothing
     * is, and Accept is the only way forward.
     */
    long legal(long wanted) {
        long price = side.roundForPlayer(steps, Math.max(1, wanted));
        if (lastOffer >= 0) {
            price = side.worst(price, lastOffer);
        }
        return side.better(price, this.price) ? price : -1;
    }
}
