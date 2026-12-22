package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.List;

/** What each item of a won lot cost (PRD F5 AC5; Phase 17, moved here from the hammer by Phase 18). */
public final class RevealRules {

    private RevealRules() {
    }

    /**
     * The lot's price shared between its items by what each is worth in its condition, so a later sale's profit is
     * fair; the last takes what rounding leaves, so together they cost the price exactly. A fake counts as genuine:
     * nothing here may tell the two apart before an Inspect (F4).
     */
    public static long[] costs(Auction won, ContentPack pack) {
        Check.arg(won.status() == AuctionStatus.SOLD && won.playerLeads(), "only a lot the player won cost them");
        List<OfferedItem> items = won.lot().items();
        long[] costs = new long[items.size()];
        long total = 0;
        for (int i = 0; i < costs.length; i++) {
            costs[i] = VisitFactory.worth(pack.item(items.get(i).itemDefId()), items.get(i).condition(),
                    pack.tuning());
            total = Math.addExact(total, costs[i]);
        }
        long left = won.currentBid();
        for (int i = 0; i < costs.length; i++) {
            costs[i] = i == costs.length - 1 ? left : Math.multiplyExact(won.currentBid(), costs[i]) / total;
            left -= costs[i];
        }
        return costs;
    }
}
