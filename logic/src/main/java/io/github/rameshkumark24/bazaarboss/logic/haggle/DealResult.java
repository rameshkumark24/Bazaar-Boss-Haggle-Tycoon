package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;

/**
 * A finished deal, as the deal result shows it (TRD §5.2; F2 AC5). The walk-away price leaves logic here, and
 * only here, as the verdict (DR7).
 */
public final class DealResult {

    /** The most marigolds a deal can earn (PRD F23). */
    public static final int MOST_MARIGOLDS = Marigolds.MOST;

    private final String itemDefId;
    private final String itemLineId;
    private final String artKit;
    private final boolean bought;
    private final long price;
    private final long costBasis;
    private final Long profit;
    private final int reputationDelta;
    private final String reputationReasonId;
    private final long verdictPrice;
    private final String verdictLineId;
    private final String farewellLineId;
    private final long marketPrice;
    private final boolean knownFake;
    private final long loanRepaid;
    private final long loanLeft;

    private DealResult(DealRecord deal, ItemDef item, String verdictLineId, String farewellLineId, long loanLeft) {
        this.itemDefId = deal.itemDefId();
        this.itemLineId = item.nameLineId();
        this.artKit = item.artKit();
        this.bought = deal.direction() == Direction.SELLS;
        this.price = deal.price();
        this.costBasis = deal.costBasis();
        this.profit = deal.profit();
        this.reputationDelta = deal.reputationDelta();
        this.reputationReasonId = deal.reputationReasonId();
        this.verdictPrice = deal.walkAway();
        this.verdictLineId = verdictLineId;
        this.farewellLineId = farewellLineId;
        this.marketPrice = deal.marketPrice();
        this.knownFake = deal.knownFake();
        this.loanRepaid = deal.loanRepaid();
        this.loanLeft = loanLeft;
    }

    /**
     * The verdict is the customer's own row of their line pair, as the screen shows it (CL-1): "He'd have taken"
     * after the player bought, "He'd have gone to" after they sold, in their personality's words, as what they say
     * is (F3; Phase 26).
     *
     * @param loanLeft what's still to pay back of Periyappa's loan, ₹, or 0: none is open
     */
    public static DealResult of(DealRecord deal, ItemDef item, CustomerTypeDef customer, PersonalityDef personality,
            long loanLeft) {
        String verdict = deal.direction() == Direction.SELLS ? customer.verdictBuyLineId()
                : customer.verdictSellLineId();
        String farewell = Dialogue.farewell(personality, Dialogue.DEAL, deal.visitId());
        return new DealResult(deal, item,
                customer.gender().variant(Dialogue.about(personality, verdict, deal.visitId())),
                farewell == null ? null : customer.gender().variant(farewell), loanLeft);
    }

    public String itemDefId() {
        return itemDefId;
    }

    public String itemLineId() {
        return itemLineId;
    }

    /** How the item is drawn: its shape and material (DESIGN §2.7, 14), for the deal card's picture (F12). */
    public String artKit() {
        return artKit;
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

    /** How far reputation moved, or 0 (F8 AC1). */
    public int reputationDelta() {
        return reputationDelta;
    }

    /** The line that says why, its {n} the signed change: "−3 reputation: lowballed a collector." Null at 0. */
    public String reputationReasonId() {
        return reputationReasonId;
    }

    /** The exact price they'd have gone to (DR7). */
    public long verdictPrice() {
        return verdictPrice;
    }

    /**
     * The customer's row (CL-1): after buying, "He’d have taken {price}." (verdict_buy.m or .f, or their
     * personality's version); after selling, "He’d have gone to {price}." (verdict_sell).
     */
    public String verdictLineId() {
        return verdictLineId;
    }

    /** What the customer says as the deal closes: their row of the pair. Null when they say nothing. */
    public String farewellLineId() {
        return farewellLineId;
    }

    /**
     * The item's market price as the deal was made, which the card compares the price with (F2 AC5): a found-out
     * fake's is its scrap value.
     */
    public long marketPrice() {
        return marketPrice;
    }

    /** Whether the player had found the item a fake: the card compares with a fake's worth (Phase 15). */
    public boolean knownFake() {
        return knownFake;
    }

    /**
     * How far the price was on the player's side of the market price, ₹: below it when they bought, above it
     * when they sold. Below 0 when it was on the wrong side: "₹60 above market" after buying.
     */
    public long marketGain() {
        return bought ? Money.subtract(marketPrice, price) : Money.subtract(price, marketPrice);
    }

    /** How well it was bargained, in marigolds, 0 to {@link Marigolds#MOST} (PRD F23; Phase 30e). */
    public int marigolds() {
        return Marigolds.of(bought, price, marketPrice, verdictPrice, costBasis);
    }

    /** What of the price went back to Periyappa, ₹ (DR3): the card says so, since the cash rose by less. Or 0. */
    public long loanRepaid() {
        return loanRepaid;
    }

    /** What's still to pay back after it, ₹: 0 once this sale cleared the loan. */
    public long loanLeft() {
        return loanLeft;
    }

    /** Whether it can be shared as a deal card (F12): a sale at a profit. A purchase has no "sold" price yet. */
    public boolean shareable() {
        return !bought && profit > 0;
    }
}
