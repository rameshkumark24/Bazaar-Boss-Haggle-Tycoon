package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Marigolds;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The kanakku, as its one screen shows it (PRD F10; TRD §5.2). {@link #PARTS} is its order, the rule that the day
 * ends on a high (DR29): the best deal first, tomorrow's teaser last, and a loss in between, never the last word.
 */
public final class KanakkuView {

    /** One part of the screen. */
    public enum Part {
        BEST_DEAL,
        PROFIT,
        REPUTATION,
        DEALS,
        LESSONS,
        BEST_EVER,
        TEASER
    }

    /** The parts, from the top (F10). */
    public static final List<Part> PARTS = Collections.unmodifiableList(Arrays.asList(Part.BEST_DEAL, Part.PROFIT,
            Part.REPUTATION, Part.DEALS, Part.LESSONS, Part.BEST_EVER, Part.TEASER));

    private final List<Deal> deals;
    private final Deal best;
    private final long profit;
    private final int foundOutChange;
    private final List<String> lessonLineIds;
    private final Deal bestEver;
    private final boolean soldBefore;
    private final String teaserLineId;

    private KanakkuView(List<Deal> deals, Deal best, long profit, int foundOutChange, List<String> lessonLineIds,
            Deal bestEver, boolean soldBefore, String teaserLineId) {
        this.deals = Collections.unmodifiableList(deals);
        this.best = best;
        this.profit = profit;
        this.foundOutChange = foundOutChange;
        this.lessonLineIds = Collections.unmodifiableList(lessonLineIds);
        this.bestEver = bestEver;
        this.soldBefore = soldBefore;
        this.teaserLineId = teaserLineId;
    }

    /**
     * @param bestEver the sale with the highest profit ever, today's included, or null before the first sale; one at a
     *         loss is no best deal (DR29)
     * @param teaserLineId tomorrow's teaser (DR27)
     */
    public static KanakkuView of(Kanakku day, DealRecord bestEver, String teaserLineId, ContentPack pack) {
        List<Deal> deals = new ArrayList<>();
        for (DealRecord deal : day.deals()) {
            deals.add(Deal.of(deal, pack));
        }
        List<String> lessons = new ArrayList<>();
        if (day.hasLoss()) {
            lessons.add(LineId.EVENING_LOSS);
        }
        if (day.hasFoundOut()) {
            lessons.add(LineId.EVENING_FOUND_OUT);
        }
        boolean celebrated = bestEver != null && bestEver.profit() > 0;
        return new KanakkuView(deals, day.best() == null ? null : Deal.of(day.best(), pack), day.profit(),
                day.foundOutChange(), lessons, celebrated ? Deal.of(bestEver, pack) : null, bestEver != null,
                teaserLineId);
    }

    /** Today's deals, in the order they were made; empty: "No deals today" (F10). */
    public List<Deal> deals() {
        return deals;
    }

    /** What today's sales put in the goal's bar, ₹: each one's profit, and nothing for one without (F7). */
    public long towardGoal() {
        long all = 0;
        for (Deal deal : deals) {
            all += deal.bought() ? 0 : Math.max(0, deal.profit());
        }
        return all;
    }

    /** The most marigolds the day's deals could have earned: {@link Marigolds#MOST} each. */
    public int marigoldsMost() {
        return deals.size() * Marigolds.MOST;
    }

    /** The day's marigolds, over every deal (PRD F23; Phase 30e). */
    public int marigolds() {
        int all = 0;
        for (Deal deal : deals) {
            all += deal.marigolds();
        }
        return all;
    }

    /** The day's best deal, or null: no sale made a profit. */
    public Deal best() {
        return best;
    }

    /** The day's profit, ₹: below 0 after a day of losses. */
    public long profit() {
        return profit;
    }

    /** What buyers finding out fakes did to reputation, 0 or below (DR22). */
    public int foundOutChange() {
        return foundOutChange;
    }

    /** Why, as a line ID: a buyer found out a fake; null when reputation didn't move at the day's end. */
    public String foundOutReasonId() {
        return foundOutChange == 0 ? null : LineId.REPUTATION_FOUND_OUT;
    }

    /** The day's Lessons, each once however many deals taught it (F10 AC2; Q5). */
    public List<String> lessonLineIds() {
        return lessonLineIds;
    }

    /** The best deal ever, or null: no sale has made a profit yet (F10). */
    public Deal bestEver() {
        return bestEver;
    }

    /** Whether the player has sold anything yet, at a profit or not: before that, "Your first deal will show here." */
    public boolean soldBefore() {
        return soldBefore;
    }

    /** Whether today set it. */
    public boolean bestEverIsToday() {
        return best != null && bestEver != null && best.seq == bestEver.seq;
    }

    /** Whether today's deals were all purchases: only then is what was bought still there to sell tomorrow. */
    public boolean onlyBought() {
        for (Deal deal : deals) {
            if (!deal.bought()) {
                return false;
            }
        }
        return !deals.isEmpty();
    }

    /** Tomorrow's teaser, or null: this evening's save has none, and the day ends without one. */
    public String teaserLineId() {
        return teaserLineId;
    }

    /** One deal, as the kanakku lists it. */
    public static final class Deal {

        private final long seq;
        private final String itemLineId;
        private final String artKit;
        private final boolean bought;
        private final long price;
        private final long cost;
        private final Long profit;
        private final boolean foundOut;
        private final int marigolds;

        private Deal(long seq, String itemLineId, String artKit, boolean bought, long price, long cost, Long profit,
                boolean foundOut, int marigolds) {
            this.seq = seq;
            this.itemLineId = itemLineId;
            this.artKit = artKit;
            this.bought = bought;
            this.price = price;
            this.cost = cost;
            this.profit = profit;
            this.foundOut = foundOut;
            this.marigolds = marigolds;
        }

        static Deal of(DealRecord deal, ContentPack pack) {
            ItemDef item = pack.item(deal.itemDefId());
            boolean bought = deal.direction() == Direction.SELLS;
            return new Deal(deal.seq(), item.nameLineId(), item.artKit(), bought, deal.price(), deal.costBasis(),
                    deal.profit(), deal.unknownFake(),
                    Marigolds.of(bought, deal.price(), deal.marketPrice(), deal.walkAway(), deal.costBasis()));
        }

        /** The item's name, as a line ID. */
        public String itemLineId() {
            return itemLineId;
        }

        /** How it's drawn, {@code shape:material}. */
        public String artKit() {
            return artKit;
        }

        /** Whether the player bought it; otherwise they sold it. */
        public boolean bought() {
            return bought;
        }

        public long price() {
            return price;
        }

        /** What the item had cost, ₹. */
        public long cost() {
            return cost;
        }

        /** A sale's profit, ₹, below 0 at a loss; null when the player bought. */
        public Long profit() {
            return profit;
        }

        /** How well it was bargained, in marigolds (PRD F23). */
        public int marigolds() {
            return marigolds;
        }

        /** Whether its buyer found out it was a fake (Q5). */
        public boolean foundOut() {
            return foundOut;
        }
    }
}
