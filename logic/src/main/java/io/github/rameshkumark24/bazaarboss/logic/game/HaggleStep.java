package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.NextCustomerView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;

/**
 * What the haggle screen shows now (LLD §3.1): exactly one of a haggle in progress, a deal result, or a
 * walk-away. It carries the turn it answers, which the screen sends with its next command (IN-1), the player's
 * cash for the top bar, the next-goal bar, the first-time hint to show if any, and, on a result, who comes next
 * (Phase 12a).
 */
public final class HaggleStep {

    private final TurnRef turn;
    private final long cash;
    private final HaggleView haggle;
    private final DealResult deal;
    private final WalkedAway walkedAway;
    private final GoalView goal;
    private final String hintId;
    private final NextCustomerView next;
    private final boolean lastToday;

    private HaggleStep(Shared shared, HaggleView haggle, DealResult deal, WalkedAway walkedAway,
            NextCustomerView next, boolean lastToday) {
        Check.arg((haggle != null ? 1 : 0) + (deal != null ? 1 : 0) + (walkedAway != null ? 1 : 0) == 1,
                "a step is exactly one of a haggle, a deal result or a walk-away");
        Check.arg(haggle == null || next == null, "who comes next shows on a result, never during a haggle");
        this.turn = shared.turn;
        this.cash = shared.cash;
        this.goal = shared.goal;
        this.hintId = shared.hintId;
        this.haggle = haggle;
        this.deal = deal;
        this.walkedAway = walkedAway;
        this.next = next;
        this.lastToday = lastToday;
    }

    /** What every step carries, whatever it shows. */
    static final class Shared {
        final TurnRef turn;
        final long cash;
        final GoalView goal;
        final String hintId;

        Shared(TurnRef turn, long cash, GoalView goal, String hintId) {
            this.turn = turn;
            this.cash = cash;
            this.goal = goal;
            this.hintId = hintId;
        }
    }

    static HaggleStep ofHaggle(Shared shared, HaggleView haggle) {
        return new HaggleStep(shared, haggle, null, null, null, false);
    }

    /**
     * @param next the first customer waiting at the stall, or null: nobody waits
     * @param lastToday whether that was the day's last customer; not after a special visitor in the morning (DR26)
     */
    static HaggleStep ofDeal(Shared shared, DealResult deal, NextCustomerView next, boolean lastToday) {
        return new HaggleStep(shared, null, deal, null, next, lastToday);
    }

    /** The same for a walk-away, {@code next} and {@code lastToday} as {@link #ofDeal} has them. */
    static HaggleStep ofWalkedAway(Shared shared, WalkedAway walkedAway, NextCustomerView next, boolean lastToday) {
        return new HaggleStep(shared, null, null, walkedAway, next, lastToday);
    }

    public TurnRef turn() {
        return turn;
    }

    public long cash() {
        return cash;
    }

    /** The haggle in progress, or null. */
    public HaggleView haggle() {
        return haggle;
    }

    /** The deal result owed to the player, or null. */
    public DealResult deal() {
        return deal;
    }

    /** The walk-away's Lesson owed to the player, or null. */
    public WalkedAway walkedAway() {
        return walkedAway;
    }

    /** The next-goal bar (F7). */
    public GoalView goal() {
        return goal;
    }

    /** The first-time hint to show, its line in strings.csv, or null (F1; Phase 12a). */
    public String hintId() {
        return hintId;
    }

    /** On a result, the first customer waiting at the stall (F2 AC13); null during a haggle, or when nobody waits. */
    public NextCustomerView next() {
        return next;
    }

    /** On a result, whether that was the day's last customer (DR40): the evening comes next. */
    public boolean lastToday() {
        return lastToday;
    }
}
