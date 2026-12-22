package io.github.rameshkumark24.bazaarboss.logic.player;

/**
 * The low-cash card (PRD F11 AC1): Periyappa's loan with its terms, scrap, and a cheap-seller day, and which of them
 * can be chosen now. It exists only while the player is broke.
 */
public final class LowCashView {
    private final long loan;
    private final int repayPercent;
    private final long owed;
    private final boolean canBorrow;
    private final boolean canScrap;
    private final boolean cheapSellersComing;
    private final boolean cheapSellersToday;
    private final long leastPrice;
    private final boolean canPayLeast;

    /**
     * @param loan what Periyappa lends, ₹
     * @param repayPercent how much of every ₹100 sold for goes back to him
     * @param owed what's still to pay back of the loan that's open, or 0
     * @param canScrap whether any item can go for scrap: the player holds one that no waiting customer wants
     * @param cheapSellersComing whether a cheap-seller day is already set for the next day to open
     * @param cheapSellersToday whether the next day to open is today: it's still morning
     * @param leastPrice the least any seller could take, ₹: what a cheap-seller day needs in cash
     */
    public LowCashView(long loan, int repayPercent, long owed, boolean canBorrow, boolean canScrap,
            boolean cheapSellersComing, boolean cheapSellersToday, long leastPrice, boolean canPayLeast) {
        this.loan = loan;
        this.repayPercent = repayPercent;
        this.owed = owed;
        this.canBorrow = canBorrow;
        this.canScrap = canScrap;
        this.cheapSellersComing = cheapSellersComing;
        this.cheapSellersToday = cheapSellersToday;
        this.leastPrice = leastPrice;
        this.canPayLeast = canPayLeast;
    }

    public long loan() {
        return loan;
    }

    /** ₹20 of every ₹100 sold for, as 20. */
    public int repayPercent() {
        return repayPercent;
    }

    /** What's still to pay back, ₹; 0 with no loan open. */
    public long owed() {
        return owed;
    }

    /** Whether Periyappa lends now: no loan is open, or nothing else is left (K10). */
    public boolean canBorrow() {
        return canBorrow;
    }

    public boolean canScrap() {
        return canScrap;
    }

    /** Whether a cheap-seller day can be chosen now: none is set yet, and the player has the least one needs. */
    public boolean canSendSellers() {
        return !cheapSellersComing && canPayLeast;
    }

    public boolean cheapSellersComing() {
        return cheapSellersComing;
    }

    /** Whether the cheap-seller day is today, or tomorrow. */
    public boolean cheapSellersToday() {
        return cheapSellersToday;
    }

    public long leastPrice() {
        return leastPrice;
    }
}
