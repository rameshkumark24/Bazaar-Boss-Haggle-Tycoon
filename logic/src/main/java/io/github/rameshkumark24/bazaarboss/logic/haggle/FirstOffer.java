package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;

/**
 * The price the game suggests before the player's first offer: where the slider starts (PRD F2; BUILD-PLAN K54;
 * Phase 30b). It never loses against the market price, so a new player who only taps Offer isn't led into a loss.
 */
final class FirstOffer {

    /** The bigger quick offer: this far from the customer's price, on the player's side. */
    private static final int CHIP_PERCENT = 25;

    private FirstOffer() {
    }

    /**
     * The better for the player of two prices: the bigger quick offer, and the market price. Held inside what they may
     * offer: short of cash, that's all they can pay, never ₹1. Every price here is on the bazaar grid (K8).
     * <ul>
     *   <li>With patience for one offer left, it's the stop nearest the customer's price instead, so Offer straight away
     *       never loses them (Phase 12a).</li>
     *   <li>It's never a lowball that costs reputation ({@link BadFaith#fairFrom}): a collector's loved item can start
     *       above the market price for that.</li>
     * </ul>
     *
     * @param fairFrom the least an offer can be without costing reputation, or 0
     * @param min the slider's lowest stop
     * @param max its highest
     */
    static long suggested(Visit visit, long table, long marketPrice, long fairFrom, BazaarSteps steps, long min,
            long max) {
        Side side = Side.of(visit.direction());
        if (visit.patience() <= 1) {
            return side == Side.BUYING ? max : min;
        }
        long chip = QuickButtons.priceFor(side, side == Side.BUYING ? -CHIP_PERCENT : CHIP_PERCENT, table, steps);
        long start = side.best(chip, side.roundForPlayer(steps, marketPrice));
        if (side == Side.BUYING) {
            start = Math.max(start, fairFrom);
        }
        return Math.max(min, Math.min(max, start));
    }
}
