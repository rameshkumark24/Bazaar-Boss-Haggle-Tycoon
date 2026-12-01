package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import java.util.TimeZone;

/** The phone's clocks, for logic (TRD §4.3). Only core reads the real time; logic takes it from here. */
final class SystemClock implements Clock {

    @Override
    public long nowUtcMs() {
        return System.currentTimeMillis();
    }

    @Override
    public long monotonicMs() {
        return System.nanoTime() / 1_000_000L;
    }

    @Override
    public int zoneOffsetMs(long utcMs) {
        return TimeZone.getDefault().getOffset(utcMs);
    }
}
