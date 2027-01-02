package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Makes a morning's lot (PRD F5; DR15): its size, its items, drawn as a seller's are (rarity, condition, fake or
 * genuine at the item's chance, F4), and which of them the peek shows. Everything is drawn here, before the peek,
 * and nothing after it reads the player's cash, their progress or the bids. One thing before it does, in the player's
 * favour: a lot that would open too dear for their cash gives way to a small sack (Phase 30j).
 */
public final class LotFactory {

    private LotFactory() {
    }

    /** The morning's lot, for a player with this much cash. */
    public static Lot make(ContentPack pack, long cash, Rng rng) {
        return within(pack.items(), false, pack, cash, rng);
    }

    /** Today's special lot (DR26): every item of this category, drawn the same way, and every one genuine. */
    public static Lot themed(ContentPack pack, String categoryId, long cash, Rng rng) {
        return within(pack.itemsOf(categoryId), true, pack, cash, rng);
    }

    /** A lot of these, or, when it would open too dear for this cash, the fewest of the cheapest of them. */
    private static Lot within(List<ItemDef> from, boolean genuine, ContentPack pack, long cash, Rng rng) {
        AuctionTuning auction = pack.tuning().auction();
        int size = auction.lotMin() + rng.nextInt(auction.lotMax() - auction.lotMin() + 1);
        Lot lot = make(from, genuine, size, pack.tuning(), rng);
        if (AuctionRules.openingShare(lot, pack) <= Money.applyBp(cash, auction.smallSack().openingOfCashBp())) {
            return lot;
        }
        List<ItemDef> cheapest = new ArrayList<>(from);
        Collections.sort(cheapest, (a, b) -> Long.compare(a.baseValue(), b.baseValue()));
        return make(cheapest.subList(0, Math.min(cheapest.size(), auction.smallSack().kinds())), genuine,
                auction.lotMin(), pack.tuning(), rng);
    }

    private static Lot make(List<ItemDef> from, boolean genuine, int size, Tuning tuning, Rng rng) {
        AuctionTuning auction = tuning.auction();
        List<OfferedItem> items = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            ItemDef item = ItemFactory.draw(from, tuning, rng);
            items.add(genuine ? ItemFactory.genuine(item, rng) : ItemFactory.make(item, false, rng));
        }
        // The peek: the first few of a partial shuffle, so each item is as likely to show as any other.
        int[] order = new int[size];
        for (int i = 0; i < size; i++) {
            order[i] = i;
        }
        List<Integer> peek = new ArrayList<>();
        for (int k = 0; k < auction.peekShown(); k++) {
            int j = k + rng.nextInt(size - k);
            int swap = order[k];
            order[k] = order[j];
            order[j] = swap;
            peek.add(order[k]);
        }
        Collections.sort(peek);
        return new Lot(items, peek);
    }
}
