package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.Arrays;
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

    /** @param displaySlots how many display slots the stall has (the tuning file's) */
    static void check(GameState state, int displaySlots) throws SaveFormatException {
        DayState day = state.day();
        Set<Long> ids = new HashSet<>();
        long highest = 0;
        for (Visit visit : day.visits()) {
            highest = Math.max(highest, claim(ids, visit.id(), "visit"));
        }
        for (DealRecord deal : day.deals()) {
            highest = Math.max(highest, claim(ids, deal.seq(), "deal"));
        }
        for (OwnedItem item : state.godown().items()) {
            highest = Math.max(highest, claim(ids, item.id(), "godown item"));
        }
        reservations(state);
        display(state, displaySlots);
        if (state.nextId() <= highest) {
            throw new SaveFormatException("nextId " + state.nextId() + " isn't above the ids in use, up to " + highest);
        }
        if (state.owed().isEmpty()) {
            Haggle open = day.haggle();
            if (open == null) {
                throw new SaveFormatException("nothing is owed, and no haggle is open");
            }
        }
        waiting(state);
        for (OwedResult owed : state.owed()) {
            if (owed.kind() == OwedResult.Kind.DEAL) {
                DealRecord deal = deal(day, owed.dealSeq());
                if (deal == null || visit(day, deal.visitId()) == null) {
                    throw new SaveFormatException("an owed deal, " + owed.dealSeq() + ", isn't one of today's with its visit");
                }
            } else if (day.lastLeft() == null) {
                throw new SaveFormatException("an owed Lesson, with no visit that left to have taught it");
            }
        }
    }

    /**
     * Only a buyer haggling now, or waiting to, holds an item, and they hold the one they want (TRD §4.5; PRD
     * §7.10): a reservation left behind would hide the item from every buyer to come.
     */
    private static void reservations(GameState state) throws SaveFormatException {
        Set<Long> holders = new HashSet<>();
        Haggle open = state.day().haggle();
        // DayState already holds the haggle to one of today's visits.
        Visit haggling = open == null ? null : visit(state.day(), open.visitId());
        for (Visit buyer : Arrays.asList(haggling, state.day().waiting())) {
            if (buyer != null && buyer.direction() == Direction.BUYS) {
                OwnedItem wanted = state.godown().find(buyer.wantsItemId());
                if (wanted == null || wanted.reservedByVisit() == null || wanted.reservedByVisit() != buyer.id()) {
                    throw new SaveFormatException("the buyer " + buyer.status().id() + ", visit " + buyer.id()
                            + ", doesn't hold the item they want, " + buyer.wantsItemId());
                }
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
     * Exactly one customer waits while a result shows, and none otherwise: the slice draws the next customer as a
     * haggle ends (Phase 12a), one at a time; the stall's queue is Phase 14's. A haggle open alongside one would
     * serve two at once, and a result with nobody after it would leave Continue nobody to serve.
     */
    private static void waiting(GameState state) throws SaveFormatException {
        int count = 0;
        for (Visit visit : state.day().visits()) {
            if (visit.status() == VisitStatus.WAITING) {
                count++;
            }
        }
        if (count > 1) {
            throw new SaveFormatException(count + " customers wait at once: the slice has one");
        }
        if (count == 1 && (state.owed().isEmpty() || state.day().haggle() != null)) {
            throw new SaveFormatException("a customer waits with no result showing, or beside a haggle");
        }
        if (count == 0 && !state.owed().isEmpty()) {
            throw new SaveFormatException("a result shows with nobody waiting after it: the next customer is drawn"
                    + " as a haggle ends");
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
