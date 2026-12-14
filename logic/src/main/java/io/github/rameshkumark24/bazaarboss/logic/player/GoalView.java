package io.github.rameshkumark24.bazaarboss.logic.player;

/**
 * The next-goal bar, as a screen shows it (PRD F7): "Shop: ₹5,000 of ₹25,000". Until the first profit, the bar
 * holds only Periyappa's gift, and says so (F7 AC1). Once full, it stays full: the upgrade comes at day end.
 */
public final class GoalView {

    private final long progress;
    private final long target;
    private final boolean giftOnly;

    GoalView(long progress, long target, boolean giftOnly) {
        this.progress = progress;
        this.target = target;
        this.giftOnly = giftOnly;
    }

    /** How far the bar is filled, ₹: never past its target. */
    public long progress() {
        return Math.min(progress, target);
    }

    /** What fills it, ₹: the shop's target. */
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
