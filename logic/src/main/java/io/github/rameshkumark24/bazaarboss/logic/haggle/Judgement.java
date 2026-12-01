package io.github.rameshkumark24.bazaarboss.logic.haggle;

/** A personality's reaction to one offer: what it does to mood and patience, and why (DR10). */
final class Judgement {

    final int moodDelta;
    final int patienceCost;
    final String reasonId;

    Judgement(int moodDelta, int patienceCost, String reasonId) {
        this.moodDelta = moodDelta;
        this.patienceCost = patienceCost;
        this.reasonId = reasonId;
    }
}
