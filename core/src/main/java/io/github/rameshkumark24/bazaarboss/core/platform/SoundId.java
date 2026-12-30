package io.github.rameshkumark24.bazaarboss.core.platform;

/**
 * Every sound the game has (PRD F14), one file each: {@code assets/sfx/<file>.ogg}. None sounds like a casino: no coin
 * shower, jackpot bell or reel (CR2). The files' own loudness differs by 20 dB, so each has its volume here: the
 * everyday ones softest, the deal, the hammer and the tier-up a little over them (DESIGN §4).
 */
public enum SoundId {
    OFFER("offer", 0.5f),
    DEAL("deal", 0.8f),
    LEFT("left", 0.75f),
    BID("bid", 0.5f),
    HAMMER("hammer", 0.55f),
    ITEM_OUT("item-out", 1),
    SCRAP("scrap", 0.2f),
    DAY_END("day-end", 1),
    TIER_UP("tier-up", 0.55f);

    private final String file;
    private final float volume;

    SoundId(String file, float volume) {
        this.file = file;
        this.volume = volume;
    }

    /** Its file under the assets. */
    public String path() {
        return "sfx/" + file + ".ogg";
    }

    /** How loud it plays, from its file's own loudness: over 0, and at most 1. */
    public float volume() {
        return volume;
    }
}
