package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.content.ComeBackTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Rarity;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.ScrapRules;
import java.util.ArrayList;
import java.util.List;

/**
 * Coming back after a gap (PRD F6 AC6, DR28): one cheap starter lot, and never a word about having been away. The gap
 * is counted in the phone's calendar days, from the last one the game saw.
 */
public final class WelcomeBack {

    private WelcomeBack() {
    }

    /** Whether today ends a gap of at least {@code gapDays}. A date that went back is never a return. */
    public static boolean due(long today, long lastSeen, int gapDays) {
        return today - lastSeen >= gapDays;
    }

    /**
     * The lot: common things, each of a different kind and all genuine, at a share of what they're worth. Never below
     * what scrapping them pays, its margin and ₹1 over, so it's worth taking to sell (HE-2).
     */
    public static StarterLot lot(ContentPack pack, Rng rng) {
        Tuning tuning = pack.tuning();
        ComeBackTuning numbers = tuning.comeBack();
        List<ItemDef> common = new ArrayList<>();
        for (ItemDef item : pack.items()) {
            if (item.rarity() == Rarity.COMMON) {
                common.add(item);
            }
        }
        List<OfferedItem> items = new ArrayList<>();
        long worth = 0;
        long scrap = 0;
        while (items.size() < numbers.starterItems() && !common.isEmpty()) {
            ItemDef item = common.remove(rng.nextInt(common.size()));
            OfferedItem made = ItemFactory.genuine(item, rng);
            items.add(made);
            worth = Money.add(worth, VisitFactory.worth(item, made.condition(), tuning));
            scrap = Money.add(scrap, item.scrapValue());
        }
        long floor = pack.steps().ceil(Money.add(ScrapRules.withMargin(scrap, tuning), 1));
        long price = pack.steps().floor(Money.applyBp(worth, numbers.starterPriceBp()));
        return new StarterLot(items, Math.max(floor, price), false);
    }
}
