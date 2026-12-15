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

    /**
     * The widest walk-away spread, either side: 30% of the item's worth. Wider, and a customer's line would say
     * nothing about their personality.
     */
    public static final int MAX_SPREAD_BP = 3_000;

    private final long startingCash;
    private final int[] conditionBp;
    private final int scrapMarginBp;
    private final int bohniBp;
    private final int walkAwaySpreadBp;
    private final int[] rarityWeights;
    private final Reputation reputation;
    private final Goal goal;
    private final Stall stall;

    /**
     * @param conditionBp what condition 1 to 5 leaves of an item's value, in basis points
     * @param scrapMarginBp how far above scrap a seller's walk-away price stays, at least ₹1 (DR9, HE-2)
     * @param bohniBp how much lower a buyer's walk-away price is, before the day's first sale (PRD F2)
     * @param walkAwaySpreadBp how far either side of their personality's usual share of the item's worth each
     *     customer's walk-away price is drawn, as a share of that worth (DR6; Phase 12a)
     * @param rarityWeights how often a common, an uncommon and a rare item is drawn for a seller, as weights
     *     (PRD F4; Phase 15)
     */
    public Tuning(long startingCash, int[] conditionBp, int scrapMarginBp, int bohniBp, int walkAwaySpreadBp,
            int[] rarityWeights, Reputation reputation, Goal goal, Stall stall) {
        Check.arg(startingCash >= 1, "the starting cash is at least ₹1");
        Check.arg(conditionBp.length == 5, "one value for each condition, 1 to 5");
        for (int bp : conditionBp) {
            Check.arg(bp >= 1 && bp <= 10_000, "a condition leaves 1–10,000 bp of the value");
        }
        Check.arg(scrapMarginBp >= 0, "the scrap margin is never negative");
        Check.arg(bohniBp >= 0 && bohniBp < 10_000, "bohni takes 0–9,999 bp off a buyer's walk-away price");
        Check.arg(walkAwaySpreadBp >= 0 && walkAwaySpreadBp <= MAX_SPREAD_BP,
                "the walk-away spread is 0–" + MAX_SPREAD_BP + " bp of the item's worth");
        Check.arg(rarityWeights.length == Rarity.values().length, "one weight for each rarity: common, uncommon, rare");
        int total = 0;
        for (int weight : rarityWeights) {
            Check.arg(weight >= 0 && weight <= 10_000, "a rarity's weight is 0–10,000");
            total += weight;
        }
        Check.arg(total >= 1, "at least one rarity can be drawn");
        Check.arg(reputation != null, "tuning has its reputation numbers");
        Check.arg(goal != null, "tuning has its goal numbers");
        Check.arg(stall != null, "tuning has its stall numbers");
        this.startingCash = startingCash;
        this.conditionBp = conditionBp.clone();
        this.scrapMarginBp = scrapMarginBp;
        this.bohniBp = bohniBp;
        this.walkAwaySpreadBp = walkAwaySpreadBp;
        this.rarityWeights = rarityWeights.clone();
        this.reputation = reputation;
        this.goal = goal;
        this.stall = stall;
    }

    public long startingCash() {
        return startingCash;
    }

    /** How often an item of this rarity is drawn for a seller: a weight, against the other rarities'. */
    public int rarityWeight(Rarity rarity) {
        return rarityWeights[rarity.ordinal()];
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

    /** How far either side of the usual share a customer's walk-away price is drawn, in bp of the worth (DR6). */
    public int walkAwaySpreadBp() {
        return walkAwaySpreadBp;
    }

    public Reputation reputation() {
        return reputation;
    }

    public Goal goal() {
        return goal;
    }

    public Stall stall() {
        return stall;
    }

    @Override
    public String toString() {
        return "Tuning{cash " + startingCash + ", condition " + Arrays.toString(conditionBp) + ", scrap margin "
                + scrapMarginBp + ", bohni " + bohniBp + ", spread " + walkAwaySpreadBp + ", " + reputation + ", "
                + goal + ", " + stall + "}";
    }

    /**
     * The next-goal bar's numbers (PRD F7). Until the tiers arrive with their own targets (Phase 19), the one
     * goal is the shop.
     */
    public static final class Goal {

        private final long shopTarget;
        private final int giftHeadStartBp;

        /**
         * @param shopTarget the profit since the last tier that fills the bar to the shop, ₹
         * @param giftHeadStartBp Periyappa's gift: how full the first bar starts (F7)
         */
        public Goal(long shopTarget, int giftHeadStartBp) {
            Check.arg(shopTarget >= 1, "the shop's target is at least ₹1");
            Check.arg(giftHeadStartBp >= 0 && giftHeadStartBp < 10_000,
                    "Periyappa's gift fills 0–9,999 bp of the first bar: never all of it");
            this.shopTarget = shopTarget;
            this.giftHeadStartBp = giftHeadStartBp;
        }

        public long shopTarget() {
            return shopTarget;
        }

        public int giftHeadStartBp() {
            return giftHeadStartBp;
        }

        @Override
        public String toString() {
            return "goal{shop " + shopTarget + ", gift " + giftHeadStartBp + "}";
        }
    }

    /**
     * The stall and its day (PRD F6, DR40), all [A]: its display slots, until the tiers bring their own (Phase 19),
     * how many customers a day plans, and how many wait at the stall at once.
     */
    public static final class Stall {

        private final int displaySlots;
        private final int customersMin;
        private final int customersMax;
        private final int waitingAtOnce;

        public Stall(int displaySlots, int customersMin, int customersMax, int waitingAtOnce) {
            Check.arg(displaySlots >= 1, "the stall has at least one display slot");
            Check.arg(customersMin >= 1 && customersMin <= customersMax,
                    "a day plans at least one customer, and its fewest is no more than its most");
            Check.arg(waitingAtOnce >= 1, "at least one customer can wait at the stall");
            this.displaySlots = displaySlots;
            this.customersMin = customersMin;
            this.customersMax = customersMax;
            this.waitingAtOnce = waitingAtOnce;
        }

        public int displaySlots() {
            return displaySlots;
        }

        /** The fewest customers a day plans (DR40). */
        public int customersMin() {
            return customersMin;
        }

        /** The most customers a day plans (DR40). */
        public int customersMax() {
            return customersMax;
        }

        /** How many customers wait at the stall at once; the next arrives as one is served (DR40). */
        public int waitingAtOnce() {
            return waitingAtOnce;
        }

        @Override
        public String toString() {
            return "stall{slots " + displaySlots + ", customers " + customersMin + "–" + customersMax + ", waiting "
                    + waitingAtOnce + "}";
        }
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
