package io.github.rameshkumark24.bazaarboss.logic.records;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/** What Share my stats counts (F18): the days, put right after a wrong first date (TC-1), and the play time. */
class StatsTest {

    private static final long TODAY = 20_783L;

    @Test
    void aFirstDateFrom1970_isFilledInByTheFirstRealOne() {
        Stats stats = Stats.fresh(0);
        stats.notePlayedOn(TODAY);
        assertEquals(TODAY, stats.firstPlayedEpochDay());
        assertEquals(TODAY, stats.lastPlayedEpochDay());
        assertEquals(1, stats.daysPlayed(), "the same day of play, put right");
        stats.notePlayedOn(TODAY + 1);
        assertEquals(TODAY, stats.firstPlayedEpochDay(), "filled in once");
        assertEquals(2, stats.daysPlayed());
    }

    @Test
    void whileTheDateIsWrong_theDaysStillCount() {
        Stats stats = Stats.fresh(0);
        stats.notePlayedOn(0);
        assertEquals(1, stats.daysPlayed());
        stats.notePlayedOn(1);
        assertEquals(2, stats.daysPlayed());
        assertEquals(0, stats.firstPlayedEpochDay());
    }

    /** A phone that loses its date later never loses the first real one. */
    @Test
    void aRealFirstDate_neverChanges() {
        Stats stats = Stats.fresh(TODAY);
        stats.notePlayedOn(0);
        stats.notePlayedOn(TODAY + 3);
        assertEquals(TODAY, stats.firstPlayedEpochDay());
        assertEquals(TODAY + 3, stats.lastPlayedEpochDay());
        assertEquals(2, stats.daysPlayed());
    }

    @Test
    void theTimeToTheShop_isFixedAsItOpens() {
        Stats stats = Stats.fresh(TODAY);
        assertNull(stats.playTimeToShopMs());
        stats.notePlayTime(40_000);
        stats.notePlayTime(2_000);
        stats.noteShop();
        stats.notePlayTime(90_000);
        assertEquals(42_000L, stats.playTimeToShopMs());
        assertEquals(132_000L, stats.playTimeMs());
        stats.noteShop();
        assertEquals(42_000L, stats.playTimeToShopMs(), "the first time stands");
    }
}
