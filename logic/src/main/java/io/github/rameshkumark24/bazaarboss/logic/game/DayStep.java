package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.day.KanakkuView;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import io.github.rameshkumark24.bazaarboss.logic.player.TierUpView;

/**
 * What the day's end shows now (PRD F10; TRD §5.2's KanakkuView): the finished day's kanakku, the goal bar, whether
 * the upgrade is there (F7 AC3), and the tier-up card while it's owed. It carries the turn it answers (IN-1).
 */
public final class DayStep {

    private final TurnRef turn;
    private final long cash;
    private final int reputation;
    private final int dayNumber;
    private final GoalView goal;
    private final KanakkuView kanakku;
    private final boolean canUpgrade;
    private final TierUpView tierUp;

    DayStep(TurnRef turn, long cash, int reputation, int dayNumber, GoalView goal, KanakkuView kanakku,
            boolean canUpgrade, TierUpView tierUp) {
        this.turn = turn;
        this.cash = cash;
        this.reputation = reputation;
        this.dayNumber = dayNumber;
        this.goal = goal;
        this.kanakku = kanakku;
        this.canUpgrade = canUpgrade;
        this.tierUp = tierUp;
    }

    public TurnRef turn() {
        return turn;
    }

    public long cash() {
        return cash;
    }

    /** The reputation now, once the day's fakes are found out. */
    public int reputation() {
        return reputation;
    }

    /** The day that's done. */
    public int dayNumber() {
        return dayNumber;
    }

    public GoalView goal() {
        return goal;
    }

    public KanakkuView kanakku() {
        return kanakku;
    }

    /** The goal is reached: Upgrade is here (F10 AC4). */
    public boolean canUpgrade() {
        return canUpgrade;
    }

    /** The tier-up card to show, or null: once, and again after a restart until it's dismissed (LC-3). */
    public TierUpView tierUp() {
        return tierUp;
    }
}
