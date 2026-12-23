package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.auction.Reveal;
import io.github.rameshkumark24.bazaarboss.logic.auction.RivalState;
import io.github.rameshkumark24.bazaarboss.logic.content.StallTuning;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.player.Tier;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.HashSet;
import java.util.Set;

/**
 * The links a loaded save must hold before the game draws from it (TRD §4.10, step 1: "references resolve").
 * The first frame follows them (Game.step), so a save that breaks one is unreadable, never a crash on every
 * launch. What can be fixed is fixed first, by {@link Repairs} (SV-3; TD-27).
 */
final class Invariants {

    private Invariants() {
    }

    /** @param stall the stall's numbers (the tuning file's): its display slots, and how many wait at once */
    static void check(GameState state, StallTuning stall) throws SaveFormatException {
        long highest = highestId(state);
        if (state.day().auction() != null) {
            auction(state);
        }
        if (state.day().reveal() != null) {
            reveal(state);
        }
        reservations(state);
        display(state, state.player().tier().displaySlots(stall));
        if (state.nextId() <= highest) {
            throw new SaveFormatException("nextId " + state.nextId() + " isn't above the ids in use, up to " + highest);
        }
        phase(state, stall.waitingAtOnce());
        if (state.owed().size() > 1) {
            throw new SaveFormatException(state.owed().size() + " results are owed: one haggle ends at a time");
        }
        for (OwedResult owed : state.owed()) {
            owed(state, owed);
        }
    }

    /** The highest ID in use, once each is found to be its own. */
    private static long highestId(GameState state) throws SaveFormatException {
        DayState day = state.day();
        Set<Long> ids = new HashSet<>();
        long highest = 0;
        for (Visit visit : day.visits()) {
            highest = Math.max(highest, claim(ids, visit.id(), "visit"));
        }
        for (DealRecord deal : day.deals()) {
            highest = Math.max(highest, claim(ids, deal.seq(), "deal"));
        }
        if (day.kanakku() != null) {
            for (DealRecord deal : day.kanakku().deals()) {
                highest = Math.max(highest, claim(ids, deal.seq(), "deal"));
            }
        }
        for (OwnedItem item : state.godown().items()) {
            highest = Math.max(highest, claim(ids, item.id(), "godown item"));
        }
        if (day.auction() != null) {
            highest = Math.max(highest, claim(ids, day.auction().lotSeq(), "lot"));
        }
        return highest;
    }

    /** What an owed result is about is still there to show (LC-3). */
    private static void owed(GameState state, OwedResult owed) throws SaveFormatException {
        DayState day = state.day();
        if (day.haggle() != null) {
            throw new SaveFormatException("a result is owed beside an open haggle: it's shown first (LC-3)");
        }
        if (owed.kind() == OwedResult.Kind.AUCTION) {
            Auction auction = day.auction();
            if (auction == null || auction.lotSeq() != owed.lotSeq() || auction.status() != AuctionStatus.SOLD) {
                throw new SaveFormatException("an owed auction result, lot " + owed.lotSeq() + ", isn't this"
                        + " morning's after its hammer");
            }
        } else if (owed.kind() == OwedResult.Kind.DEAL) {
            DealRecord deal = deal(day, owed.dealSeq());
            if (deal == null || visit(day, deal.visitId()) == null) {
                throw new SaveFormatException("an owed deal, " + owed.dealSeq() + ", isn't one of today's with its visit");
            }
        } else if (owed.kind() == OwedResult.Kind.TIER_UP) {
            if (state.player().tier() != Tier.SHOP || !day.kanakku().isOpen()) {
                throw new SaveFormatException("a tier-up is owed, but the player isn't at the kanakku with the shop"
                        + " just reached");
            }
        } else {
            Visit ended = visit(day, owed.visitId());
            if (ended == null || ended.status() != VisitStatus.LEFT) {
                throw new SaveFormatException("an owed Lesson's visit, " + owed.visitId() + ", isn't one of today's"
                        + " that left");
            }
        }
    }

    /**
     * The buyer haggling holds the item they want, and every item held is held by a buyer haggling or waiting for
     * it (TRD §4.5; PRD §7.10): a reservation left behind would hide the item from every buyer to come. A waiting
     * buyer whose item has gone is allowed: serving them settles it (HE-7).
     */
    private static void reservations(GameState state) throws SaveFormatException {
        Set<Long> holders = new HashSet<>();
        Haggle open = state.day().haggle();
        // DayState already holds the haggle to one of today's visits.
        Visit haggling = open == null ? null : visit(state.day(), open.visitId());
        if (haggling != null && haggling.direction() == Direction.BUYS) {
            OwnedItem wanted = state.godown().find(haggling.wantsItemId());
            if (wanted == null || wanted.reservedByVisit() == null || wanted.reservedByVisit() != haggling.id()) {
                throw new SaveFormatException("the buyer haggling, visit " + haggling.id()
                        + ", doesn't hold the item they want, " + haggling.wantsItemId());
            }
            holders.add(haggling.id());
        }
        for (Visit buyer : state.day().waiting()) {
            if (buyer.direction() == Direction.BUYS) {
                holders.add(buyer.id());
            }
        }
        for (OwnedItem item : state.godown().items()) {
            if (item.reserved() && !holders.contains(item.reservedByVisit())) {
                throw new SaveFormatException("item " + item.id() + " is reserved by visit " + item.reservedByVisit()
                        + ", who isn't haggling or waiting for it");
            }
        }
    }

    /**
     * What the day's phase allows (PRD F6, DR40): customers wait only while trading, and no more than the stall's line
     * holds; the evening has no visits, no deals and nobody to come (TRD §4.8). The morning has nobody waiting or to
     * come either, but may have met Today's special visitor: their haggle, its result and its deal (DR26), never
     * beside an auction or a lot unsorted. A customer is haggling exactly when their haggle is the one open.
     */
    private static void phase(GameState state, int waitingAtOnce) throws SaveFormatException {
        DayState day = state.day();
        int waiting = day.waiting().size();
        if (waiting > waitingAtOnce) {
            throw new SaveFormatException(waiting + " customers wait at once: the stall's line holds " + waitingAtOnce);
        }
        if (day.phase() != DayPhase.TRADING && (waiting > 0 || !day.toCome().isEmpty())) {
            throw new SaveFormatException("the " + day.phase().id() + " has customers waiting: only trading does");
        }
        if (day.phase() == DayPhase.EVENING && (!day.visits().isEmpty() || !day.deals().isEmpty()
                || day.haggle() != null)) {
            throw new SaveFormatException("the evening has customers or deals: the day is over");
        }
        if (day.haggle() != null && (day.reveal() != null
                || (day.auction() != null && day.auction().status().running()))) {
            throw new SaveFormatException("a haggle is open beside an auction: one at a time");
        }
        for (OwedResult owed : state.owed()) {
            // The morning owes its auction's result or its visitor's haggle's; trading, a haggle's; and the evening the
            // tier-up (Phase 19).
            if ((owed.kind() == OwedResult.Kind.AUCTION && day.phase() != DayPhase.MORNING)
                    || (owed.kind() == OwedResult.Kind.TIER_UP) != (day.phase() == DayPhase.EVENING)) {
                throw new SaveFormatException("the " + day.phase().id() + " owes a " + owed.kind().id() + " result");
            }
        }
        Haggle open = day.haggle();
        for (Visit visit : day.visits()) {
            if ((visit.status() == VisitStatus.HAGGLING) != (open != null && open.visitId() == visit.id())) {
                throw new SaveFormatException("visit " + visit.id() + " is " + visit.status().id() + ", but the haggle"
                        + " open is " + (open == null ? "none" : "visit " + open.visitId() + "'s"));
            }
        }
        if (day.phase() == DayPhase.TRADING && open == null && state.owed().isEmpty() && waiting == 0) {
            throw new SaveFormatException("the stall is trading with nobody waiting and nothing to show: the day would"
                    + " never end (DR40)");
        }
    }

    /**
     * The morning's auction (PRD F5; Phase 17): its rivals are each named once, and its leader is nobody, the
     * player or one of them. While it runs, the player's bid is within their cash (DR2) and a rival's within their
     * budget (DR16), and nothing is owed yet.
     */
    private static void auction(GameState state) throws SaveFormatException {
        Auction auction = state.day().auction();
        Set<String> rivals = new HashSet<>();
        for (RivalState rival : auction.rivals()) {
            if (!rivals.add(rival.rivalDefId())) {
                throw new SaveFormatException("the auction names the rival " + rival.rivalDefId() + " twice");
            }
        }
        String leader = auction.leader();
        if (!Auction.NOBODY.equals(leader) && !Auction.PLAYER.equals(leader) && !rivals.contains(leader)) {
            throw new SaveFormatException("the auction's leader, " + leader + ", is nobody it knows");
        }
        if (!auction.status().running()) {
            return;
        }
        if (!state.owed().isEmpty()) {
            throw new SaveFormatException("a result is owed while the auction still runs");
        }
        if (auction.playerLeads() && auction.currentBid() > state.player().cash()) {
            throw new SaveFormatException("the player leads with ₹" + auction.currentBid() + ", more than their cash");
        }
        RivalState leading = auction.rival(leader);
        if (leading != null && auction.currentBid() > leading.budget()) {
            throw new SaveFormatException(leader + " leads past their budget");
        }
    }

    /**
     * A won lot coming out of its bag (PRD F5; Phase 18): the hammer fell to the player, and each item out is in the
     * godown, once, as the lot's next in order. Nothing takes an item away before the lot is sorted.
     */
    private static void reveal(GameState state) throws SaveFormatException {
        Auction auction = state.day().auction();
        Reveal reveal = state.day().reveal();
        if (auction.status() != AuctionStatus.SOLD || !auction.playerLeads()) {
            throw new SaveFormatException("lot " + reveal.lotSeq() + " is being revealed, but the player didn't win it");
        }
        if (reveal.outCount() > auction.lot().size()) {
            throw new SaveFormatException(reveal.outCount() + " items are out of a lot of " + auction.lot().size());
        }
        Set<Long> out = new HashSet<>();
        for (int i = 0; i < reveal.outCount(); i++) {
            long id = reveal.itemIds().get(i);
            OwnedItem item = state.godown().find(id);
            OfferedItem inLot = auction.lot().items().get(i);
            if (!out.add(id) || item == null || !item.itemDefId().equals(inLot.itemDefId())
                    || item.condition() != inLot.condition()) {
                throw new SaveFormatException("item " + id + ", out of the bag, isn't the lot's item " + (i + 1)
                        + " in the godown");
            }
        }
    }

    /** Each item on display sits in one of the stall's slots, and no slot holds two (F6; repaired first, SV-3). */
    private static void display(GameState state, int displaySlots) throws SaveFormatException {
        Set<Integer> taken = new HashSet<>();
        for (OwnedItem item : state.godown().items()) {
            Integer slot = item.displaySlot();
            if (slot != null && (slot < 0 || slot >= displaySlots || !taken.add(slot))) {
                throw new SaveFormatException("item " + item.id() + " is in display slot " + slot
                        + ", which the stall's " + displaySlots + " slots don't have free");
            }
        }
    }

    /** Marks an id as used, and returns it; an id used twice fails. */
    private static long claim(Set<Long> ids, long id, String what) throws SaveFormatException {
        if (!ids.add(id)) {
            throw new SaveFormatException("the " + what + " id " + id + " is used twice");
        }
        return id;
    }

    private static Visit visit(DayState day, long id) {
        for (Visit visit : day.visits()) {
            if (visit.id() == id) {
                return visit;
            }
        }
        return null;
    }

    private static DealRecord deal(DayState day, long seq) {
        for (DealRecord deal : day.deals()) {
            if (deal.seq() == seq) {
                return deal;
            }
        }
        return null;
    }
}
