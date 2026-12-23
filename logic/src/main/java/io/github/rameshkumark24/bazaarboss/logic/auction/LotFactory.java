package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Makes a morning's lot (PRD F5; DR15): its size, its items, drawn as a seller's are (rarity, condition, fake or
 * genuine at the item's chance, F4), and which of them the peek shows. Everything is drawn here, before the peek,
 * and nothing after it reads the player's cash, their progress or the bids.
 */
public final class LotFactory {

    private LotFactory() {
    }

    public static Lot make(ContentPack pack, Rng rng) {
        return make(pack.items(), false, pack.tuning(), rng);
    }

    /** Today's special lot (DR26): every item of this category, drawn the same way, and every one genuine. */
    public static Lot themed(ContentPack pack, String categoryId, Rng rng) {
        return make(pack.itemsOf(categoryId), true, pack.tuning(), rng);
    }

    private static Lot make(List<ItemDef> from, boolean genuine, Tuning tuning, Rng rng) {
        AuctionTuning auction = tuning.auction();
        int size = auction.lotMin() + rng.nextInt(auction.lotMax() - auction.lotMin() + 1);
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
