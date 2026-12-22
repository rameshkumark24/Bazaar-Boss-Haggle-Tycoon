package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A rival at this morning's auction (TRD §4.5): their budget for the morning, and their estimate of the lot, both
 * fixed at the peek from what it shows (DR16), and whether they've stopped bidding. The estimate is shown only after
 * the hammer (DR19). How long until they answer the last bid lives in memory only: it's drawn again whenever the
 * auction resumes, so the save never changes with the clock.
 */
public final class RivalState {

    /** Not waiting to bid: leading, stopped, or not bidding yet. */
    static final int NOT_WAITING = -1;

    private final String rivalDefId;
    private final long budget;
    private final long estimate;
    private boolean out;
    private int waitMs = NOT_WAITING;

    public RivalState(String rivalDefId, long budget, long estimate, boolean out) {
        Check.arg(rivalDefId != null, "a rival has their content id");
        Check.arg(budget >= 1 && estimate >= 1, "a rival's budget and estimate are ₹1 or more");
        this.rivalDefId = rivalDefId;
        this.budget = budget;
        this.estimate = estimate;
        this.out = out;
    }

    public String rivalDefId() {
        return rivalDefId;
    }

    public long budget() {
        return budget;
    }

    /** What they think the lot is worth, from the peek alone (DR16): shown after the hammer (DR19). */
    public long estimate() {
        return estimate;
    }

    /** Whether they've stopped: the price passed what they'll pay. Final, since prices only rise (DR17). */
    public boolean out() {
        return out;
    }

    void stop() {
        out = true;
        waitMs = NOT_WAITING;
    }

    int waitMs() {
        return waitMs;
    }

    void waitFor(int ms) {
        waitMs = ms;
    }
}
