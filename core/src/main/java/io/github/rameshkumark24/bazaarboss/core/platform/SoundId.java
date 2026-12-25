package io.github.rameshkumark24.bazaarboss.core.platform;

/**
 * Every sound the game has (PRD F14), one file each: {@code assets/sfx/<file>.ogg}. None sounds like a casino: no coin
 * shower, jackpot bell or reel (CR2).
 */
public enum SoundId {
    OFFER("offer"),
    DEAL("deal"),
    LEFT("left"),
    BID("bid"),
    HAMMER("hammer"),
    ITEM_OUT("item-out"),
    SCRAP("scrap"),
    DAY_END("day-end"),
    TIER_UP("tier-up");

    private final String file;

    SoundId(String file) {
        this.file = file;
    }

    /** Its file under the assets. */
    public String path() {
        return "sfx/" + file + ".ogg";
    }
}
