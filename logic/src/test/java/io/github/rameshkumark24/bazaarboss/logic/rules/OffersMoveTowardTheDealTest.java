package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.buyer;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import org.junit.jupiter.api.Test;

/**
 * PRD F2: the player's offers only move toward the deal. Buying, never below your own last offer (decided
 * 2026-12-01); selling, your price never goes up (decided 2026-12-02). The rule, the view's range and the quick
 * chips all agree.
 */
class OffersMoveTowardTheDealTest {

    private static HaggleView view(Visit visit, Haggle haggle, long cash) {
        String type = visit.customerTypeId();
        return HaggleView.of(visit, haggle, PACK.customerType(type), Haggles.personalityOf(visit),
                PACK.item(Packs.BRASS_LAMP), 4, 630, STEPS, cash);
    }

    @Test
    void buying_belowYourLastOfferIsTooLow_andTheSliderStartsThere() {
        Visit visit = seller(400, 800, 6, 20);
        Haggle haggle = opened(visit);
        Haggles.respond(visit, haggle, 550);
        assertEquals(Rejected.TOO_LOW, HaggleRules.refuseOffer(visit, haggle, STEPS, 545, 2_500));
        assertNull(HaggleRules.refuseOffer(visit, haggle, STEPS, 550, 2_500), "holding firm is allowed");
        assertEquals(550, view(visit, haggle, 2_500).offerMin());
    }

    @Test
    void selling_aboveYourLastPriceIsTooHigh_andTheSliderStopsThere() {
        Visit visit = buyer("shrewd_trader", 900, 600, 6, 10);
        Haggle haggle = opened(visit);
        Haggles.respond(visit, haggle, 800);
        assertEquals(Rejected.TOO_HIGH, HaggleRules.refuseOffer(visit, haggle, STEPS, 805, 2_500));
        assertNull(HaggleRules.refuseOffer(visit, haggle, STEPS, 800, 2_500), "holding firm is allowed");
        HaggleView view = view(visit, haggle, 2_500);
        assertEquals(800, view.offerMax());
        assertEquals(STEPS.next(haggle.tablePrice()), view.offerMin());
        for (HaggleView.Quick chip : view.quick()) {
            assertEquals(chip.price() <= 800 && chip.price() > haggle.tablePrice(), chip.enabled(),
                    "+" + chip.percent() + "% at ₹" + chip.price());
        }
    }

    /** HE-1, mirrored: selling at or below the buyer's own price is Accept's job. */
    @Test
    void selling_atOrBelowTheirPriceIsWorseThanTheTable() {
        Visit visit = buyer("shrewd_trader", 900, 600, 6, 10);
        Haggle haggle = opened(visit);
        assertEquals(Rejected.WORSE_THAN_TABLE, HaggleRules.refuseOffer(visit, haggle, STEPS, 600, 2_500));
        assertEquals(Rejected.WORSE_THAN_TABLE, HaggleRules.refuseOffer(visit, haggle, STEPS, 500, 2_500));
        assertNull(HaggleRules.refuseOffer(visit, haggle, STEPS, 605, 2_500));
    }

    /** DR2 limits what the player pays, never what they ask: selling has no cash limit, and Accept is always there. */
    @Test
    void selling_hasNoCashLimit() {
        Visit visit = buyer("shrewd_trader", 900, 600, 6, 10);
        Haggle haggle = opened(visit);
        assertNull(HaggleRules.refuseOffer(visit, haggle, STEPS, 1_000, 0));
        assertNull(HaggleRules.refuseAccept(visit, haggle, 0));
        HaggleView broke = view(visit, haggle, 0);
        assertTrue(broke.acceptAvailable());
        assertTrue(broke.offerAvailable());
        assertFalse(broke.buying());
        assertEquals(1_200, broke.offerMax(), "before the first price, up to twice their offer");
    }

    /** K8: a price off the bazaar grid is refused, not a crash, both ways. */
    @Test
    void aPriceOffTheGridIsRefused() {
        Visit selling = buyer("shrewd_trader", 900, 600, 6, 10);
        assertEquals(Rejected.OFF_GRID, HaggleRules.refuseOffer(selling, opened(selling), STEPS, 703, 2_500));
        Visit buying = seller(400, 800, 6, 20);
        assertEquals(Rejected.OFF_GRID, HaggleRules.refuseOffer(buying, opened(buying), STEPS, 503, 2_500));
    }
}
