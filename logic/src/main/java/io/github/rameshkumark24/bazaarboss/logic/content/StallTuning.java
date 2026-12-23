package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The stall and its day (PRD F6, DR40), all [A]: its display slots, and how many it has as a shop (F7; Phase
 * 19), how many customers a day plans, and how many wait at the stall at once.
 */
public final class StallTuning {

    private final int displaySlots;
    private final int shopDisplaySlots;
    private final int customersMin;
    private final int customersMax;
    private final int waitingAtOnce;

    public StallTuning(int displaySlots, int shopDisplaySlots, int customersMin, int customersMax, int waitingAtOnce) {
        Check.arg(displaySlots >= 1, "the stall has at least one display slot");
        Check.arg(shopDisplaySlots > displaySlots, "the shop shows more items than the stall, not "
                + shopDisplaySlots + " against " + displaySlots);
        Check.arg(customersMin >= 1 && customersMin <= customersMax,
                "a day plans at least one customer, and its fewest is no more than its most");
        Check.arg(waitingAtOnce >= 1, "at least one customer can wait at the stall");
        this.displaySlots = displaySlots;
        this.shopDisplaySlots = shopDisplaySlots;
        this.customersMin = customersMin;
        this.customersMax = customersMax;
        this.waitingAtOnce = waitingAtOnce;
    }

    /** The stall's own. What the player has now is their tier's: {@code player.Tier}. */
    public int displaySlots() {
        return displaySlots;
    }

    /** The shop's (F7). */
    public int shopDisplaySlots() {
        return shopDisplaySlots;
    }

    /** The fewest customers a day plans (DR40). */
    public int customersMin() {
        return customersMin;
    }

    /** The most customers a day plans (DR40). */
    public int customersMax() {
        return customersMax;
    }

    /** How many customers wait at the stall at once; the next arrives as one is served (DR40). */
    public int waitingAtOnce() {
        return waitingAtOnce;
    }

    @Override
    public String toString() {
        return "stall{slots " + displaySlots + ", the shop's " + shopDisplaySlots + ", customers " + customersMin + "–" + customersMax + ", waiting "
                + waitingAtOnce + "}";
    }
}
