package io.github.rameshkumark24.bazaarboss.core.platform;

/**
 * Every sound the game has (PRD F14), one file each: {@code assets/sfx/<file>.ogg}. None sounds like a casino: no coin
 * shower, jackpot bell or reel (CR2). The files' own loudness differs by 20 dB, so each has its volume here: a tick of
 * the slider softest by far, then the everyday ones, and the deal, the hammer, three marigolds and the tier-up a little
 * over them (DESIGN §4). Nine are recorded things of a shop (Phase 23): paper, wood, cloth and metal. The others are
 * the game's own, made by {@code docs/design/sounds.py} (Phase 30f): strings, china bowls, a small drum, a puff of air.
 *
 * <p><b>Their order matters:</b> the phone loads them in this order after the first screen's drawings, and one asked for
 * before it's loaded isn't heard. So what a launch can need first comes first.
 */
public enum SoundId {
    // The haggle.
    OFFER("offer", 0.5f, true),
    STEP("step", 0.35f),
    GAIN("gain", 0.19f),
    LOSS("loss", 0.65f),
    SORE("sore", 0.95f),
    PLEASED("pleased", 0.62f),
    DEAL("deal", 0.8f),
    MARIGOLDS_1("marigolds-1", 0.44f),
    MARIGOLDS_2("marigolds-2", 0.55f),
    MARIGOLDS_3("marigolds-3", 0.68f),
    LEFT("left", 0.75f),
    CLUE("clue", 0.42f),
    // The stall, and its morning.
    GOAL("goal", 0.75f),
    PUFF("puff", 0.7f),
    MORNING("morning", 0.8f),
    BID("bid", 0.5f, true),
    RIVAL_BID("rival-bid", 0.8f, true),
    HAMMER("hammer", 0.55f),
    ITEM_OUT("item-out", 1, true),
    SCRAP("scrap", 0.2f),
    // The day's end.
    DAY_END("day-end", 1),
    EVENING("evening", 0.8f),
    TIER_UP("tier-up", 0.55f),
    SHOP("shop", 1);

    private final String file;
    private final float volume;
    private final boolean varies;

    SoundId(String file, float volume) {
        this(file, volume, false);
    }

    SoundId(String file, float volume, boolean varies) {
        this.file = file;
        this.volume = volume;
        this.varies = varies;
    }

    /** Its file under the assets. */
    public String path() {
        return "sfx/" + file + ".ogg";
    }

    /** How loud it plays, from its file's own loudness: over 0, and at most 1. */
    public float volume() {
        return volume;
    }

    /** Whether it's a thing heard many times a day, which is never twice quite the same; a note is always in tune. */
    public boolean varies() {
        return varies;
    }
}
