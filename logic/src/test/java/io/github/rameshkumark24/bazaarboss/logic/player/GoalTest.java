package io.github.rameshkumark24.bazaarboss.logic.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import org.junit.jupiter.api.Test;

/** The goal bar (PRD F7; Phase 12a): Periyappa's head start once, then only a sale's profit fills it. */
class GoalTest {

    private static final Tuning.Goal NUMBERS = new Tuning.Goal(25_000, 2_000);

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
}
