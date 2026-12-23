package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The floor (DR3, DR4; PRD F11; Phase 20), all [A] (Q9): when the player counts as broke, what Periyappa lends, and
 * the share of each sale that pays it back.
 */
public final class FloorTuning {

    private final long brokeBelow;
    private final long loan;
    private final int repayShareBp;

    /**
     * @param brokeBelow the player is broke while the cash and the stock's known worth come to less than this, ₹
     * @param loan what Periyappa lends, ₹: enough to stop being broke
     * @param repayShareBp the share of each sale's price that goes back to him
     */
    public FloorTuning(long brokeBelow, long loan, int repayShareBp) {
        Check.arg(brokeBelow >= 1, "being broke starts at ₹1 or more");
        Check.arg(loan >= brokeBelow, "a loan of " + loan + " leaves the player broke, below " + brokeBelow);
        Check.arg(repayShareBp >= 1 && repayShareBp <= 5_000, "a sale repays 1–5,000 bp of its price");
        this.brokeBelow = brokeBelow;
        this.loan = loan;
        this.repayShareBp = repayShareBp;
    }

    public long brokeBelow() {
        return brokeBelow;
    }

    public long loan() {
        return loan;
    }

    public int repayShareBp() {
        return repayShareBp;
    }

    @Override
    public String toString() {
        return "floor{broke below " + brokeBelow + ", loan " + loan + ", repays " + repayShareBp + "}";
    }
}
