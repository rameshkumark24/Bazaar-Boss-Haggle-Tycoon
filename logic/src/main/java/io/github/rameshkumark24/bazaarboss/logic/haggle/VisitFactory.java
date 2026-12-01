package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Makes visits (DR6, DR9). A seller's walk-away price is fixed here, once, from the item, its condition and
 * the personality, never from anything the player did or paid, and never below the item's scrap value plus a
 * margin, so buying only to scrap never pays (HE-2).
 */
public final class VisitFactory {

    private VisitFactory() {
    }

    public static Visit walkInSeller(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            Tuning tuning, BazaarSteps steps, Rng rng) {
        Personality personality = Personalities.of(personalityDef);
        int condition = item.conditionMin() + rng.nextInt(item.conditionMax() - item.conditionMin() + 1);
        long walkAway = sellerWalkAway(item, condition, personality.walkAwayBp(), tuning, steps);
        long opening = steps.ceil(Money.applyBp(walkAway, Bp.WHOLE + personality.markupBp()));
        OfferedItem brings = new OfferedItem(item.id(), condition, false, Collections.<String>emptyList());
        return new Visit(id, type.id(), null, Direction.SELLS, null, brings, walkAway, opening,
                personality.patienceStart(), personality.moodStart(), VisitStatus.HAGGLING, false);
    }

    /** The haggle a visit opens with: the customer names their price first. */
    public static Haggle openHaggle(Visit visit) {
        Offer opening = new Offer(Party.CUSTOMER, visit.openingPrice(), visit.mood(), LineId.REASON_OPENING);
        return new Haggle(visit.id(), 0, new ArrayList<>(Collections.singletonList(opening)), false);
    }

    /** A seller's walk-away price, up on the bazaar grid, and at least ₹1 above scrap (DR9, HE-2). */
    static long sellerWalkAway(ItemDef item, int condition, int walkAwayBp, Tuning tuning, BazaarSteps steps) {
        long value = Money.applyBp(item.baseValue(), tuning.conditionBp(condition));
        long fromItem = Money.applyBp(value, walkAwayBp);
        long margin = Math.max(1, Money.applyBp(item.scrapValue(), tuning.scrapMarginBp()));
        return steps.ceil(Math.max(fromItem, Money.add(item.scrapValue(), margin)));
    }
}
