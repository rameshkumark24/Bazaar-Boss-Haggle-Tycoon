package io.github.rameshkumark24.bazaarboss.logic.records;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** MS-4: a game left open isn't play. Only the time within 60 seconds of a tap counts (F18). */
class PlayClockTest {

    private static final long SECOND = 1_000L;
    private static final long MINUTE = 60 * SECOND;
    /** A monotonic clock starts anywhere, below zero too. */
    private static final long START = -5_000_000L;

    private final PlayClock clock = new PlayClock();

    @Test
    void theTimeBetweenTapsIsPlay() {
        assertEquals(0, clock.tap(START), "nothing before the first tap");
        assertEquals(3 * SECOND, clock.tap(START + 3 * SECOND));
        assertEquals(59 * SECOND, clock.tap(START + 62 * SECOND));
        assertEquals(MINUTE, clock.tap(START + 122 * SECOND));
    }

    @Test
    void tenIdleMinutes_countAsOne() {
        clock.tap(START);
        assertEquals(MINUTE, clock.tap(START + 10 * MINUTE), "then a tap");
        assertEquals(MINUTE, clock.leave(START + 20 * MINUTE), "or then the background");
    }

    @Test
    void inTheBackground_andUntilTheNextTap_nothingCounts() {
        clock.tap(START);
        assertEquals(5 * SECOND, clock.leave(START + 5 * SECOND));
        assertEquals(0, clock.leave(START + 6 * SECOND), "it had left already");
        assertEquals(0, clock.tap(START + 40 * SECOND), "back on screen: the first tap starts it again");
        assertEquals(2 * SECOND, clock.tap(START + 42 * SECOND));
    }

    /** A monotonic clock never goes back; if one did, play time would only stand still. */
    @Test
    void timeNeverCountsBackwards() {
        clock.tap(START);
        assertEquals(0, clock.tap(START - SECOND));
    }
}
