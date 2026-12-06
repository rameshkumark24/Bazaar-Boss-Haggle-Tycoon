package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.personalityOf;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import org.junit.jupiter.api.Test;

/**
 * HE-10, a property over 1,000 seeds for every customer type, each way they trade: a "Last price?" firm price
 * (DR13) and a call-back price (DR14) stay on the customer's side of the walk-away price after rounding, sit on
 * the bazaar grid, and never make things worse for the player than the table. The firm price is never better
 * for the player than their own last offer; a call-back is always better than the table.
 */
class He10PromisedPricesStayOnTheLineTest {

    private static final int SEEDS = 1_000;

    @Test
    void he10_theFirmPriceStaysOnTheCustomersSide() {
        for (Object[] pair : Haggles.everyTypeAndDirection()) {
            CustomerTypeDef type = (CustomerTypeDef) pair[0];
            Direction direction = (Direction) pair[1];
            Side side = Side.of(direction);
            for (long seed = 0; seed < SEEDS; seed++) {
                Visit visit = Haggles.fromSeed(type, direction, seed);
                Haggle haggle = opened(visit);
                if (!playSomeRounds(side, visit, haggle, seed)) {
                    continue;
                }
                long table = haggle.tablePrice();
                long last = haggle.lastPlayerOffer();
                long firm = HaggleRules.lastPrice(visit, haggle, personalityOf(visit), STEPS).price();
                String where = where(type, direction, seed, table, firm, visit);
                assertTrue(side.customerAgrees(firm, visit.walkAway()), "a firm price past the line: " + where);
                assertTrue(STEPS.isOnGrid(firm), "a firm price off the grid: " + where);
                assertFalse(side.better(table, firm), "a firm price worse than the table: " + where);
                assertFalse(last >= 0 && side.better(firm, last), "a firm price past the player's own offer: "
                        + where);
            }
        }
    }

    @Test
    void he10_aCallBackStaysOnTheCustomersSide() {
        int calls = 0;
        for (Object[] pair : Haggles.everyTypeAndDirection()) {
            CustomerTypeDef type = (CustomerTypeDef) pair[0];
            Direction direction = (Direction) pair[1];
            Side side = Side.of(direction);
            for (long seed = 0; seed < SEEDS; seed++) {
                Visit visit = Haggles.fromSeed(type, direction, seed);
                Haggle haggle = opened(visit);
                if (!playSomeRounds(side, visit, haggle, seed)) {
                    continue;
                }
                long table = haggle.tablePrice();
                Response answer = HaggleRules.playerWalksAway(visit, haggle, personalityOf(visit), STEPS,
                        Rng.seeded(seed));
                if (answer.kind() != Response.Kind.COUNTER) {
                    continue;
                }
                calls++;
                String where = where(type, direction, seed, table, answer.price(), visit);
                assertTrue(side.customerAgrees(answer.price(), visit.walkAway()), "a call-back past the line: "
                        + where);
                assertTrue(STEPS.isOnGrid(answer.price()), "a call-back off the grid: " + where);
                assertTrue(side.better(answer.price(), table), "a call-back no better than the table: " + where);
            }
        }
        assertTrue(calls > SEEDS, "only " + calls + " call-backs: the property barely ran");
    }

    /**
     * Zero to three random rounds, the same for both properties at a seed. False when the haggle ended in them,
     * so there's nothing left to ask or walk away from.
     */
    private static boolean playSomeRounds(Side side, Visit visit, Haggle haggle, long seed) {
        Rng draw = Rng.seeded(seed ^ 0x4E10L);
        int rounds = draw.nextInt(4);
        for (int round = 0; round < rounds; round++) {
            long offer = Haggles.randomOffer(side, haggle, draw);
            if (offer < 0 || Haggles.respond(visit, haggle, offer).kind() != Response.Kind.COUNTER) {
                break;
            }
        }
        return visit.status() == VisitStatus.HAGGLING;
    }

    private static String where(CustomerTypeDef type, Direction direction, long seed, long table, long price,
            Visit visit) {
        return type.id() + " " + direction + ", seed " + seed + ", table " + table + ", price " + price + ", line "
                + visit.walkAway();
    }
}
