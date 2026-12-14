package io.github.rameshkumark24.bazaarboss.logic.records;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The first-time hints (PRD F1, F2; Phase 12a, after G1): one line each, on the first customers, one at a time.
 * Each shows until the player dismisses it, and never again: the save keeps the ones dismissed (§7.10, never
 * twice). Which one shows is decided here, never by a screen; the words are content's, under {@link LineId}.
 */
public final class Hints {

    /** The first haggle, buying: what a profit is, and that the money is the game's. */
    public static final String BUYING = LineId.HINT_BUYING;
    /** How patience runs out: what ends a haggle badly. */
    public static final String PATIENCE = LineId.HINT_PATIENCE;
    /** The first haggle, selling: ask above the market price. */
    public static final String SELLING = LineId.HINT_SELLING;
    /** The first deal result: what the goal bar is for. */
    public static final String GOAL = LineId.HINT_GOAL;

    /** Where the player is, which decides the hints that can show. */
    public enum Moment {
        /** Haggling, buying from a seller. */
        BUYING(Hints.BUYING, PATIENCE),
        /** Haggling, selling to a buyer. */
        SELLING(Hints.SELLING, PATIENCE),
        /** A deal result. */
        DEAL(GOAL),
        /** A Lesson. */
        LESSON();

        private final List<String> hints;

        Moment(String... hints) {
            this.hints = Collections.unmodifiableList(Arrays.asList(hints));
        }
    }

    private Hints() {
    }

    /** The hint to show now: the first of this moment's that hasn't been dismissed, or null. */
    public static String next(List<String> dismissed, Moment moment) {
        for (String hint : moment.hints) {
            if (!dismissed.contains(hint)) {
                return hint;
            }
        }
        return null;
    }
}
