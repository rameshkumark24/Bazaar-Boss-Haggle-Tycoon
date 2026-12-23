package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Meeting;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.records.RegularMemory;
import java.util.List;

/**
 * The regulars (PRD F3; Phase 20a): who comes back, and when; what they remember; and every customer's face. A regular
 * is one of the day's planned customers, not one more: the first of their type to arrive on one of their days.
 */
final class Regulars {

    /** Spreads the game's own number over the face seed, so two games never deal the same faces in order (K20). */
    private static final long SPREAD = 0x9E3779B97F4A7C15L;

    private Regulars() {
    }

    /**
     * This arriving customer, as their type's regular when it's one of that regular's days and they haven't come yet
     * today. No draw: it never shifts the game's randomness.
     */
    static Visit recognise(GameState state, ContentPack pack, Visit visit) {
        List<RegularDef> regulars = pack.regulars();
        for (int i = 0; i < regulars.size(); i++) {
            RegularDef regular = regulars.get(i);
            if (regular.customerTypeId().equals(visit.customerTypeId())) {
                boolean theirDay = (state.player().dayNumber() + i) % pack.tuning().comeBack().regularEveryDays() == 0;
                return theirDay && !cameToday(state, regular.id()) ? visit.asRegular(regular.id()) : visit;
            }
        }
        return visit;
    }

    private static boolean cameToday(GameState state, String regularId) {
        for (Visit visit : state.day().visits()) {
            if (regularId.equals(visit.regularId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * A regular's first line, about the last deal with them (F3 AC2), or null: they aren't one, or it's their first
     * time. It says what they got or gave, never what the player paid (PRD §7.2).
     */
    static String openingLine(GameState state, Visit visit) {
        RegularMemory last = state.records().regular(visit.regularId());
        if (last == null) {
            return null;
        }
        return !last.theyBought() ? LineId.REASON_REGULAR_SOLD
                : last.soldFake() ? LineId.REASON_REGULAR_FOUND_OUT : LineId.REASON_REGULAR_BOUGHT;
    }

    /** What the screen calls them: a regular by their own name once the player has dealt with them, or their type's. */
    static String nameLineId(GameState state, ContentPack pack, Visit visit) {
        return state.records().regular(visit.regularId()) == null
                ? pack.customerType(visit.customerTypeId()).nameLineId() : pack.regular(visit.regularId()).nameLineId();
    }

    /** Who this haggle is with: their name, their face and the item they bring up. */
    static Meeting meeting(GameState state, ContentPack pack, Visit visit) {
        CustomerTypeDef type = pack.customerType(visit.customerTypeId());
        RegularMemory last = state.records().regular(visit.regularId());
        return new Meeting(nameLineId(state, pack, visit), type.gender(), lookSeed(state, visit),
                last == null ? null : pack.item(last.itemDefId()).nameLineId());
    }

    /** A visit's own face, or a regular's own, the same every time they come; both are this game's (K20). */
    private static long lookSeed(GameState state, Visit visit) {
        long who = visit.regularId() == null ? visit.id() : ~(visit.regularId().hashCode() & 0xFFFFFFFFL);
        return state.createdAtUtcMs() * SPREAD ^ who;
    }
}
