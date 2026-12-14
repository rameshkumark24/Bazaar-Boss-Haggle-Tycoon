package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.buyer;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.emotional;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import org.junit.jupiter.api.Test;

/** DR8: a customer never agrees past their walk-away price; out of patience, an offer that meets it is taken. */
class Dr08NoDealPastTheLineTest {

    @Test
    void dr08_patienceOut_offerMeetsLine_accepts() {
        Visit visit = seller(400, 600, 1, 20);
        Response response = HaggleRules.respond(visit, opened(visit), emotional(), false, STEPS, 450);
        assertEquals(Response.Kind.DEAL, response.kind());
        assertEquals(450, response.price());
        assertEquals(VisitStatus.DONE, visit.status());
    }

    @Test
    void dr08_patienceOut_offerBelowLine_walks() {
        Visit visit = seller(400, 600, 1, 20);
        Response response = HaggleRules.respond(visit, opened(visit), emotional(), false, STEPS, 350);
        assertEquals(Response.Kind.WALK, response.kind());
        // A first offer that uses the last patience was too low: "start nearer his price" (F2 AC8; Phase 12a).
        assertEquals(LineId.LESSON_INSULTED, response.lessonLineId());
        assertEquals(VisitStatus.LEFT, visit.status());
    }

    @Test
    void dr08_anOfferAtTheLineWithinAStepOfTheTable_isTaken() {
        Visit visit = seller(410, 415, 4, 20);
        Response response = HaggleRules.respond(visit, opened(visit), emotional(), false, STEPS, 410);
        assertEquals(Response.Kind.DEAL, response.kind());
        assertEquals(410, response.price());
    }

    @Test
    void dr08_aCounterStopsAtTheLine_evenWhenTheOfferIsFarBelowIt() {
        // Conceding toward a ₹300 offer would give ₹425. The line is ₹500, so the counter stops at or above it.
        Visit visit = seller(500, 520, 10, 20);
        Response response = HaggleRules.respond(visit, opened(visit), emotional(), false, STEPS, 300);
        assertEquals(Response.Kind.COUNTER, response.kind());
        assertTrue(response.price() >= 500, "a counter at ₹" + response.price());
    }

    /**
     * The rule holds for any seller, not just the slice's placeholder numbers: random lines, asking prices,
     * patience and moods, with random legal offers.
     */
    @Test
    void dr08_noCounterOrDealPassesTheLine_forAnySeller() {
        Rng draw = Rng.seeded(808);
        for (int sellerNumber = 0; sellerNumber < 3_000; sellerNumber++) {
            long walkAway = STEPS.ceil(100 + draw.nextInt(900));
            long opening = STEPS.ceil(walkAway + draw.nextInt((int) walkAway * 2 + 1));
            Visit visit = seller(walkAway, opening, 1 + draw.nextInt(12), -50 + draw.nextInt(101));
            Haggle haggle = opened(visit);
            while (visit.status() == VisitStatus.HAGGLING) {
                long offer = Haggles.randomOffer(haggle, draw);
                if (offer < 0) {
                    break;
                }
                Response response = HaggleRules.respond(visit, haggle, emotional(), false, STEPS, offer);
                if (response.kind() != Response.Kind.WALK) {
                    assertTrue(response.price() >= walkAway, "seller " + sellerNumber + ": ₹" + response.price()
                            + " is past the line of ₹" + walkAway);
                }
            }
        }
    }

    @Test
    void dr08_acceptingTheTableIsNeverPastTheLine() {
        Visit visit = seller(410, 780, 4, 20);
        Haggle haggle = opened(visit);
        HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 585);
        Response response = HaggleRules.accept(visit, haggle);
        assertEquals(haggle.tablePrice(), response.price());
        assertTrue(response.price() >= visit.walkAway());
    }

    /** Over 1,000 sellers and random legal offers: no deal and no counter ever passes the line. */
    @Test
    void dr08_noDealOrCounterEverPassesTheLine_andNobodyWalksFromAnOfferThatMeetsIt() {
        for (long seed = 0; seed < 1_000; seed++) {
            Visit visit = Haggles.sellerFromSeed(seed);
            Haggle haggle = opened(visit);
            Rng draw = Rng.seeded(seed ^ 0x5EEDL);
            for (int round = 0; round < 50 && visit.status() == VisitStatus.HAGGLING; round++) {
                long table = haggle.tablePrice();
                long offer = Haggles.randomOffer(haggle, draw);
                if (offer < 0) {
                    assertTrue(HaggleRules.accept(visit, haggle).price() >= visit.walkAway());
                    break;
                }
                Response response = HaggleRules.respond(visit, haggle, emotional(), false, STEPS, offer);
                String where = "seed " + seed + ", round " + round + ", offer " + offer + ", table " + table;
                if (response.kind() == Response.Kind.COUNTER) {
                    assertTrue(response.price() >= visit.walkAway(), "a counter past the line: " + where);
                    assertTrue(response.price() <= table && response.price() > offer, "a counter out of place: " + where);
                } else if (response.kind() == Response.Kind.DEAL) {
                    assertTrue(response.price() >= visit.walkAway(), "a deal past the line: " + where);
                } else {
                    assertTrue(offer < visit.walkAway(), "walked from an offer that met the line: " + where);
                }
            }
        }
    }

    @Test
    void dr08_selling_patienceOut_aPriceAtOrBelowTheLineIsTaken_aboveItTheyWalk() {
        Visit taken = buyer("shrewd_trader", 900, 700, 1, 10);
        Response deal = Haggles.respond(taken, opened(taken), 880);
        assertEquals(Response.Kind.DEAL, deal.kind());
        assertEquals(880, deal.price());
        Visit gone = buyer("shrewd_trader", 900, 700, 1, 10);
        Response walk = Haggles.respond(gone, opened(gone), 950);
        assertEquals(Response.Kind.WALK, walk.kind());
        // A first price that uses the last patience asked too much: "start nearer his price" (F2 AC8; Phase 12a).
        assertEquals(LineId.LESSON_ASKED_TOO_MUCH, walk.lessonLineId());
    }

    @Test
    void dr08_selling_aCounterStopsAtTheLine_evenWhenTheAskIsFarAboveIt() {
        Visit visit = buyer("antique_collector", 900, 880, 10, 10);
        Response response = Haggles.respond(visit, opened(visit), 1_500);
        assertEquals(Response.Kind.COUNTER, response.kind());
        assertTrue(response.price() <= 900, "a counter at ₹" + response.price());
    }

    /**
     * Every personality, buying and selling, over 1,000 customers each with random legal offers: no deal and
     * no counter passes the line, each counter sits between the offer and the table, and nobody walks from an
     * offer that already meets their line when their patience runs out.
     */
    @Test
    void dr08_noDealOrCounterEverPassesTheLine_anyPersonality_eitherWay() {
        for (Object[] pair : Haggles.everyTypeAndDirection()) {
            CustomerTypeDef type = (CustomerTypeDef) pair[0];
            Direction direction = (Direction) pair[1];
            Side side = Side.of(direction);
            for (long seed = 0; seed < 1_000; seed++) {
                Visit visit = Haggles.fromSeed(type, direction, seed);
                Haggle haggle = opened(visit);
                Rng draw = Rng.seeded(seed ^ 0x5EEDL);
                for (int round = 0; round < 50 && visit.status() == VisitStatus.HAGGLING; round++) {
                    long table = haggle.tablePrice();
                    long offer = Haggles.randomOffer(side, haggle, draw);
                    if (offer < 0) {
                        assertTrue(side.customerAgrees(HaggleRules.accept(visit, haggle).price(), visit.walkAway()));
                        break;
                    }
                    Response response = Haggles.respond(visit, haggle, offer);
                    String where = type.id() + " " + direction + ", seed " + seed + ", round " + round + ", offer "
                            + offer + ", table " + table + ", line " + visit.walkAway();
                    if (response.kind() == Response.Kind.COUNTER) {
                        assertTrue(side.customerAgrees(response.price(), visit.walkAway()), "a counter past the line: "
                                + where);
                        assertTrue(side.better(offer, response.price()) && !side.better(table, response.price()),
                                "a counter out of place, not between the offer and the table: " + where);
                    } else if (response.kind() == Response.Kind.DEAL) {
                        assertTrue(side.customerAgrees(response.price(), visit.walkAway()), "a deal past the line: "
                                + where);
                    } else if (visit.patience() == 0) {
                        assertFalse(side.customerAgrees(offer, visit.walkAway()),
                                "out of patience, walked from an offer that met the line: " + where);
                    }
                }
            }
        }
    }
}
