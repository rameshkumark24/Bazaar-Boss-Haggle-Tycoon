package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.Reputation;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/** DR9 and HE-2: a seller's walk-away price is never below scrap plus a margin, so buying only to scrap never pays. */
class VisitFactoryTest {

    private static final Tuning TUNING = PACK.tuning();

    @Test
    void aSellersWalkAwayIsNeverBelowScrapPlusTheMargin() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        ItemDef cheap = new ItemDef("cheap_tin_lamp", "brass", "item_cheap_tin_lamp", 200, 150, 1, 5, 0,
                lamp.rarity(), lamp.clues(), lamp.artKit());
        // The property over 1,000 seeds × every personality that sells (LLD §7.1), at both ends of the meter.
        for (ItemDef item : new ItemDef[] {lamp, cheap}) {
            long floor = item.scrapValue() + Math.max(1, item.scrapValue() * TUNING.scrapMarginBp() / 10_000);
            for (CustomerTypeDef type : PACK.sellers()) {
                for (long seed = 0; seed < 1_000; seed++) {
                    int reputation = seed % 2 == 0 ? Reputation.LOWEST : Reputation.HIGHEST;
                    Visit visit = VisitFactory.walkInSeller(1, type, PACK.personality(type.personalityId()), item,
                            TUNING, STEPS, Rng.seeded(seed), reputation);
                    assertTrue(visit.walkAway() >= floor, type.id() + ", " + item.id() + ", seed " + seed + ": ₹"
                            + visit.walkAway());
                    assertTrue(visit.walkAway() > item.scrapValue(), "never at or below scrap");
                }
            }
        }
        assertEquals(180, VisitFactory.sellerWalkAway(cheap, 1, 6_500, TUNING, STEPS), "the floor holds the price up");
    }

    @Test
    void theWalkAwayFollowsTheCondition() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        long[] expected = {320, 365, 410, 455};
        for (int condition = 2; condition <= 5; condition++) {
            assertEquals(expected[condition - 2], VisitFactory.sellerWalkAway(lamp, condition, 6_500, TUNING, STEPS));
        }
    }

    /**
     * The usual share, before DR6's spread: the busy shopper pays 115% of the lamp's worth. ₹700 at 90% for
     * condition 4 is ₹630, and 115% of that is ₹724.50, which rounds half up to ₹725, a bazaar price.
     */
    @Test
    void aBuyersUsualShare_isOnTheGrid() {
        assertEquals(725, VisitFactory.buyerWalkAway(PACK.item(Packs.BRASS_LAMP), 4, 11_500, TUNING, STEPS, false));
    }

    /** DR6's spread: one draw, uniform, up to the tuning's spread either side, even at a spread of 0. */
    @Test
    void theSpreadStaysWithinTheTuning() {
        Set<Integer> seen = new TreeSet<>();
        for (long seed = 0; seed < 5_000; seed++) {
            int spread = VisitFactory.spreadBp(Rng.seeded(seed), TUNING);
            assertTrue(Math.abs(spread) <= TUNING.walkAwaySpreadBp(), "seed " + seed + ": " + spread + " bp");
            seen.add(spread);
        }
        assertTrue(seen.contains(-TUNING.walkAwaySpreadBp()) || seen.contains(TUNING.walkAwaySpreadBp()) || seen.size()
                > TUNING.walkAwaySpreadBp(), "the draw reaches across the range");
    }

    /** A visit waits until it's served; opening its haggle starts it, once. */
    @Test
    void aVisitOpensItsHaggleOnce() {
        Visit visit = Haggles.sellerFromSeed(3);
        assertEquals(VisitStatus.WAITING, visit.status());
        VisitFactory.openHaggle(visit);
        assertEquals(VisitStatus.HAGGLING, visit.status());
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                () -> VisitFactory.openHaggle(visit));
    }

    @Test
    void theOpeningPriceSitsAboveTheWalkAway_onTheGrid() {
        for (long seed = 0; seed < 500; seed++) {
            Visit visit = Haggles.sellerFromSeed(seed);
            assertTrue(visit.openingPrice() > visit.walkAway());
            assertTrue(STEPS.isOnGrid(visit.openingPrice()) && STEPS.isOnGrid(visit.walkAway()));
        }
    }

    @Test
    void theConditionComesFromTheItemsRange() {
        Set<Integer> seen = new TreeSet<>();
        for (long seed = 0; seed < 500; seed++) {
            seen.add(Haggles.sellerFromSeed(seed).brings().condition());
        }
        assertEquals(new TreeSet<>(java.util.Arrays.asList(2, 3, 4, 5)), seen);
    }

    @Test
    void aHaggleOpensWithTheSellersPrice() {
        Visit visit = Haggles.sellerFromSeed(42);
        Haggle haggle = VisitFactory.openHaggle(visit);
        assertEquals(0, haggle.round());
        assertEquals(1, haggle.offers().size());
        assertEquals(Party.CUSTOMER, haggle.offers().get(0).by());
        assertEquals(visit.openingPrice(), haggle.tablePrice());
        assertEquals(LineId.REASON_OPENING, haggle.offers().get(0).reasonId());
        assertEquals(-1, haggle.lastPlayerOffer());
    }
}
