package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;

/** {@link Clocks#SLICE_DAY}, on a phone whose date moves when a test says so (Phase 20a). */
public final class MovingClock implements Clock {

    private static final long MS_PER_DAY = 86_400_000L;

    private long daysOn;

    /** The date this many days on, or back. */
    public MovingClock move(int days) {
        daysOn += days;
        return this;
    }

    @Override
    public long nowUtcMs() {
        return Clocks.SLICE_DAY.nowUtcMs() + daysOn * MS_PER_DAY;
    }

    @Override
    public long monotonicMs() {
        return Clocks.SLICE_DAY.monotonicMs();
    }

    @Override
    public int zoneOffsetMs(long utcMs) {
        return Clocks.SLICE_DAY.zoneOffsetMs(utcMs);
    }
}
