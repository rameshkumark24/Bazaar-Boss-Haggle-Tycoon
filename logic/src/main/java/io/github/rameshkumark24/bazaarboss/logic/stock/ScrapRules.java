package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;

/** What scrap is worth (DR4, DR9; LLD §2.4). */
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
}
