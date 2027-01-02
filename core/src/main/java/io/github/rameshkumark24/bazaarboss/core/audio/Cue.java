package io.github.rameshkumark24.bazaarboss.core.audio;

import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The moments the game makes heard, and the three it makes felt (PRD F14, F23; DESIGN §4). A flow tells one as the step
 * it comes from shows, so never before that step is saved, and never again when a screen is rebuilt or the game comes
 * back. An ordinary tap has none.
 *
 * <p>A moment may have two sounds at once (Phase 30f): what happened, a thing of wood, paper or metal; and what it
 * means to the player, a note. Neither says anything the screen's words don't (F23 AC9).
 */
public enum Cue {
    /** Your first price is on the table, and they're weighing it; or they've named their last. */
    OFFER(false, SoundId.OFFER),
    /** They took your offer well, or called you back with a better price. */
    PLEASED(false, SoundId.OFFER, SoundId.PLEASED),
    /** They took it badly. */
    SORE(false, SoundId.OFFER, SoundId.SORE),
    /** The slider went from a price that loses to one that doesn't. */
    TURNS_GOOD(false, SoundId.GAIN),
    /** And from one that doesn't to one that does. */
    TURNS_BAD(false, SoundId.LOSS),
    /** A look found a clue: the same whatever the clue says, since what it means is for the player to work out. */
    CLUE(false, SoundId.CLUE),
    /** A deal closed, buying or selling, and gave something away: no marigold. */
    DEAL(true, SoundId.DEAL),
    /** A deal that earned one marigold, two, and three: the better the bargain, the more of the tune. */
    DEAL_1(true, SoundId.DEAL, SoundId.MARIGOLDS_1),
    DEAL_2(true, SoundId.DEAL, SoundId.MARIGOLDS_2),
    DEAL_3(true, SoundId.DEAL, SoundId.MARIGOLDS_3),
    /** They left with no deal. */
    LEFT(false, SoundId.LEFT),
    /** You raised the price of the lot. */
    BID(false, SoundId.BID),
    /** A rival did. */
    RIVAL_BID(false, SoundId.RIVAL_BID),
    /** The hammer, and the lot is yours. */
    LOT_WON(true, SoundId.HAMMER),
    /** The hammer, and it isn't. */
    LOT_GONE(false, SoundId.HAMMER),
    /** An item out of the bag. */
    ITEM_OUT(false, SoundId.ITEM_OUT),
    /** Items gone to the scrap dealer. */
    SCRAP(false, SoundId.SCRAP),
    /** The goal's bar fills with what a sale brought. */
    GOAL(false, SoundId.GOAL),
    /** The stall opens. */
    DAY_START(false, SoundId.MORNING),
    /** The day is over: its kanakku, or the quiet evening. */
    DAY_END(false, SoundId.DAY_END, SoundId.EVENING),
    /** The stall is a shop now. */
    TIER_UP(true, SoundId.TIER_UP, SoundId.SHOP),
    /** The player asked the genie for his tips, and he's there. */
    GENIE(false, SoundId.PUFF);

    private final boolean felt;
    private final List<SoundId> sounds;

    Cue(boolean felt, SoundId... sounds) {
        this.felt = felt;
        this.sounds = Collections.unmodifiableList(Arrays.asList(sounds));
    }

    /** A deal, by how many marigolds it earned. */
    public static Cue deal(int marigolds) {
        switch (marigolds) {
            case 0: return DEAL;
            case 1: return DEAL_1;
            case 2: return DEAL_2;
            default: return DEAL_3;
        }
    }

    public List<SoundId> sounds() {
        return sounds;
    }

    /** Whether the phone pulses too: only a deal, an auction won and a tier-up (DESIGN §4). */
    public boolean felt() {
        return felt;
    }
}
