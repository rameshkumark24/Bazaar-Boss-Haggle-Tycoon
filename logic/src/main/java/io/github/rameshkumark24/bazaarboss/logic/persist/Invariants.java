package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.HashSet;
import java.util.Set;

/**
 * The links a loaded save must hold before the game draws from it (TRD §4.10, step 1: "references resolve").
 * The first frame follows them (Game.step), so a save that breaks one is unreadable, never a crash on every
 * launch. Phase 13 adds the repairs, for what can be fixed rather than refused (TD-27).
 */
final class Invariants {

    private Invariants() {
    }

    static void check(GameState state) throws SaveFormatException {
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
        if (state.nextId() <= highest) {
            throw new SaveFormatException("nextId " + state.nextId() + " isn't above the ids in use, up to " + highest);
        }
        if (state.owed().isEmpty()) {
            Haggle open = day.haggle();
            if (open == null) {
                throw new SaveFormatException("nothing is owed, and no haggle is open");
            }
        }
        for (OwedResult owed : state.owed()) {
            if (owed.kind() == OwedResult.Kind.DEAL) {
                DealRecord deal = deal(day, owed.dealSeq());
                if (deal == null || visit(day, deal.visitId()) == null) {
                    throw new SaveFormatException("an owed deal, " + owed.dealSeq() + ", isn't one of today's with its visit");
                }
            } else if (day.visits().isEmpty()) {
                throw new SaveFormatException("an owed Lesson, with no visit to have taught it");
            }
        }
    }

    /**
     * Only the buyer haggling now holds an item, and they hold the one they want (TRD §4.5; PRD §7.10): a
     * reservation left behind would hide the item from every buyer to come.
     */
    private static void reservations(GameState state) throws SaveFormatException {
        Haggle open = state.day().haggle();
        // DayState already holds the haggle to one of today's visits.
        Visit buyer = open == null ? null : visit(state.day(), open.visitId());
        if (buyer != null && buyer.direction() == Direction.BUYS) {
            OwnedItem wanted = state.godown().find(buyer.wantsItemId());
            if (wanted == null || wanted.reservedByVisit() == null || wanted.reservedByVisit() != buyer.id()) {
                throw new SaveFormatException("the buyer haggling, visit " + buyer.id() + ", doesn't hold the item"
                        + " they want, " + buyer.wantsItemId());
            }
        } else {
            buyer = null;
        }
        for (OwnedItem item : state.godown().items()) {
            if (item.reserved() && (buyer == null || item.reservedByVisit() != buyer.id())) {
                throw new SaveFormatException("item " + item.id() + " is reserved by visit " + item.reservedByVisit()
                        + ", who isn't haggling for it");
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
