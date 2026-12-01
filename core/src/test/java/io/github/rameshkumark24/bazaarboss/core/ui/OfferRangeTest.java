package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import org.junit.jupiter.api.Test;

/** The offer slider moves in bazaar steps (DESIGN §2.7; TRD §4.2), inside the view's range. */
class OfferRangeTest {

    private static final BazaarSteps STEPS = BazaarSteps.of(0, 1, 100, 5, 1_000, 10);

    @Test
    void aBoundOffTheGridMovesInwards() {
        OfferRange range = OfferRange.of(1, 2_045, STEPS);
        assertEquals(1, range.low());
        assertEquals(2_040, range.high());
        assertEquals(1_010, OfferRange.of(1_003, 2_000, STEPS).low());
    }

    @Test
    void everyStopAlongTheTrackIsOnTheGridAndInRange() {
        OfferRange range = OfferRange.of(1, 1_995, STEPS);
        for (int i = 0; i <= 1_000; i++) {
            long value = range.valueAt(i / 1_000f);
            assertTrue(STEPS.isOnGrid(value), value + " is off the grid");
            assertTrue(value >= range.low() && value <= range.high(), value + " is out of range");
        }
    }

    @Test
    void theTracksEndsAreTheRangesEnds() {
        OfferRange range = OfferRange.of(320, 605, STEPS);
        assertEquals(320, range.valueAt(0));
        assertEquals(605, range.valueAt(1));
        assertEquals(320, range.valueAt(-3));
        assertEquals(605, range.valueAt(7));
    }

    @Test
    void theNudgesMoveOneStepAndStopAtTheEnds() {
        OfferRange range = OfferRange.of(95, 1_010, STEPS);
        assertEquals(460, range.next(455));
        assertEquals(450, range.previous(455));
        assertEquals(100, range.next(99));
        assertEquals(99, range.previous(100));
        assertEquals(1_010, range.next(1_000));
        assertEquals(1_010, range.next(1_010));
        assertEquals(95, range.previous(95));
    }

    @Test
    void aStopAndItsPlaceAgree() {
        OfferRange range = OfferRange.of(1, 1_200, STEPS);
        for (long value = range.low(); value < range.high(); value = range.next(value)) {
            assertEquals(value, range.valueAt(range.fractionOf(value)));
        }
    }

    @Test
    void oneStopIsStillARange() {
        OfferRange range = OfferRange.of(455, 455, STEPS);
        assertEquals(455, range.valueAt(0.7f));
        assertEquals(0, range.fractionOf(455));
        assertEquals(455, range.next(455));
    }

    @Test
    void noStopsMeansADisabledSlider() {
        OfferRange range = OfferRange.of(600, 595, STEPS);
        assertTrue(range.isEmpty());
        assertThrows(IllegalStateException.class, () -> range.valueAt(0.5f));
    }
}
