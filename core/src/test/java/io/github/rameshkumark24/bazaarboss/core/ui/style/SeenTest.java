package io.github.rameshkumark24.bazaarboss.core.ui.style;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** What's new to the player is said once (F23; Phase 30e). */
class SeenTest {

    private final Seen seen = new Seen();

    /** A game just opened has nothing to count from: its cash is simply there. */
    @Test
    void theFirstCash_isNoChange_andEachAfterItCountsFromTheLast() {
        assertEquals(3_000, seen.cash(3_000));
        assertEquals(3_000, seen.cash(2_480));
        assertEquals(2_480, seen.cash(2_480));
    }

    @Test
    void aGoalFillsFromWhereItWas_andAnotherGoalStartsWhereItIs() {
        assertEquals(0.2f, seen.goal(0, 0.2f));
        assertEquals(0.2f, seen.goal(0, 0.5f));
        assertEquals(0.1f, seen.goal(1, 0.1f), "the next goal isn't the last one's bar");
    }

    @Test
    void aDaysAccounts_andACustomer_areNewOnce() {
        assertTrue(seen.firstAccounts(4));
        assertFalse(seen.firstAccounts(4));
        assertTrue(seen.firstAccounts(5));
        assertTrue(seen.firstCall(12));
        assertFalse(seen.firstCall(12));
    }
}
