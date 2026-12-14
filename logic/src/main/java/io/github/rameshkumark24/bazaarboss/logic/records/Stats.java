package io.github.rameshkumark24.bazaarboss.logic.records;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/** Exactly what Share my stats needs (TRD §4.5; F18). The slice counts haggles and deals; the rest arrives later. */
public final class Stats {

    private final long firstPlayedEpochDay;
    private long lastPlayedEpochDay;
    private int daysPlayed;
    private int gameDaysStarted;
    private int gameDaysFinished;
    private int haggles;
    private int deals;
    private final long playTimeMs;
    private final Long playTimeToShopMs;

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
     * one more day played. An earlier one, from a clock set back, changes nothing (DR26; TRD §4.10 step 5).
     */
    public void notePlayedOn(long today) {
        if (today > lastPlayedEpochDay) {
            lastPlayedEpochDay = today;
            daysPlayed = Math.addExact(daysPlayed, 1);
        }
    }

    public void noteHaggle() {
        haggles = Math.addExact(haggles, 1);
    }

    public void noteDeal() {
        deals = Math.addExact(deals, 1);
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

    public long playTimeMs() {
        return playTimeMs;
    }

    public Long playTimeToShopMs() {
        return playTimeToShopMs;
    }
}
