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

    @Test
    void dr09_theWalkAwayComesFromTheItemAndItsCondition_atThePersonalitysShare() {
        Map<Integer, Long> byCondition = new TreeMap<>();
        for (long seed = 0; seed < 1_000; seed++) {
            Visit visit = Haggles.sellerFromSeed(seed);
            Long earlier = byCondition.put(visit.brings().condition(), visit.walkAway());
            if (earlier != null) {
                assertEquals(earlier.longValue(), visit.walkAway(), "the same condition, the same walk-away price");
            }
        }
        Map<Integer, Long> expected = new TreeMap<>();
        // ₹700 at 70%, 80%, 90% and 100% for conditions 2–5, then the emotional seller's 65%, up to a bazaar step.
        expected.put(2, 320L);
        expected.put(3, 365L);
        expected.put(4, 410L);
        expected.put(5, 455L);
        assertEquals(expected, byCondition);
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

    /** DR9, buying from the player: the most a buyer pays comes from the item, its condition and their personality. */
    @Test
    void dr09_aBuyersWalkAwayComesFromTheItemAndItsCondition() {
        ItemDef lamp = PACK.item(Packs.BRASS_LAMP);
        for (CustomerTypeDef type : PACK.buyers()) {
            for (int condition = lamp.conditionMin(); condition <= lamp.conditionMax(); condition++) {
                long first = VisitFactory.buyer(1, type, PACK.personality(type.personalityId()), lamp, condition, 1,
                        PACK.tuning(), STEPS, Haggles.MIDDLE, false).walkAway();
                long again = VisitFactory.buyer(9, type, PACK.personality(type.personalityId()), lamp, condition, 7,
                        PACK.tuning(), STEPS, 0, false).walkAway();
                assertEquals(first, again, type.id() + ", condition " + condition);
                assertTrue(STEPS.isOnGrid(first));
            }
        }
        // The busy shopper pays up to 115% of the lamp's worth: ₹700 at 90% for condition 4 is ₹630, and 115% of
        // that is ₹724.50, which rounds half up to ₹725, a bazaar price.
        assertEquals(725, VisitFactory.buyer(1, PACK.customerType("busy_shopper"), PACK.personality("rushed_buyer"),
                lamp, 4, 1, PACK.tuning(), STEPS, Haggles.MIDDLE, false).walkAway());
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
