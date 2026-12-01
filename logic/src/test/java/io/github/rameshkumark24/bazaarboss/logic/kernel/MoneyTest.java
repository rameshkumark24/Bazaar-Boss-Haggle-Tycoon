package io.github.rameshkumark24.bazaarboss.logic.kernel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

/** LLD §7.1's money table: basis points rounded half-up, negatives included, and the bazaar steps (DC-1). */
class MoneyTest {

    private static final BazaarSteps STEPS = BazaarSteps.of(0, 1, 100, 5, 1_000, 10);

    @ParameterizedTest(name = "{0} × {1} bp = {2}")
    @CsvSource({
        "100, 1000, 10",
        "5, 9000, 5",      // 90% of ₹5 is ₹4.50, which rounds to ₹5: a −10% chip there can't move (DC-1)
        "5, 1000, 1",
        "-5, 1000, -1",    // a tie moves away from zero, so a loss rounds like the same gain
        "-350, 5000, -175",
        "15, 3333, 5",
        "1, 4999, 0",
        "1, 5000, 1",
        "0, 2500, 0",
        "780, 7500, 585",
    })
    void applyBpRoundsHalfUp(long amount, int bp, long expected) {
        assertEquals(expected, Money.applyBp(amount, bp));
    }

    @Test
    void overflowIsALoudBug() {
        assertThrows(ArithmeticException.class, () -> Money.applyBp(Long.MAX_VALUE, Bp.WHOLE));
        assertThrows(ArithmeticException.class, () -> Money.add(Long.MAX_VALUE, 1));
        assertThrows(ArithmeticException.class, () -> Money.subtract(Long.MIN_VALUE, 1));
    }

    @Test
    void percentIsInBasisPoints() {
        assertEquals(-1_000, Bp.percent(-10));
        assertEquals(2_500, Bp.percent(25));
    }

    @ParameterizedTest(name = "{0}: step {1}, floor {2}, ceil {3}, round {4}")
    @CsvSource({
        "0, 1, 0, 0, 0",
        "99, 1, 99, 99, 99",
        "100, 5, 100, 100, 100",
        "102, 5, 100, 105, 100",
        "103, 5, 100, 105, 105",
        "998, 5, 995, 1000, 1000",
        "1004, 10, 1000, 1010, 1000",
        "1005, 10, 1000, 1010, 1010",
    })
    void pricesSnapToTheBazaarGrid(long price, long step, long floor, long ceil, long round) {
        assertEquals(step, STEPS.stepAt(price));
        assertEquals(floor, STEPS.floor(price));
        assertEquals(ceil, STEPS.ceil(price));
        assertEquals(round, STEPS.round(price));
    }

    @Test
    void oneStepCrossesBandEdges() {
        assertEquals(1_000, STEPS.next(995));
        assertEquals(1_010, STEPS.next(1_000));
        assertEquals(995, STEPS.previous(1_000));
        assertEquals(99, STEPS.previous(100));
        assertEquals(0, STEPS.previous(1));
        assertThrows(IllegalArgumentException.class, () -> STEPS.previous(0));
    }

    @Test
    void theGridKnowsItsOwnPrices() {
        assertTrue(STEPS.isOnGrid(105));
        assertFalse(STEPS.isOnGrid(103));
        assertFalse(STEPS.isOnGrid(1_005));
        assertFalse(STEPS.isOnGrid(-5));
    }

    @Test
    void aBrokenStepTableIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> BazaarSteps.of(1, 1));
        assertThrows(IllegalArgumentException.class, () -> BazaarSteps.of(0, 1, 101, 5));
        assertThrows(IllegalArgumentException.class, () -> BazaarSteps.of(0, 3, 100, 5));
        assertThrows(IllegalArgumentException.class, () -> BazaarSteps.of(0, 1, 100));
        assertEquals("BazaarSteps[0, 1, 100, 5, 1000, 10]", STEPS.toString());
    }
}
