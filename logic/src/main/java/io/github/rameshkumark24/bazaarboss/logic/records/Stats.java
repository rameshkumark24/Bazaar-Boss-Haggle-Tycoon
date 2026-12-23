package io.github.rameshkumark24.bazaarboss.logic.records;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * Exactly what Share my stats needs (TRD §4.5; F18), which {@link StatsText} says in words. Nothing here is written
 * by itself: the next commit writes it with the rest.
 */
public final class Stats {

    /**
     * 24 Nov 2026, the day this game was planned: no build existed before it, so an earlier date is a phone's clock
     * not set yet, such as 1 Jan 1970 on a new one (TC-1).
     */
    private static final long FIRST_REAL_DAY = 20_781L;

    private long firstPlayedEpochDay;
    private long lastPlayedEpochDay;
    private int daysPlayed;
    private int gameDaysStarted;
    private int gameDaysFinished;
    private int haggles;
    private int deals;
    private long playTimeMs;
    private Long playTimeToShopMs;

    /** @param playTimeToShopMs null until the shop opens */
    public Stats(long firstPlayedEpochDay, long lastPlayedEpochDay, int daysPlayed, int gameDaysStarted,
            int gameDaysFinished, int haggles, int deals, long playTimeMs, Long playTimeToShopMs) {
        Check.arg(daysPlayed >= 0 && gameDaysStarted >= 0 && gameDaysFinished >= 0 && haggles >= 0 && deals >= 0
                && playTimeMs >= 0, "counts never go below 0");
        this.firstPlayedEpochDay = firstPlayedEpochDay;
        this.lastPlayedEpochDay = lastPlayedEpochDay;
        this.daysPlayed = daysPlayed;
        this.gameDaysStarted = gameDaysStarted;
        this.gameDaysFinished = gameDaysFinished;
        this.haggles = haggles;
        this.deals = deals;
        this.playTimeMs = playTimeMs;
        this.playTimeToShopMs = playTimeToShopMs;
    }

    /** A new game's stats, first played on the phone's calendar day {@code today}: day 1 has started. */
    public static Stats fresh(long today) {
        return new Stats(today, today, 1, 1, 0, 0, 0, 0, null);
    }

    /**
     * A launch on the phone's calendar day {@code today}: a later day than the last becomes the last played, and
     * one more day played. An earlier one, from a clock set back, changes nothing (DR26; TRD §4.10 step 5). The first
     * real date after impossible ones fills in the first played, and is the same day of play put right (TC-1).
     */
    public void notePlayedOn(long today) {
        if (today > lastPlayedEpochDay) {
            boolean putRight = !isReal(lastPlayedEpochDay) && isReal(today);
            lastPlayedEpochDay = today;
            daysPlayed = putRight ? daysPlayed : Math.addExact(daysPlayed, 1);
        }
        if (!isReal(firstPlayedEpochDay) && isReal(today)) {
            firstPlayedEpochDay = today;
        }
    }

    /** Whether the game could have been played on this day: not before any build of it existed (TC-1). */
    static boolean isReal(long epochDay) {
        return epochDay >= FIRST_REAL_DAY;
    }

    /** This much more play, near a tap ({@link PlayClock}; MS-4). */
    public void notePlayTime(long ms) {
        Check.arg(ms >= 0, "play time only grows");
        playTimeMs = Math.addExact(playTimeMs, ms);
    }

    /** The stall became a shop: the play time it took is fixed here, the first time and for good (F18; Check 3). */
    public void noteShop() {
        if (playTimeToShopMs == null) {
            playTimeToShopMs = playTimeMs;
        }
    }

    public void noteHaggle() {
        haggles = Math.addExact(haggles, 1);
    }

    public void noteDeal() {
        deals = Math.addExact(deals, 1);
    }

    /** Whether the player has made a deal yet: until then, the game is still in its first minute (F1; EF-1). */
    public boolean anyDeal() {
        return deals > 0;
    }

    /** Whether the one haggle so far, a new game's first, ended without a deal (EF-1). */
    public boolean firstHaggleLost() {
        return haggles == 1 && deals == 0;
    }

    /** A market day ended (F6 AC5). */
    public void noteDayFinished() {
        gameDaysFinished = Math.addExact(gameDaysFinished, 1);
    }

    /** "Start Day N+1" began another market day (F6 AC7). */
    public void noteDayStarted() {
        gameDaysStarted = Math.addExact(gameDaysStarted, 1);
    }

    public long firstPlayedEpochDay() {
        return firstPlayedEpochDay;
    }

    public long lastPlayedEpochDay() {
        return lastPlayedEpochDay;
    }

    public int daysPlayed() {
        return daysPlayed;
    }

    public int gameDaysStarted() {
        return gameDaysStarted;
    }

    public int gameDaysFinished() {
        return gameDaysFinished;
    }

    public int haggles() {
        return haggles;
    }

    public int deals() {
        return deals;
    }

    /** Play near a tap, so far, ms (MS-4). */
    public long playTimeMs() {
        return playTimeMs;
    }

    /** How much of it had passed as the shop opened, ms; null until then, or for a shop from before it was counted. */
    public Long playTimeToShopMs() {
        return playTimeToShopMs;
    }
}
