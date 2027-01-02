package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;

/**
 * What a haggle is over, as the player knows it (PRD F2): the item, what Inspect shows of it, what it's worth, what it
 * cost them when it's theirs to sell (Phase 30b), and whether this customer loves its kind (F3). It fills the
 * {@link HaggleView} and nothing else: no customer's rule is handed it, so none can learn what the player paid
 * (PRD §7.8).
 */
public final class Goods {

    /** A seller brought it, so the player hasn't paid for it yet. */
    static final long NOT_THEIRS = -1;

    final ItemDef item;
    final InspectView inspect;
    final long marketPrice;
    final long paid;
    final boolean loved;

    private Goods(ItemDef item, InspectView inspect, long marketPrice, long paid, boolean loved) {
        Check.arg(marketPrice >= 1, "a market price is at least ₹1");
        this.item = item;
        this.inspect = inspect;
        this.marketPrice = marketPrice;
        this.paid = paid;
        this.loved = loved;
    }

    /**
     * What a seller brings.
     *
     * @param marketPrice its worth in its condition, or a found-out fake's scrap value
     * @param loved whether this customer loves the item's category
     */
    public static Goods brought(ItemDef item, InspectView inspect, long marketPrice, boolean loved) {
        return new Goods(item, inspect, marketPrice, NOT_THEIRS, loved);
    }

    /** The player's own item, which a buyer wants: what it cost them, 0 for a gift. */
    public static Goods owned(ItemDef item, InspectView inspect, long marketPrice, long paid, boolean loved) {
        Check.arg(paid >= 0, "an item is paid for with ₹0 or more, not " + paid);
        return new Goods(item, inspect, marketPrice, paid, loved);
    }
}
