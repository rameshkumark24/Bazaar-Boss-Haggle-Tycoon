package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.content.ReputationTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;

/**
 * The reputation meter, 0–100 (PRD F8). Bad faith lowers it and fair dealing raises it, when a haggle ends.
 * Customers read it only when they arrive, so a change touches future customers, never the haggle in progress
 * (DR23): how patient they start, and how far past their walk-away price they open. Every number is tuning.
 */
public final class Reputation {

    public static final int LOWEST = 0;
    public static final int HIGHEST = 100;

    private Reputation() {
    }

    /**
     * Changes the meter, within 0–100, and returns the change that applied: at the top, a fair deal adds
     * nothing. At its lowest, customers still come (F8 AC4), and fair deals raise it again.
     */
    public static int change(PlayerState player, int delta) {
        int before = player.reputation;
        player.reputation = Math.max(LOWEST, Math.min(HIGHEST, before + delta));
        return player.reputation - before;
    }

    /**
     * How many more rounds of patience a customer starts with: one for each {@code patienceStep} above the
     * middle, one fewer for each below, rounded toward the middle. Their patience never starts below 1.
     */
    public static int patienceStart(int personalityStart, int reputation, ReputationTuning numbers) {
        int bonus = (reputation - Tuning.REPUTATION_MIDDLE) / numbers.patienceStep();
        return Math.max(1, personalityStart + bonus);
    }

    /**
     * How far past their walk-away price a customer opens, as a share of it: the personality's own gap,
     * narrowed by up to {@code markupSwingBp} at the top of the meter and widened as much at the bottom. A good
     * name gets a fairer first price.
     */
    public static int openingGapBp(int personalityGapBp, int reputation, ReputationTuning numbers) {
        long scale = Bp.WHOLE - (long) numbers.markupSwingBp() * (reputation - Tuning.REPUTATION_MIDDLE)
                / Tuning.REPUTATION_MIDDLE;
        return (int) (personalityGapBp * scale / Bp.WHOLE);
    }
}
