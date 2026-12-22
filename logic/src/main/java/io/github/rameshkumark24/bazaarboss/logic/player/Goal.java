package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;

/**
 * The next-goal bar (PRD F7): it counts the profit earned since the last tier, so it only ever rises. Only a
 * haggled sale's profit fills it: buying never moves it backwards, and a sale at a loss leaves it where it was.
 * Periyappa's gift is a head start on the first bar, given once per game. Until the stall exists (Phase 14), the
 * bar shows on the haggle screen; the upgrade it earns is offered at day end (Phase 19).
 */
public final class Goal {

    private Goal() {
    }

    /** Periyappa's gift, ₹: how full the first bar starts (F7 AC1). */
    public static long giftHeadStart(Tuning.Goal numbers) {
        return Money.applyBp(numbers.shopTarget(), numbers.giftHeadStartBp());
    }

    /** Gives Periyappa's gift, once per game: a new game's first bar starts with it (F7 AC1). */
    public static void giveGift(PlayerState player, Tuning.Goal numbers) {
        if (!player.periyappaGiftGiven) {
            player.goalProgress = Math.addExact(player.goalProgress, giftHeadStart(numbers));
            player.periyappaGiftGiven = true;
        }
    }

    /** The shop's bar, as a screen shows it. */
    public static GoalView view(PlayerState player, Tuning.Goal numbers) {
        return GoalView.shop(player.goalProgress, numbers.shopTarget(),
                player.goalProgress <= giftHeadStart(numbers));
    }

    /**
     * The player's one next goal (F7): the shop's bar at the stall; after the shop, every item found; then the best
     * deal to beat (Q7).
     *
     * @param bestProfit the best deal ever's profit, ₹, or 0 before one
     */
    public static GoalView next(PlayerState player, Tuning.Goal numbers, int found, int items, long bestProfit) {
        if (player.tier == Tier.STALL) {
            return view(player, numbers);
        }
        return found < items ? GoalView.findAll(found, items) : GoalView.bestDeal(Math.max(0, bestProfit));
    }

    /** Whether the bar is full and the shop still to come: the day's end offers the upgrade (F7 AC3; F10 AC4). */
    public static boolean canUpgrade(PlayerState player, Tuning.Goal numbers) {
        return player.tier == Tier.STALL && player.goalProgress >= numbers.shopTarget();
    }

    /**
     * The stall becomes a shop, once (F7 AC3). No cash is taken: it's earned. The bar counts the profit since the
     * last tier (Q6), so it starts again from ₹0, for the showroom an update brings.
     */
    public static void upgrade(PlayerState player, Tuning.Goal numbers) {
        Check.state(canUpgrade(player, numbers), "the upgrade comes with a full bar, once per tier");
        player.tier = Tier.SHOP;
        player.goalProgress = 0;
    }

    /** A sale's profit fills the bar; a loss or a break-even leaves it where it was. Returns what it added. */
    public static long addSaleProfit(PlayerState player, long profit) {
        if (profit <= 0) {
            return 0;
        }
        player.goalProgress = Math.addExact(player.goalProgress, profit);
        return profit;
    }
}
