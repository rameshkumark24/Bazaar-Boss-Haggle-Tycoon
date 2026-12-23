package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.SpecialDef;
import io.github.rameshkumark24.bazaarboss.logic.content.StallTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.AffordableSeller;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Today's customers at the stall (PRD F6, DR40): who arrives, and serving one. Each arrives from the day's plan
 * (day.DayPlanner) and decides then whether to buy or sell, from what's on display, drawn from the game's own
 * randomness (TRD §4.3). They read reputation as they arrive (DR23).
 */
final class Customers {

    private Customers() {
    }

    /** Every customer type, in the pack's order: what a day is planned from. */
    static List<String> typeIds(ContentPack pack) {
        List<String> ids = new ArrayList<>();
        for (CustomerTypeDef type : pack.customerTypes()) {
            ids.add(type.id());
        }
        return ids;
    }

    /**
     * Customers arrive until the line is full or nobody is left to come (DR40). A buyer asks for an item on display
     * that nobody has asked for (F6 AC2), and holds it from now, so it's never sold twice (PRD §7.10). A type that
     * both buys and sells buys half the time when there is such an item. One that only buys, with nothing for
     * them, comes later in the day; when nobody waits and nobody else can come, they don't come today, so the day
     * can end.
     */
    static void arrive(GameState state, ContentPack pack) {
        DayState day = state.day();
        StallTuning stall = pack.tuning().stall();
        Display display = new Display(state.godown(), state.displaySlots(pack));
        int skipped = 0;
        while (day.waiting().size() < stall.waitingAtOnce() && !day.toCome().isEmpty()) {
            if (skipped == day.toCome().size()) {
                if (day.waiting().isEmpty() && day.haggle() == null) {
                    while (!day.toCome().isEmpty()) {
                        day.dropNextToCome();
                    }
                }
                return;
            }
            CustomerTypeDef type = pack.customerType(day.toCome().get(0));
            List<OwnedItem> stock = display.forBuyers();
            boolean buys = type.buys() && !stock.isEmpty() && (!type.sells() || state.rng().nextInt(2) == 0);
            if (!buys && !type.sells()) {
                day.deferNextToCome();
                skipped++;
                continue;
            }
            day.takeNextToCome();
            day.queue(Regulars.recognise(state, pack, buys
                    ? buyerFor(state, pack, type, stock.get(state.rng().nextInt(stock.size())))
                    : sellerFor(state, pack, type)));
            skipped = 0;
        }
    }

    /**
     * The player serves a waiting customer, and their haggle opens (F6 AC3); a buyer before the day's first sale
     * says it's bohni (PRD F2). The item is seen: the first of its kind counts toward "Found X of 40" (F4 AC4). A buyer whose item has gone since they arrived (HE-7) asks for another on display
     * in the same category that nobody has asked for, with their prices drawn afresh for it; with none, they leave
     * quietly, with no reputation change.
     *
     * @return false when they left instead
     */
    static boolean serve(GameState state, ContentPack pack, Visit visit) {
        Visit served = visit;
        if (visit.direction() == Direction.BUYS) {
            served = stillWanted(state, pack, visit);
            if (served == null) {
                visit.leaveQuietly();
                return false;
            }
        }
        boolean bohni = served.direction() == Direction.BUYS && !state.day().bohniDone();
        String remembers = Regulars.openingLine(state, served);
        meet(state, served, remembers == null ? VisitFactory.openHaggle(served, bohni)
                : VisitFactory.openHaggle(served, remembers));
        return true;
    }

    /**
     * Today's special visitor (DR26): met at once, ahead of anyone waiting, with their genuine item at a better price
     * than their type's usual.
     */
    static void meetSpecial(GameState state, ContentPack pack, SpecialDef special) {
        CustomerTypeDef type = pack.customerType(special.customerTypeId());
        Visit visitor = VisitFactory.specialVisitor(state.takeId(), type, pack.personality(type.personalityId()),
                pack.item(special.bringsItemId()), pack.tuning(), pack.steps(), state.rng(),
                state.player().reputation());
        meet(state, visitor, VisitFactory.openHaggle(visitor));
    }

    /** The haggle opens, and its item is seen: the first of its kind counts toward "Found X of 40" (F4 AC4). */
    private static void meet(GameState state, Visit served, Haggle haggle) {
        state.day().serve(served, haggle);
        state.stats().noteHaggle();
        Long wanted = served.wantsItemId();
        state.records().discover(wanted == null ? served.itemDefId() : state.godown().item(wanted).itemDefId());
    }

    /**
     * The customer the last kanakku teased, first in the line (DR27): a seller with the item it named, or a buyer who
     * wants one of the player's in its category: on display if there is one, or else from the godown, since they were
     * promised it. When all of those are fakes the player has found out since, they still want one: inspecting never
     * breaks a promise, and what to ask for it is the player's choice (DR22). If the player has scrapped the last of
     * it, nothing is left to want, and that type comes as on any day.
     */
    static void arriveTeased(GameState state, ContentPack pack, TeaserDef teaser) {
        CustomerTypeDef type = pack.customerType(teaser.customerTypeId());
        if (!teaser.wants()) {
            state.day().takeNextToCome();
            state.day().queue(Regulars.recognise(state, pack, VisitFactory.walkInSeller(state.takeId(), type,
                    pack.personality(type.personalityId()), pack.item(teaser.bringsItemId()), pack.tuning(),
                    pack.steps(), state.rng(), state.player().reputation())));
            return;
        }
        OwnedItem wanted = null;
        for (OwnedItem item : state.godown().items()) {
            boolean fits = !item.reserved()
                    && pack.item(item.itemDefId()).categoryId().equals(teaser.wantsCategoryId());
            if (fits && (wanted == null || promisedBefore(item, wanted))) {
                wanted = item;
            }
        }
        if (wanted != null) {
            state.day().takeNextToCome();
            state.day().queue(Regulars.recognise(state, pack, buyerFor(state, pack, type, wanted)));
        }
    }

    /** Whether a teased buyer asks for this one rather than that: not a known fake first, then one on display. */
    private static boolean promisedBefore(OwnedItem item, OwnedItem other) {
        if (item.knownFake() != other.knownFake()) {
            return !item.knownFake();
        }
        return item.displaySlot() != null && other.displaySlot() == null;
    }

    /** The categories the player could sell from tomorrow: what a teaser may say someone wants (DR27). */
    static Set<String> sellableCategories(GameState state, ContentPack pack) {
        Set<String> categories = new HashSet<>();
        for (OwnedItem item : state.godown().items()) {
            if (sellable(item)) {
                categories.add(pack.item(item.itemDefId()).categoryId());
            }
        }
        return categories;
    }

    /** Free to sell, and not a fake the player has found out: a promise never tempts them into bad faith (DR22). */
    private static boolean sellable(OwnedItem item) {
        return !item.reserved() && !item.knownFake();
    }

    /**
     * This seller, with an item drawn from the game's own randomness: by rarity, then evenly (PRD F4). When the player
     * needs a seller they can pay and can't pay this one, they bring something else ({@link AffordableSeller}).
     */
    static Visit sellerFor(GameState state, ContentPack pack, CustomerTypeDef type) {
        ItemDef item = ItemFactory.draw(pack.items(), pack.tuning(), state.rng());
        Visit usual = VisitFactory.walkInSeller(state.takeId(), type, pack.personality(type.personalityId()), item,
                pack.tuning(), pack.steps(), state.rng(), state.player().reputation());
        long cash = state.player().cash();
        if (usual.openingPrice() <= cash || cash < AffordableSeller.leastPrice(pack) || !needsAffordable(state)) {
            return usual;
        }
        return AffordableSeller.make(usual.id(), type, pack, state.rng(), state.player().reputation(), cash);
    }

    /**
     * Whether the next seller must ask what the player can pay: every one on a cheap-seller day (F11 AC3); on any
     * other, one a day does (DR4), so the next, unless one who came today already has.
     */
    private static boolean needsAffordable(GameState state) {
        if (state.day().cheapSellersToday()) {
            return true;
        }
        for (Visit visit : state.day().visits()) {
            if (visit.direction() == Direction.SELLS && (visit.status() == VisitStatus.DONE
                    || visit.openingPrice() <= state.player().cash())) {
                return false;
            }
        }
        return true;
    }

    /**
     * A new game's first seller, the pack's first seller (PRD F1), who brings the pack's first item, genuine, so
     * every game opens the same way: his price fits the starting cash, and the first haggle teaches haggling, not
     * fakes (Phase 15).
     */
    static Visit firstSeller(GameState state, ContentPack pack) {
        return openingSeller(state, pack, pack.items().get(0));
    }

    /**
     * The first seller left without a deal: a second, as patient, is next in the line with the pack's second item,
     * genuine and within the cash too, and Continue serves them at once ({@link #serveTheSecondSeller}; EF-1;
     * Phase 22). They take a spare customer's place in the day's plan, so the day still has 5–8 and every type
     * (DR40). When they leave without a deal too, the stall opens all the same.
     */
    static void secondSellerArrives(GameState state, ContentPack pack) {
        if (state.stats().firstHaggleLost()) {
            Visit second = openingSeller(state, pack, pack.items().get(1));
            state.day().dropASpareToCome(second.customerTypeId());
            state.day().queue(second);
        }
    }

    /**
     * Continue on the first seller's Lesson: the second one's haggle opens without a stop at the stall, which the
     * first deal, or a second Lesson, opens (F1 AC2; EF-1).
     *
     * @return whether they were: false at any other result
     */
    static boolean serveTheSecondSeller(GameState state, ContentPack pack) {
        Visit next = state.day().firstWaiting();
        return state.stats().firstHaggleLost() && next != null && next.direction() == Direction.SELLS
                && serve(state, pack, next);
    }

    private static Visit openingSeller(GameState state, ContentPack pack, ItemDef item) {
        CustomerTypeDef type = pack.sellers().get(0);
        OfferedItem brings = ItemFactory.genuine(item, state.rng());
        return VisitFactory.walkInSeller(state.takeId(), type, pack.personality(type.personalityId()), item, brings,
                pack.tuning(), pack.steps(), state.rng(), state.player().reputation());
    }

    /** The visit to serve for this buyer: their own, a fresh one for another item (HE-7), or null: they go. */
    private static Visit stillWanted(GameState state, ContentPack pack, Visit buyer) {
        OwnedItem wanted = state.godown().find(buyer.wantsItemId());
        if (wanted != null && wanted.reservedByVisit() != null && wanted.reservedByVisit() == buyer.id()) {
            return buyer;
        }
        if (wanted != null && !wanted.reserved()) {
            state.godown().reserve(wanted.id(), buyer.id());
            return buyer;
        }
        if (wanted == null) {
            return null;
        }
        String category = pack.item(wanted.itemDefId()).categoryId();
        for (OwnedItem other : new Display(state.godown(), state.displaySlots(pack)).forBuyers()) {
            if (pack.item(other.itemDefId()).categoryId().equals(category)) {
                Visit afresh = buyerFor(state, pack, pack.customerType(buyer.customerTypeId()), other, buyer.id());
                return buyer.regularId() == null ? afresh : afresh.asRegular(buyer.regularId());
            }
        }
        return null;
    }

    private static Visit buyerFor(GameState state, ContentPack pack, CustomerTypeDef type, OwnedItem item) {
        return buyerFor(state, pack, type, item, state.takeId());
    }

    /**
     * This buyer, for this item, which is theirs to haggle for from now. Before the day's first sale, they take
     * bohni off their walk-away price; nothing can make that sale before they're served.
     */
    private static Visit buyerFor(GameState state, ContentPack pack, CustomerTypeDef type, OwnedItem item, long id) {
        boolean bohni = !state.day().bohniDone();
        Visit visit = VisitFactory.buyer(id, type, pack.personality(type.personalityId()), pack.item(item.itemDefId()),
                item.condition(), item.id(), pack.tuning(), pack.steps(), state.rng(), state.player().reputation(),
                bohni);
        state.godown().reserve(item.id(), visit.id());
        return visit;
    }
}
