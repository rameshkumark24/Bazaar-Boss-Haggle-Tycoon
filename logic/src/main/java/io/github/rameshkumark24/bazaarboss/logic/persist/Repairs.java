package io.github.rameshkumark24.bazaarboss.logic.persist;

import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.player.Floor;
import io.github.rameshkumark24.bazaarboss.logic.stock.Godown;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Repair before reject (SV-3; TRD §4.10 step 1): a player's game is thrown away only for what can't be fixed.
 * It runs after the decode and before {@link Invariants#check}, which then holds the repaired state to every
 * rule. Each repair is noted, for the "lost progress" report (LLD §4.1).
 *
 * <p>The repairs so far: a reservation held by anyone but a buyer haggling or waiting for that item is released;
 * a buyer haggling or waiting is given the item they want when it's free; an id counter behind the ids in use is
 * raised past them; an item in a display slot the stall doesn't have, or in a slot another item already holds,
 * goes back to the godown (Phase 14); a loan that's all paid back is dropped (Phase 20).
 */
final class Repairs {

    private final GameState state;
    private final List<String> notes;

    private Repairs(GameState state, List<String> notes) {
        this.state = state;
        this.notes = Collections.unmodifiableList(notes);
    }

    /** @param displaySlots how many display slots the player's tier has (the tuning file's) */
    static Repairs of(GameState loaded, int displaySlots) {
        List<String> notes = new ArrayList<>();
        List<Visit> buyers = activeBuyers(loaded.day());
        releaseStale(loaded.godown(), buyers, notes);
        reserveForBuyers(loaded.godown(), buyers, notes);
        fixDisplay(loaded.godown(), displaySlots, notes);
        if (Floor.dropRepaidLoan(loaded.player())) {
            notes.add("dropped a loan that's all paid back");
        }
        return new Repairs(raiseNextId(loaded, notes), notes);
    }

    /** The state to load: the one decoded, or a copy with its id counter raised. */
    GameState state() {
        return state;
    }

    boolean any() {
        return !notes.isEmpty();
    }

    /** What was repaired, one note each, for the report. */
    String notes() {
        StringBuilder all = new StringBuilder();
        for (String note : notes) {
            if (all.length() > 0) {
                all.append("; ");
            }
            all.append(note);
        }
        return all.toString();
    }

    /** The buyers who may hold an item: the one haggling now, then those waiting to be served, in order. */
    private static List<Visit> activeBuyers(DayState day) {
        List<Visit> buyers = new ArrayList<>();
        Haggle open = day.haggle();
        Visit haggling = open == null ? null : visit(day, open.visitId());
        List<Visit> candidates = new ArrayList<>();
        candidates.add(haggling);
        candidates.addAll(day.waiting());
        for (Visit visit : candidates) {
            if (visit != null && visit.direction() == Direction.BUYS && visit.wantsItemId() != null) {
                buyers.add(visit);
            }
        }
        return buyers;
    }

    /** A reservation left behind would hide the item from every buyer to come (PRD §7.10). */
    private static void releaseStale(Godown godown, List<Visit> buyers, List<String> notes) {
        for (OwnedItem item : godown.items()) {
            if (item.reserved() && !heldRightly(item, buyers)) {
                notes.add("released item " + item.id() + ", held by visit " + item.reservedByVisit()
                        + ", who isn't haggling or waiting for it");
                godown.release(item.id());
            }
        }
    }

    private static boolean heldRightly(OwnedItem item, List<Visit> buyers) {
        for (Visit buyer : buyers) {
            if (buyer.id() == item.reservedByVisit() && buyer.wantsItemId() == item.id()) {
                return true;
            }
        }
        return false;
    }

    /**
     * A buyer whose item is free holds it again, the first in line first; a waiting one whose item is gone or taken
     * is settled as they're served (HE-7), and a haggling one is left for the invariants.
     */
    private static void reserveForBuyers(Godown godown, List<Visit> buyers, List<String> notes) {
        for (Visit buyer : buyers) {
            OwnedItem wanted = godown.find(buyer.wantsItemId());
            if (wanted != null && !wanted.reserved()) {
                godown.reserve(wanted.id(), buyer.id());
                notes.add("reserved item " + wanted.id() + " for visit " + buyer.id() + ", who wants it");
            }
        }
    }

    /**
     * A slot the stall doesn't have (fewer slots after a content update), or one two items claim, would draw an item
     * nowhere or on top of another: the item goes back to the godown, where it's safe (SV-3). The first in arrival
     * order keeps a contested slot.
     */
    private static void fixDisplay(Godown godown, int displaySlots, List<String> notes) {
        Set<Integer> taken = new HashSet<>();
        for (OwnedItem item : godown.items()) {
            Integer slot = item.displaySlot();
            if (slot == null) {
                continue;
            }
            if (slot >= displaySlots) {
                godown.takeOffDisplay(item.id());
                notes.add("took item " + item.id() + " off display slot " + slot + ": the stall has " + displaySlots);
            } else if (!taken.add(slot)) {
                godown.takeOffDisplay(item.id());
                notes.add("took item " + item.id() + " off display slot " + slot + ", which another item holds");
            }
        }
    }

    /** The next id must be above every id in use, or a new visit or item would take one twice. */
    private static GameState raiseNextId(GameState state, List<String> notes) {
        long highest = 0;
        for (Visit visit : state.day().visits()) {
            highest = Math.max(highest, visit.id());
        }
        for (DealRecord deal : state.day().deals()) {
            highest = Math.max(highest, deal.seq());
        }
        if (state.day().kanakku() != null) {
            for (DealRecord deal : state.day().kanakku().deals()) {
                highest = Math.max(highest, deal.seq());
            }
        }
        for (OwnedItem item : state.godown().items()) {
            highest = Math.max(highest, item.id());
        }
        if (state.nextId() > highest) {
            return state;
        }
        long next = Math.addExact(highest, 1);
        notes.add("raised nextId from " + state.nextId() + " to " + next + ", past the ids in use");
        return new GameState(state.writtenBy(), state.contentVersion(), state.createdAtUtcMs(), next, state.rng(),
                state.player(), state.godown(), state.day(), state.records(), state.stats(), state.hintsSeen(),
                state.owed());
    }

    private static Visit visit(DayState day, long id) {
        for (Visit visit : day.visits()) {
            if (visit.id() == id) {
                return visit;
            }
        }
        return null;
    }
}
