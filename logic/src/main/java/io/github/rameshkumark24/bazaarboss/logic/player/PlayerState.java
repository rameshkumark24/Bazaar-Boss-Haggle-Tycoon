package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The player's standing (TRD §4.5). Cash changes only through {@link Wallet} (DR1), and the next-goal bar only
 * through {@link Goal} (F7). Periyappa's loan is absent unless one is open (DR3; Phase 20).
 */
public final class PlayerState {

    long cash;
    int reputation;
    Tier tier;
    private int dayNumber;
    long goalProgress;
    boolean periyappaGiftGiven;
    Loan loan;

    /** A player with no loan open. */
    public PlayerState(long cash, int reputation, String tierId, int dayNumber, long goalProgress,
            boolean periyappaGiftGiven) {
        this(cash, reputation, tierId, dayNumber, goalProgress, periyappaGiftGiven, null);
    }

    /** @param loan Periyappa's loan, or null: none is open (DR3) */
    public PlayerState(long cash, int reputation, String tierId, int dayNumber, long goalProgress,
            boolean periyappaGiftGiven, Loan loan) {
        Check.arg(cash >= 0, "cash is never below ₹0 (DR2), not " + cash);
        Check.arg(reputation >= 0 && reputation <= 100, "reputation runs 0–100, not " + reputation);
        Check.arg(dayNumber >= 1, "days start at 1");
        Check.arg(Tier.fromId(tierId) != null, "the player's tier is one v1 has, not " + tierId);
        Check.arg(goalProgress >= 0, "goal progress only rises from 0");
        this.cash = cash;
        this.reputation = reputation;
        this.tier = Tier.fromId(tierId);
        this.dayNumber = dayNumber;
        this.goalProgress = goalProgress;
        this.periyappaGiftGiven = periyappaGiftGiven;
        this.loan = loan;
    }

    public long cash() {
        return cash;
    }

    public int reputation() {
        return reputation;
    }

    public String tierId() {
        return tier.id();
    }

    /** The stall, or the shop: it only moves up, through {@link Goal#upgrade} (F7). */
    public Tier tier() {
        return tier;
    }

    public int dayNumber() {
        return dayNumber;
    }

    /** "Start Day N+1" (F6 AC7): the day number moves on. */
    public void nextDay() {
        dayNumber = Math.addExact(dayNumber, 1);
    }

    /** The profit earned since the last tier, with Periyappa's gift: what fills the next-goal bar (F7). */
    public long goalProgress() {
        return goalProgress;
    }

    /** Whether Periyappa's gift, the first bar's head start, has been given: once per game (F7 AC1). */
    public boolean periyappaGiftGiven() {
        return periyappaGiftGiven;
    }

    /** Periyappa's loan, or null: none is open (DR3). */
    public Loan loan() {
        return loan;
    }
}
