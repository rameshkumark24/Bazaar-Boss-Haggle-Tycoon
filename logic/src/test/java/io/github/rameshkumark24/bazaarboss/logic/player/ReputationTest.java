package io.github.rameshkumark24.bazaarboss.logic.player;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.logic.content.ReputationTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import org.junit.jupiter.api.Test;

/** The reputation meter (PRD F8): 0–100, and what it does to the customers who arrive. */
class ReputationTest {

    private static final ReputationTuning NUMBERS = Packs.slice().tuning().reputation();

    private static PlayerState at(int reputation) {
        return new PlayerState(2_500, reputation, "stall", 1, 0, false);
    }

    @Test
    void theMeterStaysWithin0To100_andSaysWhatChanged() {
        PlayerState player = at(99);
        assertEquals(1, Reputation.change(player, 1));
        assertEquals(0, Reputation.change(player, 1));
        assertEquals(100, player.reputation());
        PlayerState low = at(2);
        assertEquals(-2, Reputation.change(low, -3));
        assertEquals(0, low.reputation());
    }

    /** F8 AC4: at its lowest, fair deals raise it again. */
    @Test
    void f8ac4_fromTheBottom_aFairDealRaisesItAgain() {
        PlayerState player = at(Reputation.LOWEST);
        assertEquals(NUMBERS.fairDeal(), Reputation.change(player, NUMBERS.fairDeal()));
        assertEquals(Reputation.LOWEST + NUMBERS.fairDeal(), player.reputation());
    }

    @Test
    void patience_isOneMoreRoundPerStepAboveTheMiddle_oneFewerBelow_neverBelowOne() {
        int middle = Tuning.REPUTATION_MIDDLE;
        int step = NUMBERS.patienceStep();
        assertEquals(3, Reputation.patienceStart(3, middle, NUMBERS));
        assertEquals(3, Reputation.patienceStart(3, middle + step - 1, NUMBERS));
        assertEquals(4, Reputation.patienceStart(3, middle + step, NUMBERS));
        assertEquals(3, Reputation.patienceStart(3, middle - step + 1, NUMBERS));
        assertEquals(2, Reputation.patienceStart(3, middle - step, NUMBERS));
        assertEquals(1, Reputation.patienceStart(1, Reputation.LOWEST, NUMBERS));
        assertEquals(3 + (Reputation.HIGHEST - middle) / step, Reputation.patienceStart(3, Reputation.HIGHEST, NUMBERS));
    }

    @Test
    void aGoodName_getsAFairerFirstPrice_aBadOne_aWorse() {
        int gap = 4_000;
        int swing = NUMBERS.markupSwingBp();
        assertEquals(gap, Reputation.openingGapBp(gap, Tuning.REPUTATION_MIDDLE, NUMBERS));
        assertEquals(gap * (10_000 - swing) / 10_000, Reputation.openingGapBp(gap, Reputation.HIGHEST, NUMBERS));
        assertEquals(gap * (10_000 + swing) / 10_000, Reputation.openingGapBp(gap, Reputation.LOWEST, NUMBERS));
    }
}
