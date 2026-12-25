package io.github.rameshkumark24.bazaarboss.core.audio;

import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;

/**
 * The moments the game makes heard, and the three it makes felt (PRD F14; DESIGN §4). A flow tells one as the step it
 * comes from shows, so never before that step is saved, and never again when a screen is rebuilt or the game comes
 * back. An ordinary tap has none.
 */
public enum Cue {
    /** Your price is on the table, and they've answered. */
    OFFER(SoundId.OFFER, false),
    /** A deal closed, buying or selling. */
    DEAL(SoundId.DEAL, true),
    /** They left with no deal. */
    LEFT(SoundId.LEFT, false),
    /** Somebody raised the price of the lot, you or a rival. */
    BID(SoundId.BID, false),
    /** The hammer, and the lot is yours. */
    LOT_WON(SoundId.HAMMER, true),
    /** The hammer, and it isn't. */
    LOT_GONE(SoundId.HAMMER, false),
    /** An item out of the bag. */
    ITEM_OUT(SoundId.ITEM_OUT, false),
    /** Items gone to the scrap dealer. */
    SCRAP(SoundId.SCRAP, false),
    /** The day is over: its kanakku, or the quiet evening. */
    DAY_END(SoundId.DAY_END, false),
    /** The stall is a shop now. */
    TIER_UP(SoundId.TIER_UP, true);

    private final SoundId sound;
    private final boolean felt;

    Cue(SoundId sound, boolean felt) {
        this.sound = sound;
        this.felt = felt;
    }

    public SoundId sound() {
        return sound;
    }

    /** Whether the phone pulses too: only a deal, an auction won and a tier-up (DESIGN §4). */
    public boolean felt() {
        return felt;
    }
}
