package io.github.rameshkumark24.bazaarboss.logic.haggle;

/**
 * A personality's reaction to one offer: what it does to mood and patience, and why (DR10), and whether the
 * offer was bad faith, which costs reputation when the haggle ends (DR22).
 */
final class Judgement {

    final int moodDelta;
    final int patienceCost;
    final String reasonId;
    final boolean badFaith;

    Judgement(int moodDelta, int patienceCost, String reasonId) {
        this(moodDelta, patienceCost, reasonId, false);
    }

    Judgement(int moodDelta, int patienceCost, String reasonId, boolean badFaith) {
        this.moodDelta = moodDelta;
        this.patienceCost = patienceCost;
        this.reasonId = reasonId;
        this.badFaith = badFaith;
    }

    /** The same reaction, with its mood moved further and another reason. */
    Judgement with(int moreMood, String otherReasonId) {
        return new Judgement(moodDelta + moreMood, patienceCost, otherReasonId, badFaith);
    }
}
