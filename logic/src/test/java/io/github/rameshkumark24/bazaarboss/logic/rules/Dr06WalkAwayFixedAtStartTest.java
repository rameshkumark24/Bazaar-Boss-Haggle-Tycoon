package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.emotional;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
                HaggleRules.respond(visit, haggle, emotional(), STEPS, offer);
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
}
