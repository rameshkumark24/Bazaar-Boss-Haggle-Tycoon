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
import io.github.rameshkumark24.bazaarboss.logic.player.Reputation;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Makes visits (DR6, DR9). A walk-away price is fixed here, once, from the item, its condition and the
 * personality, never from anything the player did or paid. Each customer's is drawn a little either side of
 * their personality's usual share, so the market price on screen never gives it away (DR6, Phase 12a). A
 * seller's is never below the item's scrap value plus a margin, so buying only to scrap never pays (HE-2).
 * Whether the customer loves the item's category (F3) is read from content, never stored. The player's
 * reputation is read here too, as the customer arrives, and never again (DR23): it sets how patient they start
 * and how far past their line they open (F8). A visit starts out waiting; its haggle opens when they're served.
 */
public final class VisitFactory {

    private VisitFactory() {
    }

    public static Visit walkInSeller(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            Tuning tuning, BazaarSteps steps, Rng rng, int reputation) {
        OfferedItem brings = ItemFactory.make(item, Personalities.of(personalityDef).sellsFakes(), rng);
        return walkInSeller(id, type, personalityDef, item, brings, tuning, steps, rng, reputation);
    }

    /**
     * A seller who brings this item, already made: a new game's first, whose lamp is genuine (F1). Their prices
     * are a genuine one's, fake or not: a seller never names a fake's price (PRD F4, Phase 15).
     */
    public static Visit walkInSeller(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            OfferedItem brings, Tuning tuning, BazaarSteps steps, Rng rng, int reputation) {
        return seller(id, type, personalityDef, item, brings, tuning, steps, rng, reputation, Long.MAX_VALUE, 0);
    }

    /**
     * Today's special visitor (DR26): a seller with a genuine item, who'd take less than their type usually would, by
     * {@code visitorOffBp} of what it's worth; never below scrap and its margin (HE-2).
     */
    public static Visit specialVisitor(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            Tuning tuning, BazaarSteps steps, Rng rng, int reputation) {
        return seller(id, type, personalityDef, item, ItemFactory.genuine(item, rng), tuning, steps, rng, reputation,
                Long.MAX_VALUE, tuning.comeBack().visitorOffBp());
    }

    /**
     * A seller who asks no more than {@code cash} (DR4; {@link AffordableSeller}): their usual price when it fits, or
     * all the cash, with their walk-away price as far below it as their personality keeps it, and never below scrap and
     * its margin (DR9).
     */
    static Visit sellerWithin(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            Tuning tuning, BazaarSteps steps, Rng rng, int reputation, long cash) {
        OfferedItem brings = ItemFactory.make(item, Personalities.of(personalityDef).sellsFakes(), rng);
        return seller(id, type, personalityDef, item, brings, tuning, steps, rng, reputation, cash, 0);
    }

    private static Visit seller(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            OfferedItem brings, Tuning tuning, BazaarSteps steps, Rng rng, int reputation, long cash, int offBp) {
        Check.arg(type.sells(), type.id() + " doesn't sell");
        Check.arg(brings.itemDefId().equals(item.id()), "the seller brings a " + item.id() + ", not a "
                + brings.itemDefId());
        Personality personality = Personalities.of(personalityDef);
        int condition = brings.condition();
        boolean loved = type.loves(item.categoryId());
        int share = personality.walkAwayBp(Direction.SELLS, loved) + spreadBp(rng, tuning) - offBp;
        long walkAway = sellerWalkAway(item, condition, share, tuning, steps);
        int gap = sellerGapBp(personality, reputation, tuning);
        long opening = steps.ceil(Money.applyBp(walkAway, Bp.WHOLE + gap));
        if (opening > cash) {
            long floor = sellerFloor(item, tuning, steps);
            opening = steps.floor(cash);
            Check.arg(opening >= floor, "a seller of a " + item.id() + " takes at least " + floor + ", not " + cash);
            walkAway = Math.max(floor, steps.ceil(opening * Bp.WHOLE / (Bp.WHOLE + gap)));
        }
        int patience = Reputation.patienceStart(personality.patienceStart(), reputation, tuning.reputation());
        return new Visit(id, type.id(), null, Direction.SELLS, null, brings, walkAway, opening, patience, patience,
                personality.moodStart(), VisitStatus.WAITING, false);
    }

    /**
     * A customer who wants to buy one of the player's items. Their walk-away price is the most they'd pay: from
     * the item, its condition and their personality, drawn a little either side of its usual share (DR6), and
     * {@code bohniBp} lower before the stall's first sale of the day, "for luck" (PRD F2, bohni). They open
     * below it.
     *
     * @param bohni whether the stall's first sale of the day is still to come
     */
    public static Visit buyer(long id, CustomerTypeDef type, PersonalityDef personalityDef, ItemDef item,
            int condition, long ownedItemId, Tuning tuning, BazaarSteps steps, Rng rng, int reputation,
            boolean bohni) {
        Check.arg(type.buys(), type.id() + " doesn't buy");
        Personality personality = Personalities.of(personalityDef);
        boolean loved = type.loves(item.categoryId());
        int share = personality.walkAwayBp(Direction.BUYS, loved) + spreadBp(rng, tuning);
        long walkAway = buyerWalkAway(item, condition, share, tuning, steps, bohni);
        int gap = Reputation.openingGapBp(personality.openingGapBp(Direction.BUYS), reputation, tuning.reputation());
        long opening = Math.max(steps.next(0), steps.floor(Money.applyBp(walkAway, Bp.WHOLE - gap)));
        int patience = Reputation.patienceStart(personality.patienceStart(), reputation, tuning.reputation());
        return new Visit(id, type.id(), null, Direction.BUYS, ownedItemId, null, walkAway, opening, patience,
                patience, personality.moodStart(), VisitStatus.WAITING, false);
    }

    /** The haggle a waiting visit opens with: the customer names their price first. */
    public static Haggle openHaggle(Visit visit) {
        return openHaggle(visit, false);
    }

    /**
     * The haggle a waiting visit opens with, and it's haggling from now. A buyer before the day's first sale says
     * it's bohni, "for luck".
     */
    public static Haggle openHaggle(Visit visit, boolean bohni) {
        return openHaggle(visit, visit.direction() == Direction.SELLS ? LineId.REASON_OPENING
                : bohni ? LineId.REASON_BOHNI : LineId.REASON_BUYER_OPENING);
    }

    /** The same, opening with this line: a regular's is about the last deal with them (F3 AC2). */
    public static Haggle openHaggle(Visit visit, String reason) {
        Check.state(visit.status == VisitStatus.WAITING, "only a waiting visit opens a haggle, not " + visit.status);
        visit.status = VisitStatus.HAGGLING;
        Offer opening = new Offer(Party.CUSTOMER, visit.openingPrice(), visit.mood(), reason);
        return new Haggle(visit.id(), 0, new ArrayList<>(Collections.singletonList(opening)), false);
    }

    /** A seller's walk-away price, up on the bazaar grid, and at least ₹1 above scrap (DR9, HE-2). */
    static long sellerWalkAway(ItemDef item, int condition, int walkAwayBp, Tuning tuning, BazaarSteps steps) {
        long fromItem = Money.applyBp(worth(item, condition, tuning), walkAwayBp);
        return Math.max(steps.ceil(fromItem), sellerFloor(item, tuning, steps));
    }

    /** The least any seller takes for this item: its scrap value and the margin, at least ₹1 (DR9, HE-2). */
    static long sellerFloor(ItemDef item, Tuning tuning, BazaarSteps steps) {
        long margin = Math.max(1, Money.applyBp(item.scrapValue(), tuning.scrapMarginBp()));
        return steps.ceil(Money.add(item.scrapValue(), margin));
    }

    /** How far past their walk-away price a seller opens: their personality's gap, by the player's name (F8). */
    static int sellerGapBp(Personality personality, int reputation, Tuning tuning) {
        return Reputation.openingGapBp(personality.openingGapBp(Direction.SELLS), reputation, tuning.reputation());
    }

    /**
     * A buyer's walk-away price, down on the bazaar grid, and never below its lowest price above ₹0. Bohni takes
     * {@code bohniBp} off it.
     */
    static long buyerWalkAway(ItemDef item, int condition, int walkAwayBp, Tuning tuning, BazaarSteps steps,
            boolean bohni) {
        long most = Money.applyBp(worth(item, condition, tuning), walkAwayBp);
        if (bohni) {
            most = Money.applyBp(most, Bp.WHOLE - tuning.bohniBp());
        }
        return Math.max(steps.next(0), steps.floor(most));
    }

    /**
     * How far from their personality's usual share this customer's walk-away price is drawn: uniform, up to
     * {@code walkAwaySpreadBp} of the item's worth either side (DR6). It always takes one draw, even at 0, so a
     * tuning change never shifts the draws that follow.
     */
    static int spreadBp(Rng rng, Tuning tuning) {
        int spread = tuning.walkAwaySpreadBp();
        return rng.nextInt(2 * spread + 1) - spread;
    }

    /** What an item is worth in this condition: its market price (PRD F2, Phase 12a). */
    public static long worth(ItemDef item, int condition, Tuning tuning) {
        return Money.applyBp(item.baseValue(), tuning.conditionBp(condition));
    }

    /**
     * The market price the haggle and the deal card show: a genuine one's in this condition, until the player has
     * found the clue that gives a fake away; then its real worth, its scrap value (the owner, 2026-12-15). Customers'
     * walk-away prices never read it: they're fixed from {@link #worth} when the visit is made (DR6).
     */
    public static long knownWorth(ItemDef item, int condition, boolean knownFake, Tuning tuning) {
        return knownFake ? item.scrapValue() : worth(item, condition, tuning);
    }
}
