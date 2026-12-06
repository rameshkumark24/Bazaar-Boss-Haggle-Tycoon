package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.buyer;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.emotional;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Offer;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Party;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** DR10: every round says what changed in the customer's mood, and why (F2 AC1). */
class Dr10EveryRoundExplainsItselfTest {

    private static final List<String> PLAYER_REASONS = Arrays.asList(
            LineId.REASON_FIRST_OFFER, LineId.REASON_INSULT, LineId.REASON_CREEP, LineId.REASON_FAIR_MOVE);
    private static final List<String> CUSTOMER_REASONS = Arrays.asList(
            LineId.REASON_OPENING, LineId.REASON_COUNTER, LineId.REASON_HOLDS);

    @Test
    void dr10_everyOfferInTheHistoryCarriesItsReason() {
        for (long seed = 0; seed < 300; seed++) {
            Visit visit = Haggles.sellerFromSeed(seed);
            Haggle haggle = opened(visit);
            Rng draw = Rng.seeded(seed + 9);
            while (visit.status() == VisitStatus.HAGGLING) {
                long offer = Haggles.randomOffer(haggle, draw);
                if (offer < 0) {
                    break;
                }
                HaggleRules.respond(visit, haggle, emotional(), false, STEPS, offer);
                for (Offer made : haggle.offers()) {
                    List<String> allowed = made.by() == Party.PLAYER ? PLAYER_REASONS : CUSTOMER_REASONS;
                    assertTrue(allowed.contains(made.reasonId()), "seed " + seed + ": " + made.reasonId());
                }
            }
        }
    }

    @Test
    void dr10_anInsultSaysSo_andCostsMoodAndPatience() {
        Visit visit = seller(400, 800, 4, 20);
        Haggle haggle = opened(visit);
        HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 300);
        assertEquals(LineId.REASON_INSULT, haggle.offers().get(1).reasonId());
        assertEquals(-15, visit.mood());
        assertEquals(2, visit.patience());
    }

    @Test
    void dr10_creepingUpSaysYouBarelyMoved() {
        Visit visit = seller(300, 800, 6, 20);
        Haggle haggle = opened(visit);
        HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 500);
        assertEquals(670, haggle.tablePrice());
        HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 510);
        assertEquals(LineId.REASON_CREEP, haggle.offers().get(3).reasonId());
        assertEquals(10, visit.mood());
    }

    @Test
    void dr10_aFairMoveWarmsThem() {
        Visit visit = seller(300, 800, 6, 20);
        Haggle haggle = opened(visit);
        HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 500);
        HaggleRules.respond(visit, haggle, emotional(), false, STEPS, 560);
        assertEquals(LineId.REASON_FAIR_MOVE, haggle.offers().get(3).reasonId());
        assertEquals(30, visit.mood());
    }

    /** Every personality, buying and selling: every offer in the history, theirs and the player's, says why. */
    @Test
    void dr10_everyRoundCarriesItsReason_anyPersonality_eitherWay() {
        List<String> reasons = Arrays.asList(LineId.REASON_OPENING, LineId.REASON_BUYER_OPENING,
                LineId.REASON_FIRST_OFFER, LineId.REASON_INSULT, LineId.REASON_INSULT_LOVED, LineId.REASON_CREEP,
                LineId.REASON_FAIR_MOVE, LineId.REASON_HURRY, LineId.REASON_COUNTER, LineId.REASON_HOLDS,
                LineId.REASON_BUYER_HOLDS);
        for (Object[] pair : Haggles.everyTypeAndDirection()) {
            CustomerTypeDef type = (CustomerTypeDef) pair[0];
            Direction direction = (Direction) pair[1];
            for (long seed = 0; seed < 100; seed++) {
                Visit visit = Haggles.fromSeed(type, direction, seed);
                Haggle haggle = opened(visit);
                Rng draw = Rng.seeded(seed + 10);
                while (visit.status() == VisitStatus.HAGGLING) {
                    long offer = Haggles.randomOffer(Side.of(direction), haggle, draw);
                    if (offer < 0) {
                        break;
                    }
                    Haggles.respond(visit, haggle, offer);
                }
                for (Offer offer : haggle.offers()) {
                    assertTrue(reasons.contains(offer.reasonId()), type.id() + " " + direction + ": " + offer.reasonId());
                }
            }
        }
    }

    /** Selling, the mirror of a lowball: asking far above the buyer's price is an insult, and says so. */
    @Test
    void dr10_selling_askingFarAboveTheirPriceIsAnInsult() {
        Visit visit = buyer("shrewd_trader", 900, 600, 6, 10);
        Haggle haggle = opened(visit);
        Haggles.respond(visit, haggle, 1_000);
        Offer ask = haggle.offers().get(1);
        assertEquals(LineId.REASON_INSULT, ask.reasonId());
        assertTrue(ask.moodAfter() < 10);
        assertEquals(LineId.REASON_BUYER_OPENING, haggle.offers().get(0).reasonId());
        assertFalse(haggle.offers().get(2).reasonId().equals(LineId.REASON_HOLDS), "a buyer's line, not a seller's");
    }
}
