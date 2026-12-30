package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;

/**
 * A haggle that ended in a walk-away (F2 AC8). It carries the customer's last words, the lesson and any reputation
 * change (F8 AC1): never the walk-away price, which would make a reopened haggle a sure thing (DR7).
 */
public final class WalkedAway {

    private final String farewellLineId;
    private final String lessonLineId;
    private final int reputationDelta;
    private final String reputationReasonId;

    private WalkedAway(String farewellLineId, String lessonLineId, int reputationDelta, String reputationReasonId) {
        this.farewellLineId = farewellLineId;
        this.lessonLineId = lessonLineId;
        this.reputationDelta = reputationDelta;
        this.reputationReasonId = reputationReasonId;
    }

    /**
     * How this customer's visit ended, in their personality's words (F3) and their gender's rows (CL-1).
     *
     * @param lessonId the rules' own Lesson, which is what a save keeps
     */
    public static WalkedAway of(PersonalityDef personality, Gender gender, long visitId, String lessonId,
            int reputationDelta, String reputationReasonId) {
        String farewell = Dialogue.farewell(personality, Dialogue.farewellAfter(lessonId), visitId);
        return new WalkedAway(farewell == null ? null : gender.variant(farewell),
                gender.variant(Dialogue.about(personality, lessonId, visitId)), reputationDelta, reputationReasonId);
    }

    /** What the customer says as they go, or as the player does: their row of the pair. Null when they say nothing. */
    public String farewellLineId() {
        return farewellLineId;
    }

    /** The customer's row of the lesson's pair, as the screen shows it: lesson_insulted_tough.f, say (CL-1). */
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
