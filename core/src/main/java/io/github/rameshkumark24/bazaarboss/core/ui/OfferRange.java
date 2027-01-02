package io.github.rameshkumark24.bazaarboss.core.ui;

import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;

/**
 * The offer slider's stops: bazaar-step prices (TRD §4.2) between the view's lowest and highest offer. The
 * view says what's allowed (HaggleView's offerMin and offerMax); this only puts the slider on the grid. A
 * bound off the grid, such as cash of ₹2,045 where steps are ₹10, moves inwards to the nearest stop.
 */
public final class OfferRange {

    private final BazaarSteps steps;
    private final long low;
    private final long high;

    private OfferRange(BazaarSteps steps, long low, long high) {
        this.steps = steps;
        this.low = low;
        this.high = high;
    }

    public static OfferRange of(long min, long max, BazaarSteps steps) {
        return new OfferRange(steps, steps.ceil(Math.max(0, min)), steps.floor(Math.max(0, max)));
    }

    /** No stop at all: the slider is disabled (DESIGN §2.7: you can't afford any offer). */
    public boolean isEmpty() {
        return low > high;
    }

    public long low() {
        return low;
    }

    public long high() {
        return high;
    }

    /** The stop nearest this point along the track, 0 at the left end and 1 at the right. */
    public long valueAt(float fraction) {
        requireStops();
        float along = Math.max(0, Math.min(1, fraction));
        return clamp(low + Math.round((double) (high - low) * along));
    }

    /** Where this stop sits along the track, 0–1. */
    public float fractionOf(long value) {
        requireStops();
        return high == low ? 0 : (clamp(value) - low) / (float) (high - low);
    }

    /** Where any price lies along the track, on a stop or between two, 0–1: past an end, that end. */
    public float along(long price) {
        requireStops();
        return high == low ? 0 : Math.max(0, Math.min(1, (price - low) / (float) (high - low)));
    }

    /** The nearest stop to any price. */
    public long clamp(long value) {
        requireStops();
        return Math.max(low, Math.min(high, steps.round(Math.max(0, value))));
    }

    /** One bazaar step up, the + nudge; the top stop stays where it is. */
    public long next(long value) {
        long at = clamp(value);
        return at >= high ? high : Math.min(high, steps.next(at));
    }

    /** One bazaar step down, the − nudge; the bottom stop stays where it is. */
    public long previous(long value) {
        long at = clamp(value);
        return at <= low ? low : Math.max(low, steps.previous(at));
    }

    private void requireStops() {
        if (isEmpty()) {
            throw new IllegalStateException("an offer range with no stops: the slider should be disabled");
        }
    }
}
