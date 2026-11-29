package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;

/** A clock tests move by hand (LLD §3.2). */
public final class FakeClock implements Clock {

    /** 26 Nov 2026, 10:00 in India (04:30 UTC). */
    public static final long SLICE_DAY_UTC_MS = 20_783L * 86_400_000L + 16_200_000L;
    /** India's offset, +5:30. */
    public static final int IST_MS = 19_800_000;

    private long utcMs;
    private long monotonicMs;
    private final int offsetMs;

    public FakeClock(long utcMs, int offsetMs) {
        this.utcMs = utcMs;
        this.offsetMs = offsetMs;
    }

    public static FakeClock sliceDay() {
        return new FakeClock(SLICE_DAY_UTC_MS, IST_MS);
    }

    public void advance(long ms) {
        utcMs += ms;
        monotonicMs += ms;
    }

    @Override
    public long nowUtcMs() {
        return utcMs;
    }

    @Override
    public long monotonicMs() {
        return monotonicMs;
    }

    @Override
    public int zoneOffsetMs(long at) {
        return offsetMs;
    }
}
