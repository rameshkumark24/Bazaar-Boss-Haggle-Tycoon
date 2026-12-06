package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.Arrays;

/**
 * The economy's shared numbers (PRD Q9; TRD's tuning table). Every one is a placeholder until the simulator
 * and the haggle lab set it; content/tuning.json holds them from Phase 8.
 */
public final class Tuning {

    /** The reputation meter runs 0–100 (TRD §4.5). Its middle, 50, is where it neither helps nor hurts. */
    public static final int REPUTATION_MIDDLE = 50;

    private final long startingCash;
    private final int[] conditionBp;
    private final int scrapMarginBp;
    private final int bohniBp;
    private final Reputation reputation;

    /**
     * @param conditionBp what condition 1 to 5 leaves of an item's value, in basis points
     * @param scrapMarginBp how far above scrap a seller's walk-away price stays, at least ₹1 (DR9, HE-2)
     * @param bohniBp how much lower a buyer's walk-away price is, before the day's first sale (PRD F2)
     */
    public Tuning(long startingCash, int[] conditionBp, int scrapMarginBp, int bohniBp, Reputation reputation) {
        Check.arg(startingCash >= 1, "the starting cash is at least ₹1");
        Check.arg(conditionBp.length == 5, "one value for each condition, 1 to 5");
        for (int bp : conditionBp) {
            Check.arg(bp >= 1 && bp <= 10_000, "a condition leaves 1–10,000 bp of the value");
        }
        Check.arg(scrapMarginBp >= 0, "the scrap margin is never negative");
        Check.arg(bohniBp >= 0 && bohniBp < 10_000, "bohni takes 0–9,999 bp off a buyer's walk-away price");
        Check.arg(reputation != null, "tuning has its reputation numbers");
        this.startingCash = startingCash;
        this.conditionBp = conditionBp.clone();
        this.scrapMarginBp = scrapMarginBp;
        this.bohniBp = bohniBp;
        this.reputation = reputation;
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

    public int bohniBp() {
        return bohniBp;
    }

    public Reputation reputation() {
        return reputation;
    }

    @Override
    public String toString() {
        return "Tuning{cash " + startingCash + ", condition " + Arrays.toString(conditionBp) + ", scrap margin "
                + scrapMarginBp + ", bohni " + bohniBp + ", " + reputation + "}";
    }

    /** The reputation meter's numbers (PRD F8; DR22, DR23), all tuned in the haggle lab. */
    public static final class Reputation {

        private final int start;
        private final int fairDeal;
        private final int badFaith;
        private final int patienceStep;
        private final int markupSwingBp;

        /**
         * @param start a new game's reputation, 0–100
         * @param fairDeal what a deal without bad faith adds
         * @param badFaith what bad faith costs (DR22): below 0
         * @param patienceStep every this many points above the middle gives a customer one more round of
         *     patience, and every this many below takes one away (never below one round)
         * @param markupSwingBp at 100, a customer's opening is this much closer to their walk-away price; at 0,
         *     this much further; in between, in proportion
         */
        public Reputation(int start, int fairDeal, int badFaith, int patienceStep, int markupSwingBp) {
            Check.arg(start >= 0 && start <= 100, "reputation starts at 0–100, not " + start);
            Check.arg(fairDeal >= 0, "a fair deal never costs reputation");
            Check.arg(badFaith < 0, "bad faith costs reputation: badFaith is below 0");
            Check.arg(patienceStep >= 1 && patienceStep <= REPUTATION_MIDDLE,
                    "the reputation patience step is 1–" + REPUTATION_MIDDLE + " points");
            Check.arg(markupSwingBp >= 0 && markupSwingBp < 10_000,
                    "the reputation markup swing is 0–9,999 bp: a customer always opens past their walk-away price");
            this.start = start;
            this.fairDeal = fairDeal;
            this.badFaith = badFaith;
            this.patienceStep = patienceStep;
            this.markupSwingBp = markupSwingBp;
        }

        public int start() {
            return start;
        }

        public int fairDeal() {
            return fairDeal;
        }

        public int badFaith() {
            return badFaith;
        }

        public int patienceStep() {
            return patienceStep;
        }

        public int markupSwingBp() {
            return markupSwingBp;
        }

        @Override
        public String toString() {
            return "reputation{start " + start + ", fair " + fairDeal + ", bad faith " + badFaith + ", patience step "
                    + patienceStep + ", markup swing " + markupSwingBp + "}";
        }
    }
}
