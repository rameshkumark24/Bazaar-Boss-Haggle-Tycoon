package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The player's standing (TRD §4.5). Cash changes only through {@link Wallet} (DR1). The loan is always absent
 * in the slice: Periyappa's loan arrives in Phase 10, and the save writes it as null until then.
 */
public final class PlayerState {

    long cash;
    private final int reputation;
    private final String tierId;
    private final int dayNumber;
    private final long goalProgress;
    private final boolean periyappaGiftGiven;

    public PlayerState(long cash, int reputation, String tierId, int dayNumber, long goalProgress,
            boolean periyappaGiftGiven) {
        Check.arg(cash >= 0, "cash is never below ₹0 (DR2), not " + cash);
        Check.arg(reputation >= 0 && reputation <= 100, "reputation runs 0–100, not " + reputation);
        Check.arg(dayNumber >= 1, "days start at 1");
        Check.arg(goalProgress >= 0, "goal progress only rises from 0");
        this.cash = cash;
        this.reputation = reputation;
        this.tierId = tierId;
        this.dayNumber = dayNumber;
        this.goalProgress = goalProgress;
        this.periyappaGiftGiven = periyappaGiftGiven;
    }

    public long cash() {
        return cash;
    }

    public int reputation() {
        return reputation;
    }

    public String tierId() {
        return tierId;
    }

    public int dayNumber() {
        return dayNumber;
    }

    public long goalProgress() {
        return goalProgress;
    }

    public boolean periyappaGiftGiven() {
        return periyappaGiftGiven;
    }
}
