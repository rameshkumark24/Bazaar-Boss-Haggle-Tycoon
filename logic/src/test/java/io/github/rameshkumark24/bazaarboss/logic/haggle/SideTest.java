package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Every price rule's mirror (PRD F2): buying, lower is better for the player; selling, higher. */
class SideTest {

    @Test
    void theSideFollowsTheCustomer() {
        assertEquals(Side.BUYING, Side.of(Direction.SELLS));
        assertEquals(Side.SELLING, Side.of(Direction.BUYS));
    }

    @Test
    void betterForThePlayer_isLowerBuying_andHigherSelling() {
        assertTrue(Side.BUYING.better(400, 500));
        assertFalse(Side.BUYING.better(500, 500));
        assertTrue(Side.SELLING.better(600, 500));
        assertFalse(Side.SELLING.better(500, 500));
        assertEquals(400, Side.BUYING.best(400, 500));
        assertEquals(500, Side.SELLING.best(400, 500));
        assertEquals(500, Side.BUYING.worst(400, 500));
        assertEquals(400, Side.SELLING.worst(400, 500));
    }

    /** DR8: a seller deals at or above the line, a buyer at or below it. */
    @Test
    void theCustomerAgreesOnlyOnTheirSideOfTheLine() {
        assertTrue(Side.BUYING.customerAgrees(500, 500));
        assertTrue(Side.BUYING.customerAgrees(600, 500));
        assertFalse(Side.BUYING.customerAgrees(495, 500));
        assertTrue(Side.SELLING.customerAgrees(500, 500));
        assertTrue(Side.SELLING.customerAgrees(400, 500));
        assertFalse(Side.SELLING.customerAgrees(505, 500));
    }

    /** HE-10: rounding for the customer never crosses their line; rounding for the player is in their favour. */
    @Test
    void roundingFollowsWhoseSideItIs() {
        // ₹100–₹999 moves in ₹5 steps.
        assertEquals(505, Side.BUYING.roundForCustomer(STEPS, 503));
        assertEquals(500, Side.SELLING.roundForCustomer(STEPS, 503));
        assertEquals(500, Side.BUYING.roundForPlayer(STEPS, 503));
        assertEquals(505, Side.SELLING.roundForPlayer(STEPS, 503));
    }

    @Test
    void movesAndSharesPointTheRightWay() {
        assertEquals(450, Side.BUYING.towardPlayer(500, 50));
        assertEquals(550, Side.SELLING.towardPlayer(500, 50));
        assertEquals(550, Side.BUYING.towardCustomer(500, 50));
        assertEquals(450, Side.SELLING.towardCustomer(500, 50));
        assertEquals(450, Side.BUYING.shareTowardPlayer(500, 1_000));
        assertEquals(550, Side.SELLING.shareTowardPlayer(500, 1_000));
        assertEquals(495, Side.BUYING.stepTowardPlayer(STEPS, 500));
        assertEquals(505, Side.SELLING.stepTowardPlayer(STEPS, 500));
        assertEquals(-1, Side.BUYING.stepTowardPlayer(STEPS, 0));
        assertEquals(50, Side.gap(450, 500));
        assertEquals(50, Side.gap(500, 450));
    }
}
