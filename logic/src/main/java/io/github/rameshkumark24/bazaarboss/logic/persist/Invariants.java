package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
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
        if (state.nextId() <= highest) {
            throw new SaveFormatException("nextId " + state.nextId() + " isn't above the ids in use, up to " + highest);
        }
        if (state.owed().isEmpty()) {
            Haggle open = day.haggle();
            if (open == null) {
                throw new SaveFormatException("nothing is owed, and no haggle is open");
            }
            // DayState already holds the haggle to one of today's visits.
            if (visit(day, open.visitId()).direction() != Direction.SELLS) {
                throw new SaveFormatException("the open haggle is with a buyer, and buyers arrive in Phase 9");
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
