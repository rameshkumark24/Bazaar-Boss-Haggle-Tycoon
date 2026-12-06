package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** F2 AC10, HE-1 and DC-1: a quick chip is always in the player's favour, by a full bazaar step, or greyed out. */
class QuickButtonsTest {

    @Test
    void buyingShowsMinusTenAndMinusTwentyFive_belowTheSellersPrice() {
        List<HaggleView.Quick> chips = QuickButtons.of(Side.BUYING, 800, -1, 10_000, STEPS);
        assertEquals(2, chips.size());
        assertEquals(-10, chips.get(0).percent());
        assertEquals(720, chips.get(0).price());
        assertEquals(-25, chips.get(1).percent());
        assertEquals(600, chips.get(1).price());
        assertTrue(chips.get(0).enabled() && chips.get(1).enabled());
    }

    @Test
    void everyEnabledChipBeatsTheTableByAtLeastAStep() {
        for (long table = 1; table <= 20_000; table++) {
            for (HaggleView.Quick chip : QuickButtons.of(Side.BUYING, table, -1, Long.MAX_VALUE, STEPS)) {
                if (chip.enabled()) {
                    assertTrue(chip.price() >= 1 && chip.price() <= STEPS.previous(table) && STEPS.isOnGrid(chip.price()),
                            chip.percent() + "% of ₹" + table + " offers ₹" + chip.price());
                }
            }
        }
    }

    @Test
    void aChipThatCantMoveAFullStepIsGreyedOut() {
        // DC-1: 90% of ₹5 rounds back to ₹5. 75% of it is ₹3.75, which rounds to ₹4: one step down, so it stays.
        List<HaggleView.Quick> five = QuickButtons.of(Side.BUYING, 5, -1, 10_000, STEPS);
        assertFalse(five.get(0).enabled());
        assertTrue(five.get(1).enabled());
        assertEquals(4, five.get(1).price());
        for (HaggleView.Quick chip : QuickButtons.of(Side.BUYING, 1, -1, 10_000, STEPS)) {
            assertFalse(chip.enabled(), "nothing is below ₹1");
        }
    }

    @Test
    void aChipBelowYourOwnLastOffer_orAboveYourCash_isGreyedOut() {
        List<HaggleView.Quick> afterOffering650 = QuickButtons.of(Side.BUYING, 800, 650, 10_000, STEPS);
        assertTrue(afterOffering650.get(0).enabled());
        assertFalse(afterOffering650.get(1).enabled(), "₹600 is below the ₹650 already offered");
        List<HaggleView.Quick> holding700 = QuickButtons.of(Side.BUYING, 800, -1, 700, STEPS);
        assertFalse(holding700.get(0).enabled(), "₹720 is more than ₹700 in cash");
        assertTrue(holding700.get(1).enabled());
    }

    /** F2 AC10, selling: +10% and +25% above the buyer's price, rounded up in the player's favour. */
    @Test
    void selling_plusTenAndPlusTwentyFive_roundUp() {
        List<HaggleView.Quick> chips = QuickButtons.of(Side.SELLING, 800, -1, 0, STEPS);
        assertEquals(10, chips.get(0).percent());
        assertEquals(880, chips.get(0).price());
        assertEquals(25, chips.get(1).percent());
        assertEquals(1_000, chips.get(1).price());
        assertTrue(chips.get(0).enabled() && chips.get(1).enabled(), "selling has no cash limit");
        assertEquals(515, QuickButtons.priceFor(Side.SELLING, 10, 466, STEPS), "₹512.60 rounds up to ₹515");
    }

    /** DC-1 and HE-1, selling: a chip must beat the buyer's price by a full bazaar step. */
    @Test
    void selling_atSmallPrices_aChipThatCantBeatTheTableByAStepIsGreyed() {
        for (HaggleView.Quick chip : QuickButtons.of(Side.SELLING, 1, -1, 0, STEPS)) {
            assertFalse(chip.enabled(), "+" + chip.percent() + "% of ₹1 is ₹" + chip.price());
        }
        for (long table = 1; table <= 2_000; table++) {
            if (!STEPS.isOnGrid(table)) {
                continue;
            }
            for (HaggleView.Quick chip : QuickButtons.of(Side.SELLING, table, -1, 0, STEPS)) {
                if (chip.enabled()) {
                    assertTrue(chip.price() >= STEPS.next(table), "₹" + table + ": +" + chip.percent() + "%");
                    assertTrue(STEPS.isOnGrid(chip.price()));
                }
            }
        }
    }

    /** Selling, your price only comes down: a chip above your last price is greyed out. */
    @Test
    void selling_aChipAboveYourLastPriceIsGreyed() {
        List<HaggleView.Quick> afterAsking900 = QuickButtons.of(Side.SELLING, 800, 900, 0, STEPS);
        assertTrue(afterAsking900.get(0).enabled(), "+10% is ₹880");
        assertFalse(afterAsking900.get(1).enabled(), "+25% is ₹1,000, above ₹900");
    }

    @Test
    void eachSideHasItsOwnChips() {
        assertTrue(QuickButtons.isChip(Side.BUYING, -10) && QuickButtons.isChip(Side.BUYING, -25));
        assertTrue(QuickButtons.isChip(Side.SELLING, 10) && QuickButtons.isChip(Side.SELLING, 25));
        assertFalse(QuickButtons.isChip(Side.BUYING, 10) || QuickButtons.isChip(Side.SELLING, -10));
    }
}
