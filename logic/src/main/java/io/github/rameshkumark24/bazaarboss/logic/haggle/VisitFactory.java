package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Makes visits (DR6, DR9). A walk-away price is fixed here, once, from the item, its condition and the
 * personality, never from anything the player did or paid. A seller's is never below the item's scrap value
 * plus a margin, so buying only to scrap never pays (HE-2). Whether the customer loves the item's category
 * (F3) is read from content, never stored.
 */
public final class VisitFactory {

    private VisitFactory() {
    }

    public static Visit walkInSeller(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            Tuning tuning, BazaarSteps steps, Rng rng) {
        Check.arg(type.sells(), type.id() + " doesn't sell");
        Personality personality = Personalities.of(personalityDef);
        int condition = item.conditionMin() + rng.nextInt(item.conditionMax() - item.conditionMin() + 1);
        boolean loved = type.loves(item.categoryId());
        long walkAway = sellerWalkAway(item, condition, personality.walkAwayBp(Direction.SELLS, loved), tuning, steps);
        long opening = steps.ceil(Money.applyBp(walkAway, Bp.WHOLE + personality.openingGapBp(Direction.SELLS)));
        OfferedItem brings = new OfferedItem(item.id(), condition, false, Collections.<String>emptyList());
        return new Visit(id, type.id(), null, Direction.SELLS, null, brings, walkAway, opening,
                personality.patienceStart(), personality.moodStart(), VisitStatus.HAGGLING, false);
    }

    /**
     * A customer who wants to buy one of the player's items. Their walk-away price is the most they'd pay: from
     * the item, its condition and their personality. They open below it.
     */
    public static Visit buyer(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            int condition, long ownedItemId, Tuning tuning, BazaarSteps steps) {
        Check.arg(type.buys(), type.id() + " doesn't buy");
        Personality personality = Personalities.of(personalityDef);
        boolean loved = type.loves(item.categoryId());
        long walkAway = buyerWalkAway(item, condition, personality.walkAwayBp(Direction.BUYS, loved), tuning, steps);
        long opening = Math.max(steps.next(0), steps.floor(Money.applyBp(walkAway,
                Bp.WHOLE - personality.openingGapBp(Direction.BUYS))));
        return new Visit(id, type.id(), null, Direction.BUYS, ownedItemId, null, walkAway, opening,
                personality.patienceStart(), personality.moodStart(), VisitStatus.HAGGLING, false);
    }

    /** The haggle a visit opens with: the customer names their price first. */
    public static Haggle openHaggle(Visit visit) {
        String reason = visit.direction() == Direction.SELLS ? LineId.REASON_OPENING : LineId.REASON_BUYER_OPENING;
        Offer opening = new Offer(Party.CUSTOMER, visit.openingPrice(), visit.mood(), reason);
        return new Haggle(visit.id(), 0, new ArrayList<>(Collections.singletonList(opening)), false);
    }

    /** A seller's walk-away price, up on the bazaar grid, and at least ₹1 above scrap (DR9, HE-2). */
    static long sellerWalkAway(ItemDef item, int condition, int walkAwayBp, Tuning tuning, BazaarSteps steps) {
        long fromItem = Money.applyBp(worth(item, condition, tuning), walkAwayBp);
        long margin = Math.max(1, Money.applyBp(item.scrapValue(), tuning.scrapMarginBp()));
        return steps.ceil(Math.max(fromItem, Money.add(item.scrapValue(), margin)));
    }

    /** A buyer's walk-away price, down on the bazaar grid, and never below its lowest price above ₹0. */
    static long buyerWalkAway(ItemDef item, int condition, int walkAwayBp, Tuning tuning, BazaarSteps steps) {
        return Math.max(steps.next(0), steps.floor(Money.applyBp(worth(item, condition, tuning), walkAwayBp)));
    }

    /** What an item is worth in this condition. */
    public static long worth(ItemDef item, int condition, Tuning tuning) {
        return Money.applyBp(item.baseValue(), tuning.conditionBp(condition));
    }
}
