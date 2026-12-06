package io.github.rameshkumark24.bazaarboss.logic.haggle;

/**
 * A haggle that ended in a walk-away (F2 AC8). It carries the lesson and any reputation change (F8 AC1): never
 * the walk-away price, which would make a reopened haggle a sure thing (DR7).
 */
public final class WalkedAway {

    private final String lessonLineId;
    private final int reputationDelta;
    private final String reputationReasonId;

    public WalkedAway(String lessonLineId, int reputationDelta, String reputationReasonId) {
        this.lessonLineId = lessonLineId;
        this.reputationDelta = reputationDelta;
        this.reputationReasonId = reputationReasonId;
    }

    /** The customer's row of the lesson's pair, as the screen shows it: lesson_insulted.f, say (CL-1). */
    public String lessonLineId() {
        return lessonLineId;
    }

    /** How far reputation moved, or 0: bad faith costs it even with no deal (F8 AC2). */
    public int reputationDelta() {
        return reputationDelta;
    }

    /** The line that says why, its {n} the signed change, or null at 0 (F8 AC1). */
    public String reputationReasonId() {
        return reputationReasonId;
    }
}
