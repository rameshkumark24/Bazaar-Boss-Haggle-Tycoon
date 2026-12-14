package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.PACK;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.emotional;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.player.Wallet;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/** DR6 and DR9: the walk-away price is fixed when the visit is made, from the item, its condition and the personality. */
class Dr06WalkAwayFixedAtStartTest {

    @Test
    void dr06_theWalkAwayPriceNeverMovesDuringAHaggle() {
        for (long seed = 0; seed < 200; seed++) {
            Visit visit = Haggles.sellerFromSeed(seed);
            long fixed = visit.walkAway();
            Haggle haggle = opened(visit);
            Rng draw = Rng.seeded(seed + 1);
            while (visit.status() == VisitStatus.HAGGLING) {
                long offer = Haggles.randomOffer(haggle, draw);
                if (offer < 0) {
                    break;
                }
                HaggleRules.respond(visit, haggle, emotional(), false, STEPS, offer);
                assertEquals(fixed, visit.walkAway(), "seed " + seed);
            }
        }
    }

    /**
     * The walk-away price comes from the item, its condition and the personality's share, drawn either side of it
     * (DR6's spread). ₹700 at 70%, 80%, 90% and 100% for conditions 2–5 is ₹490 to ₹700; the emotional seller's
     * usual 65% of that is ₹320, ₹365, ₹410 and ₹455 up to a bazaar step, and the draw moves it at most 10% of
     * the worth either way, plus the step.
     */
    @Test
    void dr09_theWalkAwayComesFromTheItemAndItsCondition_atThePersonalitysShare() {
        Map<Integer, Long> usual = new TreeMap<>();
        usual.put(2, 320L);
        usual.put(3, 365L);
        usual.put(4, 410L);
        usual.put(5, 455L);
        Map<Integer, Long> lowest = new TreeMap<>();
        Map<Integer, Long> highest = new TreeMap<>();
        for (long seed = 0; seed < 1_000; seed++) {
            Visit visit = Haggles.sellerFromSeed(seed);
            int condition = visit.brings().condition();
            long worth = VisitFactory.worth(PACK.item(Packs.BRASS_LAMP), condition, PACK.tuning());
            long drift = Math.abs(visit.walkAway() - usual.get(condition));
            assertTrue(drift <= worth / 10 + 5, "seed " + seed + ", condition " + condition + ": ₹" + visit.walkAway());
            lowest.merge(condition, visit.walkAway(), Math::min);
            highest.merge(condition, visit.walkAway(), Math::max);
        }
        for (int condition = 2; condition <= 5; condition++) {
            assertTrue(lowest.get(condition) < usual.get(condition) && highest.get(condition) > usual.get(condition),
                    "condition " + condition + " draws both sides of the usual share");
        }
    }

    @Test
    void dr09_aSellerNeverKnowsWhatThePlayerHolds() {
        for (Method method : VisitFactory.class.getMethods()) {
            for (Class<?> parameter : method.getParameterTypes()) {
                assertFalse(parameter == PlayerState.class || parameter == Wallet.class,
                        method.getName() + " takes the player's state, so a price could depend on it");
            }
        }
    }

    @Test
    void dr06_theWalkAwayPriceNeverMoves_anyPersonality_eitherWay() {
        for (Object[] pair : Haggles.everyTypeAndDirection()) {
            CustomerTypeDef type = (CustomerTypeDef) pair[0];
            Direction direction = (Direction) pair[1];
            for (long seed = 0; seed < 100; seed++) {
                Visit visit = Haggles.fromSeed(type, direction, seed);
                long fixed = visit.walkAway();
                Haggle haggle = opened(visit);
                Rng draw = Rng.seeded(seed + 1);
                while (visit.status() == VisitStatus.HAGGLING) {
                    long offer = Haggles.randomOffer(Side.of(direction), haggle, draw);
                    if (offer < 0) {
                        break;
                    }
                    Haggles.respond(visit, haggle, offer);
                    assertEquals(fixed, visit.walkAway(), type.id() + " " + direction + ", seed " + seed);
                }
            }
        }
    }

    /**
     * DR9, buying from the player: the most a buyer pays comes from the item, its condition, their personality
     * and the draw that fixes it as they arrive (DR6), never from who they are to the player or what the player
     * holds.
     */
    @Test
    void dr09_aBuyersWalkAwayComesFromTheItemAndItsCondition() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        for (CustomerTypeDef type : PACK.buyers()) {
            for (int condition = lamp.conditionMin(); condition <= lamp.conditionMax(); condition++) {
                long first = VisitFactory.buyer(1, type, PACK.personality(type.personalityId()), lamp, condition, 1,
                        PACK.tuning(), STEPS, Rng.seeded(condition), Haggles.MIDDLE, false).walkAway();
                long again = VisitFactory.buyer(9, type, PACK.personality(type.personalityId()), lamp, condition, 7,
                        PACK.tuning(), STEPS, Rng.seeded(condition), 0, false).walkAway();
                assertEquals(first, again, type.id() + ", condition " + condition);
                assertTrue(STEPS.isOnGrid(first));
            }
        }
    }

    /**
     * DR6's spread (Phase 12a): each customer's walk-away price is drawn up to 10% of the item's worth either side
     * of their personality's usual share, so the market price on screen never gives it away. The busy shopper
     * pays 115% of the lamp's worth as a rule: for condition 4, worth ₹630, that's 105% to 125% of it, ₹661.50 to
     * ₹787.50, down on the bazaar grid.
     */
    @Test
    void dr06_eachWalkAwayIsDrawnAroundTheUsualShare_andVaries() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        Map<Long, Integer> seen = new TreeMap<>();
        for (long seed = 0; seed < 2_000; seed++) {
            long walkAway = VisitFactory.buyer(1, PACK.customerType("busy_shopper"), PACK.personality("rushed_buyer"),
                    lamp, 4, 1, PACK.tuning(), STEPS, Rng.seeded(seed), Haggles.MIDDLE, false).walkAway();
            assertTrue(walkAway >= 660 && walkAway <= 785, "seed " + seed + ": ₹" + walkAway);
            seen.merge(walkAway, 1, Integer::sum);
        }
        assertTrue(seen.size() >= 20, "it varies across the range, not a few prices: " + seen.keySet());
        assertTrue(seen.containsKey(660L) || seen.containsKey(665L), "the low end is reached: " + seen.keySet());
        assertTrue(seen.containsKey(785L) || seen.containsKey(780L), "the high end is reached: " + seen.keySet());
    }

    /** HE-2: every seller's walk-away price stays above scrap, whoever they are. */
    @Test
    void dr09_noSellerEverSellsAtScrap() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        for (CustomerTypeDef type : PACK.sellers()) {
            for (long seed = 0; seed < 100; seed++) {
                Visit visit = Haggles.fromSeed(type, Direction.SELLS, seed);
                assertTrue(visit.walkAway() > lamp.scrapValue(), type.id() + ", seed " + seed);
                assertTrue(visit.openingPrice() >= visit.walkAway(), type.id() + " opens below their line");
            }
        }
    }

    /** A buyer opens at or below their line, and at ₹1 or more. */
    @Test
    void dr09_aBuyerOpensBelowTheirLine() {
        for (CustomerTypeDef type : PACK.buyers()) {
            for (long seed = 0; seed < 100; seed++) {
                Visit visit = Haggles.fromSeed(type, Direction.BUYS, seed);
                assertTrue(visit.openingPrice() >= 1 && visit.openingPrice() <= visit.walkAway(), type.id());
            }
        }
    }
}
