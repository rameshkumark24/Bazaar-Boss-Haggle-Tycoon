package io.github.rameshkumark24.bazaarboss.logic.day;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Planning a market day's customers (PRD F6): the first-ever customer first, no type twice when there are fewer
 * places than types, and a seed plans the same day on every phone. DR40's 5–8 a day, every type each day, is
 * {@code rules/Dr40TheDaysCustomersTest}'s (K16; the lab's week checks it through the game, HaggleLabTest).
 */
class DayPlannerTest {

    private static final List<String> TYPES = Arrays.asList("walk_in_seller", "shrewd_trader", "busy_shopper",
            "antique_collector", "smooth_talker");

    @Test
    void theFirstComesFirst_andEveryTypeStillComes() {
        for (long seed = 1; seed <= 500; seed++) {
            List<String> plan = DayPlanner.plan(Rng.seeded(seed), TYPES, 5, 8, "walk_in_seller");
            assertEquals("walk_in_seller", plan.get(0), "seed " + seed);
            assertTrue(plan.containsAll(TYPES), "seed " + seed + ": " + plan);
        }
    }

    /** With fewer places than types, nobody comes twice: each place goes to a different type. */
    @Test
    void fewerPlacesThanTypes_noTypeTwice() {
        for (long seed = 1; seed <= 500; seed++) {
            List<String> plan = DayPlanner.plan(Rng.seeded(seed), TYPES, 3, 3, null);
            assertEquals(3, new HashSet<>(plan).size(), "seed " + seed + ": " + plan);
        }
    }

    @Test
    void theSameSeedPlansTheSameDay_andAnotherSeedMostlyNot() {
        int differ = 0;
        for (long seed = 1; seed <= 100; seed++) {
            assertEquals(DayPlanner.plan(Rng.seeded(seed), TYPES, 5, 8, null),
                    DayPlanner.plan(Rng.seeded(seed), TYPES, 5, 8, null));
            differ += DayPlanner.plan(Rng.seeded(seed), TYPES, 5, 8, null)
                    .equals(DayPlanner.plan(Rng.seeded(seed + 1_000), TYPES, 5, 8, null)) ? 0 : 1;
        }
        assertTrue(differ > 90, differ + " of 100");
    }

    @Test
    void aPlanThatCantBe_isRefused() {
        assertThrows(IllegalArgumentException.class, () -> DayPlanner.plan(Rng.seeded(1), TYPES, 6, 5, null));
        assertThrows(IllegalArgumentException.class, () -> DayPlanner.plan(Rng.seeded(1), TYPES, 0, 5, null));
        assertThrows(IllegalArgumentException.class,
                () -> DayPlanner.plan(Rng.seeded(1), Arrays.<String>asList(), 5, 8, null));
        assertThrows(IllegalArgumentException.class, () -> DayPlanner.plan(Rng.seeded(1), TYPES, 5, 8, "dragon"));
    }
}
