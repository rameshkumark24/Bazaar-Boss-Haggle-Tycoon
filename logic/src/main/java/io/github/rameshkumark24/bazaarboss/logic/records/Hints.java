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
    /** Buying again, once there's been a deal: what Inspect is for (F4; Phase 22). */
    public static final String INSPECT = LineId.HINT_INSPECT;
    /** The stall, once there's been a deal: whom to tap, and what the display is for (F6; Phase 22). */
    public static final String STALL = LineId.HINT_STALL;
    /** The stall that opens after two sellers left without a deal: its one hint (EF-1; Phase 22). */
    public static final String NO_DEAL = LineId.HINT_NO_DEAL;
    /** The first morning: what the kabadi auction is (F5; Phase 22). */
    public static final String AUCTION = LineId.HINT_AUCTION;
    /** The first haggle, before an offer: how to make one (F22; Phase 30d). */
    public static final String OFFER = LineId.HINT_OFFER;
    /** The first haggle, after an offer: the firm price (F22; Phase 30d). */
    public static final String LAST_PRICE = LineId.HINT_LAST_PRICE;
    /** The first evening: the tour is over, and the days go on (F22; Phase 30d). */
    public static final String DAY_DONE = LineId.HINT_DAY_DONE;

    /** Where the player is, which decides the hints that can show. */
    public enum Moment {
        /**
         * Haggling, buying from a seller, before the first deal and before an offer: the first haggle teaches haggling,
         * not fakes, and each thing as it's needed (Phase 30d).
         */
        BUYING(Hints.BUYING, OFFER),
        /** The same, once the player has made an offer: what it cost, and a way to end it. */
        BUYING_OFFERED(Hints.BUYING, PATIENCE, LAST_PRICE),
        /** Haggling, buying from a seller, once there's been a deal: a seller may bring a fake now. */
        BUYING_AGAIN(Hints.BUYING, PATIENCE, INSPECT),
        /** Haggling, selling to a buyer. */
        SELLING(Hints.SELLING, PATIENCE),
        /** A deal result. */
        DEAL(GOAL),
        /** A Lesson: it teaches on its own. */
        LESSON(),
        /** At the stall, customers waiting, once there's been a deal. */
        STALL(Hints.STALL),
        /** At the stall, customers waiting, with no deal yet. */
        STALL_WITHOUT_A_DEAL(NO_DEAL),
        /** At the stall in the morning, the auction still to come. */
        MORNING(AUCTION),
        /** At the stall in the evening, the day's accounts seen. */
        EVENING(DAY_DONE);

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
