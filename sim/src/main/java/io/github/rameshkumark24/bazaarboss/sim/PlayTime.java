package io.github.rameshkumark24.bazaarboss.sim;

/**
 * How long a person takes over each thing in a market day (Phase 20's pace fix, K31), so the simulator answers PRD F7 in
 * minutes, not days. The auction's own time is its real clock. Every number here is a judgement [A]: nobody's play has
 * been timed yet, and Check 3 (PRD §12.2) compares the answer with the testers' own play time.
 */
final class PlayTime {

    /** The stall: whom to serve, what to put out, starting a day. */
    static final int STALL_TAP_MS = 2_000;
    /** A haggle opens: who it is, what they have or want, its worth and their price. */
    static final int HAGGLE_OPENS_MS = 5_000;
    /** One move: thinking, setting the slider, the tap, and reading the answer. */
    static final int MOVE_MS = 4_000;
    /** A result card: a deal, a Lesson, or how the auction ended. */
    static final int RESULT_MS = 4_000;
    /** An item coming out of the sack. */
    static final int REVEAL_ITEM_MS = 1_000;
    static final int SORT_MS = 6_000;
    static final int KANAKKU_MS = 8_000;

    private PlayTime() {
    }

    /** To the nearest minute. */
    static long minutes(long ms) {
        return (ms + 30_000) / 60_000;
    }
}
