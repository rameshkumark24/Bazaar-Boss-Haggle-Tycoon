package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A deal, as the day and the records keep it (TRD §4.5). It copies the item's content id rather than pointing
 * at an item, so nothing dangles once the item is gone.
 */
public final class DealRecord {

    private final long seq;
    private final long visitId;
    private final String itemDefId;
    private final Direction direction;
    private final long price;
    private final long costBasis;
    private final Long profit;
    private final int reputationDelta;
    private final String reputationReasonId;
    private final long walkAway;
    private final long marketPrice;
    private final boolean knownFake;
    private final boolean unknownFake;
    private final long loanRepaid;
    private final int day;

    /**
     * @param profit null when the player bought
     * @param reputationReasonId the line that says why reputation changed (F8 AC1), or null when it didn't
     * @param marketPrice the item's market price as the deal was made, ₹ (PRD F2 AC5, Phase 12a): a found-out fake's
     *     scrap value
     * @param knownFake whether the player had found it a fake (Phase 15)
     * @param unknownFake whether the player sold a fake as genuine without knowing: its buyer finds out by the day's
     *     end (DR22; Q5)
     * @param loanRepaid what of a sale's price went back to Periyappa, ₹ (DR3); 0 with no loan open or on a buy
     */
    public DealRecord(long seq, long visitId, String itemDefId, Direction direction, long price, long costBasis,
            Long profit, int reputationDelta, String reputationReasonId, long walkAway, long marketPrice,
            boolean knownFake, boolean unknownFake, long loanRepaid, int day) {
        Check.arg(seq >= 1 && price >= 1 && costBasis >= 0 && walkAway >= 1 && day >= 1, "a deal's numbers are set");
        Check.arg(marketPrice >= 1, "a market price is at least ₹1");
        Check.arg((profit == null) == (direction == Direction.SELLS), "profit exists only when the player sold");
        Check.arg(!unknownFake || (direction == Direction.BUYS && !knownFake), "only a sale has a fake its seller missed");
        Check.arg(loanRepaid >= 0 && loanRepaid <= (direction == Direction.BUYS ? price : 0),
                "only a sale repays the loan, by no more than its price: not " + loanRepaid);
        Check.arg((reputationDelta == 0) == (reputationReasonId == null), "a reputation change has its reason");
        this.seq = seq;
        this.visitId = visitId;
        this.itemDefId = itemDefId;
        this.direction = direction;
        this.price = price;
        this.costBasis = costBasis;
        this.profit = profit;
        this.reputationDelta = reputationDelta;
        this.reputationReasonId = reputationReasonId;
        this.walkAway = walkAway;
        this.marketPrice = marketPrice;
        this.knownFake = knownFake;
        this.unknownFake = unknownFake;
        this.loanRepaid = loanRepaid;
        this.day = day;
    }

    public long seq() {
        return seq;
    }

    public long visitId() {
        return visitId;
    }

    public String itemDefId() {
        return itemDefId;
    }

    /** The customer's direction: SELLS means the player bought. */
    public Direction direction() {
        return direction;
    }

    public long price() {
        return price;
    }

    public long costBasis() {
        return costBasis;
    }

    public Long profit() {
        return profit;
    }

    public int reputationDelta() {
        return reputationDelta;
    }

    /** The line that says why reputation changed, or null when it didn't (F8 AC1). */
    public String reputationReasonId() {
        return reputationReasonId;
    }

    /** The verdict's price (DR7): shown exactly, once the deal is done. */
    public long walkAway() {
        return walkAway;
    }

    /** The item's market price as the deal was made, ₹. */
    public long marketPrice() {
        return marketPrice;
    }

    /** Whether the player had found the item a fake, so its market price is its scrap value (Phase 15). */
    public boolean knownFake() {
        return knownFake;
    }

    /**
     * Whether the player sold a fake as genuine without knowing. No screen says so before the day's end, when the
     * buyer has found out (Q5): until then only clues tell a fake (PRD §7.8).
     */
    public boolean unknownFake() {
        return unknownFake;
    }

    /** What of a sale's price went back to Periyappa (DR3), ₹: the cash rose by the rest. 0 with no loan open. */
    public long loanRepaid() {
        return loanRepaid;
    }

    public int day() {
        return day;
    }
}
