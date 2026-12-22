package io.github.rameshkumark24.bazaarboss.logic.player;

/**
 * The player's one next goal, as a screen shows it (PRD F7). At the stall it's the shop's bar, "Shop: ₹5,000 of
 * ₹25,000": until the first profit it holds only Periyappa's gift, and says so (F7 AC1); once full, it stays full,
 * and the upgrade comes at day end. After the shop, the goal is finding every item, then beating the best deal: the
 * showroom has no bar to fill until an update brings it (Q7).
 */
public final class GoalView {

    /** What the goal counts. */
    public enum Kind {
        /** Profit, ₹, toward the shop. */
        SHOP,
        /** The kinds of item found, toward all of them. */
        FIND_ALL,
        /** Nothing to fill: every item is found, and the best deal's profit, ₹, stands to be beaten. */
        BEST_DEAL
    }

    private final Kind kind;
    private final long progress;
    private final long target;
    private final boolean giftOnly;

    private GoalView(Kind kind, long progress, long target, boolean giftOnly) {
        this.kind = kind;
        this.progress = progress;
        this.target = target;
        this.giftOnly = giftOnly;
    }

    static GoalView shop(long progress, long target, boolean giftOnly) {
        return new GoalView(Kind.SHOP, progress, target, giftOnly);
    }

    static GoalView findAll(int found, int total) {
        return new GoalView(Kind.FIND_ALL, found, total, false);
    }

    static GoalView bestDeal(long profit) {
        return new GoalView(Kind.BEST_DEAL, profit, profit, false);
    }

    public Kind kind() {
        return kind;
    }

    /** How far the bar is filled, ₹ or items: never past its target (DC-2). For the best deal, its profit, ₹. */
    public long progress() {
        return Math.min(progress, target);
    }

    /** What fills it: the shop's target, ₹, or how many kinds of item there are. */
    public long target() {
        return target;
    }

    /** Whether the bar holds only Periyappa's gift so far: no sale has made a profit yet. */
    public boolean giftOnly() {
        return giftOnly;
    }

    /** Whether the bar is full. */
    public boolean full() {
        return progress >= target;
    }
}
