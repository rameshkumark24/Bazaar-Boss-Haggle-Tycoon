package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** What the face and the sounds follow (PRD F23) is what the mood really did, and what the line beside it says. */
class LandedTest {

    /** Every kind of customer, either way, over many haggles: WELL is a better mood, and BADLY is a worse one. */
    @Test
    void itIsWhatTheMoodDid_forEveryCustomer() {
        Set<HaggleView.Landed> seen = EnumSet.noneOf(HaggleView.Landed.class);
        for (Object[] pair : Haggles.everyTypeAndDirection()) {
            CustomerTypeDef type = (CustomerTypeDef) pair[0];
            Direction direction = (Direction) pair[1];
            for (long seed = 0; seed < 200; seed++) {
                Visit visit = Haggles.fromSeed(type, direction, seed);
                Haggle haggle = Haggles.opened(visit);
                Rng draw = Rng.seeded(seed + 30);
                assertEquals(HaggleView.Landed.UNMOVED, view(visit, haggle, type).landed(), "before any offer");
                while (visit.status() == VisitStatus.HAGGLING) {
                    long offer = Haggles.randomOffer(Side.of(direction), haggle, draw);
                    if (offer < 0) {
                        break;
                    }
                    int before = visit.mood();
                    boolean first = haggle.offers().size() == 1;
                    Haggles.respond(visit, haggle, offer);
                    if (visit.status() != VisitStatus.HAGGLING) {
                        break;
                    }
                    HaggleView.Landed landed = view(visit, haggle, type).landed();
                    String said = type.id() + " " + direction + " " + seed + ": " + before + " to " + visit.mood();
                    assertTrue(landed != HaggleView.Landed.WELL || visit.mood() > before, said);
                    assertTrue(landed != HaggleView.Landed.BADLY || visit.mood() < before, said);
                    assertTrue(landed != HaggleView.Landed.UNMOVED || first, said);
                    seen.add(landed);
                }
            }
        }
        assertEquals(EnumSet.allOf(HaggleView.Landed.class), seen);
    }

    /** "Last price?" isn't an offer: their firm price says nothing of how the offer before it landed. */
    @Test
    void askingForTheirLastPrice_landsNothing() {
        Visit visit = Haggles.seller(300, 800, 6, 20);
        Haggle haggle = Haggles.opened(visit);
        Haggles.respond(visit, haggle, 500);
        Haggles.respond(visit, haggle, 560);
        CustomerTypeDef type = Haggles.PACK.customerType(visit.customerTypeId());
        assertEquals(HaggleView.Landed.WELL, view(visit, haggle, type).landed());
        HaggleRules.lastPrice(visit, haggle, Haggles.personalityOf(visit), Haggles.STEPS);
        HaggleView view = view(visit, haggle, type);
        assertEquals(LineId.REASON_LAST_PRICE, view.offers().get(view.offers().size() - 1).reasonId());
        assertEquals(HaggleView.Landed.UNMOVED, view.landed());
    }

    private static HaggleView view(Visit visit, Haggle haggle, CustomerTypeDef type) {
        return HaggleView.of(visit, haggle, type, Haggles.personalityOf(visit), Haggles.PACK.items().get(0), 2, 600,
                Haggles.STEPS, 5_000);
    }
}
