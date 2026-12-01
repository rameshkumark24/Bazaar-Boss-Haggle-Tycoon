package io.github.rameshkumark24.bazaarboss.logic.haggle;

/**
 * A haggle that ended in a walk-away (F2 AC8). It carries only the lesson: never the walk-away price, which
 * would make a reopened haggle a sure thing (DR7).
 */
public final class WalkedAway {

    private final String lessonLineId;

    public WalkedAway(String lessonLineId) {
        this.lessonLineId = lessonLineId;
    }

    public String lessonLineId() {
        return lessonLineId;
    }
}
