package io.github.rameshkumark24.bazaarboss.logic.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.GoalTuning;
import org.junit.jupiter.api.Test;

/** The goal bar (PRD F7; Phase 12a): Periyappa's head start once, then only a sale's profit fills it. */
class GoalTest {

    private static final GoalTuning NUMBERS = new GoalTuning(25_000, 2_000);

    @Test
    void theGiftIsItsShareOfTheTarget_givenOnce() {
        PlayerState player = new PlayerState(2_500, 50, "stall", 1, 0, false);
        assertEquals(5_000, Goal.giftHeadStart(NUMBERS));
        Goal.giveGift(player, NUMBERS);
        assertEquals(5_000, player.goalProgress());
        assertTrue(player.periyappaGiftGiven());
        Goal.giveGift(player, NUMBERS);
        assertEquals(5_000, player.goalProgress(), "never twice");
    }

    @Test
    void onlyASalesProfitFillsTheBar_aLossNeverEmptiesIt() {
        PlayerState player = new PlayerState(2_500, 50, "stall", 1, 5_000, true);
        assertEquals(140, Goal.addSaleProfit(player, 140));
        assertEquals(5_140, player.goalProgress());
        assertEquals(0, Goal.addSaleProfit(player, 0), "a break-even adds nothing");
        assertEquals(0, Goal.addSaleProfit(player, -300), "a loss takes nothing away");
        assertEquals(5_140, player.goalProgress());
    }

    @Test
    void theViewSaysWhileTheBarHoldsOnlyTheGift_andStopsAtItsTarget() {
        PlayerState player = new PlayerState(2_500, 50, "stall", 1, 0, false);
        Goal.giveGift(player, NUMBERS);
        GoalView start = Goal.view(player, NUMBERS);
        assertEquals(5_000, start.progress());
        assertEquals(25_000, start.target());
        assertTrue(start.giftOnly());
        assertFalse(start.full());
        Goal.addSaleProfit(player, 1);
        assertFalse(Goal.view(player, NUMBERS).giftOnly(), "a rupee of profit is the player's own");
        Goal.addSaleProfit(player, 30_000);
        GoalView full = Goal.view(player, NUMBERS);
        assertEquals(25_000, full.progress(), "the bar never shows past its target");
        assertTrue(full.full());
    }

    /** F7 AC3: with a full bar the stall becomes a shop, no cash is taken, and it happens once. */
    @Test
    void aFullBarUpgradesOnce_forNoCash() {
        PlayerState player = new PlayerState(2_500, 50, "stall", 4, 24_999, true);
        assertFalse(Goal.canUpgrade(player, NUMBERS), "a rupee short");
        assertThrows(IllegalStateException.class, () -> Goal.upgrade(player, NUMBERS));
        Goal.addSaleProfit(player, 5_000);
        assertTrue(Goal.canUpgrade(player, NUMBERS));

        Goal.upgrade(player, NUMBERS);
        assertEquals(Tier.SHOP, player.tier());
        assertEquals("shop", player.tierId());
        assertEquals(2_500, player.cash(), "it's earned, not bought");
        assertEquals(0, player.goalProgress(), "the bar counts profit since the last tier (Q6)");

        Goal.addSaleProfit(player, 90_000);
        assertFalse(Goal.canUpgrade(player, NUMBERS), "v1 has no tier after the shop (Q7)");
        assertThrows(IllegalStateException.class, () -> Goal.upgrade(player, NUMBERS));
    }

    /** F7 AC4, Q7: after the shop, every item, then the best deal; the profit bar never comes back. */
    @Test
    void afterTheShop_theGoalIsEveryItem_thenTheBestDeal() {
        PlayerState player = new PlayerState(2_500, 50, "stall", 4, 6_000, true);
        assertEquals(GoalView.Kind.SHOP, Goal.next(player, NUMBERS, 40, 40, 900).kind(), "the shop comes first");
        PlayerState owner = new PlayerState(2_500, 50, "shop", 9, 30_000, true);
        GoalView all = Goal.next(owner, NUMBERS, 12, 40, 900);
        assertEquals(GoalView.Kind.FIND_ALL, all.kind());
        assertEquals(12, all.progress());
        assertEquals(40, all.target());
        GoalView best = Goal.next(owner, NUMBERS, 40, 40, 900);
        assertEquals(GoalView.Kind.BEST_DEAL, best.kind());
        assertEquals(900, best.progress());
        assertEquals(0, Goal.next(owner, NUMBERS, 40, 40, -50).progress(), "a loss is nothing to beat");
    }

    @Test
    void aTierV1DoesntHaveIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerState(2_500, 50, "gallery", 1, 0, true));
    }
}
