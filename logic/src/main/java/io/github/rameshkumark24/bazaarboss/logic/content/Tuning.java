package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.Arrays;

/**
 * The economy's shared numbers (PRD Q9; TRD's tuning table). Every one is a placeholder until the simulator
 * and the haggle lab set it; content/tuning.json holds them from Phase 8.
 */
public final class Tuning {

    private final long startingCash;
    private final int[] conditionBp;
    private final int scrapMarginBp;

    /**
     * @param conditionBp what condition 1 to 5 leaves of an item's value, in basis points
     * @param scrapMarginBp how far above scrap a seller's walk-away price stays, at least ₹1 (DR9, HE-2)
     */
    public Tuning(long startingCash, int[] conditionBp, int scrapMarginBp) {
        Check.arg(startingCash >= 1, "the starting cash is at least ₹1");
        Check.arg(conditionBp.length == 5, "one value for each condition, 1 to 5");
        for (int bp : conditionBp) {
            Check.arg(bp >= 1 && bp <= 10_000, "a condition leaves 1–10,000 bp of the value");
        }
        Check.arg(scrapMarginBp >= 0, "the scrap margin is never negative");
        this.startingCash = startingCash;
        this.conditionBp = conditionBp.clone();
        this.scrapMarginBp = scrapMarginBp;
    }

    public long startingCash() {
        return startingCash;
    }

    public int conditionBp(int condition) {
        Check.arg(condition >= 1 && condition <= 5, "condition runs 1–5, not " + condition);
        return conditionBp[condition - 1];
    }

    public int scrapMarginBp() {
        return scrapMarginBp;
    }

    @Override
    public String toString() {
        return "Tuning{cash " + startingCash + ", condition " + Arrays.toString(conditionBp) + ", scrap margin "
                + scrapMarginBp + "}";
    }
}
