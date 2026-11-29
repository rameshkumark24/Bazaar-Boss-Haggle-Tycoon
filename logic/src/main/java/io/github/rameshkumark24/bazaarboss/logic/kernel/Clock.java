package io.github.rameshkumark24.bazaarboss.logic.kernel;

/**
 * The only source of time in logic (TRD §4.3; DR25). Only day, records and ads read it: a haggle counts
 * rounds (DR12), and an auction is given its elapsed time. core supplies the real one; tests a fake.
 */
public interface Clock {

    /** Wall time, for calendar days only: DR26, DR28, the stats' dates. */
    long nowUtcMs();

    /** Monotonic time, for durations: the peek, the countdown, play time (TRD §4.2). */
    long monotonicMs();

    /** The phone's time-zone offset at that moment. */
    int zoneOffsetMs(long utcMs);
}
