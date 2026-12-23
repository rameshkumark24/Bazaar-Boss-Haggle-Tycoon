package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What scrap is worth, and what may be scrapped (DR4, DR9; PRD F5 AC6, F9 AC4; LLD §2.4). */
public final class ScrapRules {

    private ScrapRules() {
    }

    /**
     * What the scrap dealer gives for an item: its kind's scrap value, whatever its condition, fake or not, so the
     * price can't tell a fake (F4). It always sells at once (DR4), and below what any seller takes (DR9, HE-2).
     */
    public static long priceOf(ItemDef item) {
        return item.scrapValue();
    }

    /**
     * Scrap value and its margin, at least ₹1 more: what buying to scrap must never beat (DR9, HE-2). A seller takes no
     * less for an item, nor does the welcome-back lot for all of its own; each rounds it up onto the bazaar's grid.
     */
    public static long withMargin(long scrapValue, Tuning tuning) {
        return Money.add(scrapValue, Math.max(1, Money.applyBp(scrapValue, tuning.scrapMarginBp())));
    }

    /**
     * Whether these items can all go for scrap: each is in the godown, named once, and no buyer has asked for it
     * (HE-7). One that can't refuses them all, so what the player confirmed is what happens, or nothing does.
     */
    public static boolean canScrap(Godown godown, List<Long> itemIds) {
        Set<Long> named = new HashSet<>();
        for (long id : itemIds) {
            OwnedItem item = godown.find(id);
            if (item == null || item.reserved() || !named.add(id)) {
                return false;
            }
        }
        return true;
    }

    /** The items leave the godown for scrap. Returns what they bring between them. */
    public static long scrap(Godown godown, List<Long> itemIds, ContentPack pack) {
        Check.arg(canScrap(godown, itemIds), "only items that can go are scrapped");
        long total = 0;
        for (long id : itemIds) {
            total = Money.add(total, priceOf(pack.item(godown.removeScrapped(id).itemDefId())));
        }
        return total;
    }
}
