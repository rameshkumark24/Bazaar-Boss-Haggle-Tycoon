package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A seller whose first price the player can pay (DR4; PRD F11 AC3). They bring something they'd usually ask no more
 * than the player's cash for; with too little cash for that, one of the cheapest things there are, asking all the cash.
 * They still never go below scrap and its margin (DR9), so buying from them to scrap loses, as it always does (HE-2).
 */
public final class AffordableSeller {
    private AffordableSeller() {
    }

    /** The least any seller could take for anything (DR9), ₹: with less than this, nobody can sell to the player. */
    public static long leastPrice(ContentPack pack) {
        long least = Long.MAX_VALUE;
        for (ItemDef item : pack.items()) {
            least = Math.min(least, VisitFactory.sellerFloor(item, pack.tuning(), pack.steps()));
        }
        return least;
    }

    /** This seller, with something the player can pay for. Their item, condition and personality are drawn as any. */
    public static Visit make(long id, CustomerTypeDef type, ContentPack pack, Rng rng, int reputation, long cash) {
        Check.arg(cash >= leastPrice(pack), "with " + cash + " in cash, no seller can be paid");
        PersonalityDef personality = pack.personality(type.personalityId());
        ItemDef item = ItemFactory.draw(within(cash, type, pack, reputation), pack.tuning(), rng);
        return VisitFactory.sellerWithin(id, type, personality, item, pack.tuning(), pack.steps(), rng, reputation,
                cash);
    }

    /**
     * What this seller might bring for this cash: every item they'd usually ask no more than that for in its worst
     * condition; or, when there's none, those of the lowest value they could still let go for it.
     */
    static List<ItemDef> within(long cash, CustomerTypeDef type, ContentPack pack, int reputation) {
        List<ItemDef> usual = new ArrayList<>();
        List<ItemDef> cheapest = new ArrayList<>();
        for (ItemDef item : pack.items()) {
            if (VisitFactory.sellerFloor(item, pack.tuning(), pack.steps()) > cash) {
                continue;
            }
            if (usualPrice(item, type, pack, reputation) <= cash) {
                usual.add(item);
            }
            if (!cheapest.isEmpty() && item.baseValue() < cheapest.get(0).baseValue()) {
                cheapest.clear();
            }
            if (cheapest.isEmpty() || item.baseValue() == cheapest.get(0).baseValue()) {
                cheapest.add(item);
            }
        }
        return Collections.unmodifiableList(usual.isEmpty() ? cheapest : usual);
    }

    /** What this seller usually asks for the item at its worst, in the middle of the spread (DR6). */
    private static long usualPrice(ItemDef item, CustomerTypeDef type, ContentPack pack, int reputation) {
        Tuning tuning = pack.tuning();
        Personality personality = Personalities.of(pack.personality(type.personalityId()));
        long walkAway = VisitFactory.sellerWalkAway(item, item.conditionMin(),
                personality.walkAwayBp(Direction.SELLS, type.loves(item.categoryId())), tuning, pack.steps());
        return pack.steps().ceil(Money.applyBp(walkAway, Bp.WHOLE
                + VisitFactory.sellerGapBp(personality, reputation, tuning)));
    }
}
