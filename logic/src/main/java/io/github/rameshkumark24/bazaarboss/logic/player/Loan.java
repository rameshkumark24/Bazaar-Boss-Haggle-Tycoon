package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.content.FloorTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;

/**
 * Periyappa's loan (DR3; PRD F11 AC2): no interest, no deadline and no penalty. A share of each sale pays it back, at
 * least ₹1, so it always clears (HE-9). There's one at a time; the player has none once it's paid back. Its cash
 * moves only through {@link Wallet} (DR1).
 */
public final class Loan {
    private final long principal;
    private long repaid;
    private final int repayShareBp;
    private final int takenOnDay;

    /**
     * @param principal what Periyappa lent, ₹
     * @param repaid what has gone back so far, ₹
     * @param repayShareBp the share of each sale that goes back, as the terms said when it was taken
     */
    public Loan(long principal, long repaid, int repayShareBp, int takenOnDay) {
        Check.arg(principal >= 1, "a loan is at least ₹1, not " + principal);
        Check.arg(repaid >= 0 && repaid <= principal, "a loan of " + principal + " can't have " + repaid + " repaid");
        Check.arg(repayShareBp >= 1 && repayShareBp <= 10_000, "a sale repays 1–10,000 bp of its price");
        Check.arg(takenOnDay >= 1, "days start at 1");
        this.principal = principal;
        this.repaid = repaid;
        this.repayShareBp = repayShareBp;
        this.takenOnDay = takenOnDay;
    }

    /** The loan once Periyappa lends again: a new one, or the open one, bigger by as much. It stays one loan. */
    static Loan lend(Loan open, FloorTuning numbers, int day) {
        return open == null ? new Loan(numbers.loan(), 0, numbers.repayShareBp(), day)
                : new Loan(Money.add(open.principal, numbers.loan()), open.repaid, open.repayShareBp, open.takenOnDay);
    }

    /** What a sale at this price pays back: its share, at least ₹1, and never more than what's left (HE-9). */
    long dueFrom(long price) {
        return Math.min(left(), Math.max(1, Money.applyBp(price, repayShareBp)));
    }

    /** This much went back to Periyappa. */
    void repay(long amount) {
        Check.arg(amount >= 1 && amount <= left(), "a repayment is ₹1 to what's left, not " + amount);
        repaid = Money.add(repaid, amount);
    }

    public long principal() {
        return principal;
    }

    public long repaid() {
        return repaid;
    }

    /** What's still to pay back, ₹. */
    public long left() {
        return Money.subtract(principal, repaid);
    }

    public int repayShareBp() {
        return repayShareBp;
    }

    public int takenOnDay() {
        return takenOnDay;
    }
}
