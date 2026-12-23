package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/** The reputation meter's numbers (PRD F8; DR22, DR23), all tuned in the haggle lab. */
public final class ReputationTuning {

    private final int start;
    private final int fairDeal;
    private final int badFaith;
    private final int patienceStep;
    private final int markupSwingBp;

    /**
     * @param start a new game's reputation, 0–100
     * @param fairDeal what a deal without bad faith adds
     * @param badFaith what bad faith costs (DR22): below 0
     * @param patienceStep every this many points above the middle gives a customer one more round of
     *     patience, and every this many below takes one away (never below one round)
     * @param markupSwingBp at 100, a customer's opening is this much closer to their walk-away price; at 0,
     *     this much further; in between, in proportion
     */
    public ReputationTuning(int start, int fairDeal, int badFaith, int patienceStep, int markupSwingBp) {
        Check.arg(start >= 0 && start <= 100, "reputation starts at 0–100, not " + start);
        Check.arg(fairDeal >= 0, "a fair deal never costs reputation");
        Check.arg(badFaith < 0, "bad faith costs reputation: badFaith is below 0");
        Check.arg(patienceStep >= 1 && patienceStep <= Tuning.REPUTATION_MIDDLE,
                "the reputation patience step is 1–" + Tuning.REPUTATION_MIDDLE + " points");
        Check.arg(markupSwingBp >= 0 && markupSwingBp < 10_000,
                "the reputation markup swing is 0–9,999 bp: a customer always opens past their walk-away price");
        this.start = start;
        this.fairDeal = fairDeal;
        this.badFaith = badFaith;
        this.patienceStep = patienceStep;
        this.markupSwingBp = markupSwingBp;
    }

    public int start() {
        return start;
    }

    public int fairDeal() {
        return fairDeal;
    }

    public int badFaith() {
        return badFaith;
    }

    /**
     * What each fake a buyer finds out costs, when the player hadn't found it out either: a third of bad faith's,
     * and at least 1 (DR22; Q5).
     */
    public int foundOut() {
        return Math.min(-1, badFaith / 3);
    }

    public int patienceStep() {
        return patienceStep;
    }

    public int markupSwingBp() {
        return markupSwingBp;
    }

    @Override
    public String toString() {
        return "reputation{start " + start + ", fair " + fairDeal + ", bad faith " + badFaith + ", patience step "
                + patienceStep + ", markup swing " + markupSwingBp + "}";
    }
}
