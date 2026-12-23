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
    private final int godownLimit;
    private final ReputationTuning reputation;
    private final GoalTuning goal;
    private final StallTuning stall;
    private final AuctionTuning auction;
    private final FloorTuning floor;
    private final ComeBackTuning comeBack;

    /**
     * @param conditionBp what condition 1 to 5 leaves of an item's value, in basis points
     * @param scrapMarginBp how far above scrap a seller's walk-away price stays, at least ₹1 (DR9, HE-2)
     * @param bohniBp how much lower a buyer's walk-away price is, before the day's first sale (PRD F2)
     * @param walkAwaySpreadBp how far either side of their personality's usual share of the item's worth each
     *     customer's walk-away price is drawn, as a share of that worth (DR6; Phase 12a)
     * @param rarityWeights how often a common, an uncommon and a rare item is drawn for a seller, as weights
     *     (PRD F4; Phase 15)
     * @param godownLimit how many items the godown takes: a soft limit, for bids and buying (PRD §7.6; HE-8)
     */
    public Tuning(long startingCash, int[] conditionBp, int scrapMarginBp, int bohniBp, int walkAwaySpreadBp,
            int[] rarityWeights, int godownLimit, ReputationTuning reputation, GoalTuning goal, StallTuning stall,
            AuctionTuning auction, FloorTuning floor, ComeBackTuning comeBack) {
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
        Check.arg(auction != null, "tuning has its auction numbers");
        Check.arg(floor != null, "tuning has its floor numbers");
        Check.arg(comeBack != null, "tuning has its come-back numbers");
        Check.arg(godownLimit >= auction.lotMax(), "the godown takes at least one lot");
        this.startingCash = startingCash;
        this.conditionBp = conditionBp.clone();
        this.scrapMarginBp = scrapMarginBp;
        this.bohniBp = bohniBp;
        this.walkAwaySpreadBp = walkAwaySpreadBp;
        this.rarityWeights = rarityWeights.clone();
        this.godownLimit = godownLimit;
        this.reputation = reputation;
        this.goal = goal;
        this.stall = stall;
        this.auction = auction;
        this.floor = floor;
        this.comeBack = comeBack;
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

    /** The godown's soft limit (PRD §7.6): what its list counts against. */
    public int godownLimit() {
        return godownLimit;
    }

    /**
     * "Godown full" (HE-8): holding this many, the player can't bid at an auction or buy from a seller until they
     * sell or scrap. A won lot may push past it, since a lot is never scrapped for the player.
     */
    public boolean godownFull(int held) {
        return held >= godownLimit;
    }

    public ReputationTuning reputation() {
        return reputation;
    }

    public GoalTuning goal() {
        return goal;
    }

    public StallTuning stall() {
        return stall;
    }

    public AuctionTuning auction() {
        return auction;
    }

    public FloorTuning floor() {
        return floor;
    }

    /** Today's special, welcome back and the regulars (Phase 20a). */
    public ComeBackTuning comeBack() {
        return comeBack;
    }

    @Override
    public String toString() {
        return "Tuning{cash " + startingCash + ", condition " + Arrays.toString(conditionBp) + ", scrap margin "
                + scrapMarginBp + ", bohni " + bohniBp + ", spread " + walkAwaySpreadBp + ", godown " + godownLimit + ", " + reputation + ", "
                + goal + ", " + stall + ", " + auction + ", " + floor + ", " + comeBack + "}";
    }
}
