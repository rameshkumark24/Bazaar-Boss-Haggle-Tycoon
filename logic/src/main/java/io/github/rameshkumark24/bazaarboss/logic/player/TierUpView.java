package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.content.StallTuning;

/** The tier-up card (PRD F7 AC3): the stall is a shop now, and what that brings. It's shown once, plainly. */
public final class TierUpView {

    private final int slotsBefore;
    private final int slotsNow;

    private TierUpView(int slotsBefore, int slotsNow) {
        this.slotsBefore = slotsBefore;
        this.slotsNow = slotsNow;
    }

    /** The one step v1 has: from the stall to the shop. */
    public static TierUpView toShop(StallTuning numbers) {
        return new TierUpView(Tier.STALL.displaySlots(numbers), Tier.SHOP.displaySlots(numbers));
    }

    /** How many items the stall showed. */
    public int slotsBefore() {
        return slotsBefore;
    }

    /** How many the shop shows. */
    public int slotsNow() {
        return slotsNow;
    }
}
