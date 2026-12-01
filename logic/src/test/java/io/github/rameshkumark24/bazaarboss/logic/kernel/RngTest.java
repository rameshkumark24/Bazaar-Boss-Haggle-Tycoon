package io.github.rameshkumark24.bazaarboss.logic.kernel;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The game's randomness is exactly xoroshiro128** (TRD §4.3), so the phone and the simulator draw the same.
 * The expected values come from a separate Python implementation, and the published vector for state (1, 2).
 */
class RngTest {

    @Test
    void theAlgorithmMatchesThePublishedVector() {
        Rng rng = Rng.restore(1, 2);
        assertEquals(5_760L, rng.nextLong());
        assertEquals(97_769_243_520L, rng.nextLong());
    }

    @Test
    void aSeedSpreadsThroughSplitMix64() {
        Rng rng = Rng.seeded(42);
        assertEquals(-4_767_286_540_954_276_203L, rng.s0());
        assertEquals(2_949_826_092_126_892_291L, rng.s1());
        assertArrayEquals(new long[] {7_631_449_856_891_427_754L, 4_306_334_408_478_191_133L, 4_482_733_528_210_176_216L},
                new long[] {rng.nextLong(), rng.nextLong(), rng.nextLong()});
    }

    @Test
    void aRestoredStreamCarriesOnExactly() {
        Rng original = Rng.seeded(7);
        for (int i = 0; i < 10; i++) {
            original.nextInt(100);
        }
        Rng restored = Rng.restore(original.s0(), original.s1());
        for (int i = 0; i < 100; i++) {
            assertEquals(original.nextInt(1_000), restored.nextInt(1_000));
        }
    }

    @Test
    void nextIntStaysInItsBounds() {
        Rng rng = Rng.seeded(3);
        int[] seen = new int[7];
        for (int i = 0; i < 7_000; i++) {
            int value = rng.nextInt(7);
            assertTrue(value >= 0 && value < 7, "out of bounds: " + value);
            seen[value]++;
        }
        for (int count : seen) {
            assertTrue(count > 800, "every value turns up: " + count);
        }
        assertEquals(0, rng.nextInt(1));
        assertThrows(IllegalArgumentException.class, () -> rng.nextInt(0));
    }

    @Test
    void anAllZeroStateIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Rng.restore(0, 0));
    }
}
