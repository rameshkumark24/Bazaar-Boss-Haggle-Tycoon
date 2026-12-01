package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;

/**
 * A finished deal, as the deal result shows it (TRD §5.2; F2 AC5). The walk-away price leaves logic here, and
 * only here, as the verdict (DR7).
 */
public final class DealResult {

    private final String itemDefId;
    private final String itemLineId;
    private final boolean bought;
    private final long price;
    private final long costBasis;
    private final Long profit;
    private final int reputationDelta;
    private final long verdictPrice;
    private final String verdictLineId;

    private DealResult(DealRecord deal, String itemLineId, String verdictLineId) {
        this.itemDefId = deal.itemDefId();
        this.itemLineId = itemLineId;
        this.bought = deal.direction() == Direction.SELLS;
        this.price = deal.price();
        this.costBasis = deal.costBasis();
        this.profit = deal.profit();
        this.reputationDelta = deal.reputationDelta();
        this.verdictPrice = deal.walkAway();
        this.verdictLineId = verdictLineId;
    }

    /** The verdict is the seller's own row of their line pair, as the screen shows it (CL-1). */
    public static DealResult of(DealRecord deal, ItemDef item, CustomerTypeDef seller) {
        return new DealResult(deal, item.nameLineId(), seller.gender().variant(seller.verdictBuyLineId()));
    }

    public String itemDefId() {
        return itemDefId;
    }

    public String itemLineId() {
        return itemLineId;
    }

    /** Whether the player bought: the result then shows the cost, not a profit. */
    public boolean bought() {
        return bought;
    }

    public long price() {
        return price;
    }

    public long costBasis() {
        return costBasis;
    }

    /** Null when the player bought. */
    public Long profit() {
        return profit;
    }

    /** Reputation changes arrive in a later phase (decision E), so this is 0 in the slice. */
    public int reputationDelta() {
        return reputationDelta;
    }

    /** No reputation change, so no reason line, in the slice. */
    public String reputationReasonId() {
        return null;
    }

    /** The exact price they'd have gone to (DR7). */
    public long verdictPrice() {
        return verdictPrice;
    }

    /** "He’d have taken {price}." or "She’d …": the seller's row, verdict_buy.m or verdict_buy.f (CL-1). */
    public String verdictLineId() {
        return verdictLineId;
    }

    /** The deal card arrives in Phase 21. */
    public boolean shareable() {
        return false;
    }
}
