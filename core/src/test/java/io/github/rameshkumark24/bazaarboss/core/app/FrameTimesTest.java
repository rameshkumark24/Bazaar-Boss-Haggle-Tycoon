package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** F20 AC3's frame time: the p95 of the last 300 frames' render time, by nearest rank. */
class FrameTimesTest {

    private static final long MS = 1_000_000;

    @Test
    void beforeAnyFrame_itSaysNothing() {
        FrameTimes times = new FrameTimes();
        assertEquals(0, times.count());
        assertEquals(0, times.p95Ms(), 0);
    }

    @Test
    void theP95_isTheNearestRank() {
        FrameTimes times = new FrameTimes();
        for (int ms = 100; ms >= 1; ms--) {
            times.add(ms * MS);
        }
        assertEquals(100, times.count());
        assertEquals(95, times.p95Ms(), 1e-3);
        assertEquals(100, times.maxMs(), 1e-3);
    }

    @Test
    void onlyTheLast300FramesCount() {
        FrameTimes times = new FrameTimes();
        for (int i = 0; i < 50; i++) {
            times.add(500 * MS);
        }
        for (int i = 0; i < FrameTimes.FRAMES; i++) {
            times.add(10 * MS);
        }
        assertEquals(FrameTimes.FRAMES, times.count());
        assertEquals(10, times.p95Ms(), 1e-3);
        assertEquals(10, times.maxMs(), 1e-3, "the slow frames have left the ring");
    }

    /** The 285th of 300: sixteen slow frames reach it, fifteen don't. */
    @Test
    void sixteenSlowFramesIn300_setTheP95_fifteenDont() {
        FrameTimes times = new FrameTimes();
        for (int i = 0; i < 16; i++) {
            times.add(40 * MS);
        }
        for (int i = 16; i < FrameTimes.FRAMES; i++) {
            times.add(8 * MS);
        }
        assertEquals(40, times.p95Ms(), 1e-3);
        times.add(8 * MS);
        assertEquals(8, times.p95Ms(), 1e-3, "the oldest slow frame left the ring");
    }
}
