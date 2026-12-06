package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.buyer;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.personalityOf;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.respond;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.TurnRef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Offer;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * DR13: "Last price?" once per haggle. The customer names a firm price the player can accept with one tap, and
 * the chip greys out (F2 AC6). It's on the customer's side of their line (HE-10's property is in
 * {@link He10PromisedPricesStayOnTheLineTest}).
 */
class Dr13LastPriceOnceTest {

    /** The emotional seller gives up half the gap: ₹800 on the table, ₹400 their line, so ₹600. */
    @Test
    void dr13_theFirmPriceCanBeAcceptedAtOnce() {
        Visit visit = seller(400, 800, 4, 20);
        Haggle haggle = opened(visit);
        Response firm = HaggleRules.lastPrice(visit, haggle, personalityOf(visit), STEPS);
        assertEquals(Response.Kind.COUNTER, firm.kind());
        assertEquals(600, firm.price());
        assertEquals(600, haggle.tablePrice());
        assertEquals(LineId.REASON_LAST_PRICE, last(haggle).reasonId());
        Response deal = HaggleRules.accept(visit, haggle);
        assertEquals(Response.Kind.DEAL, deal.kind());
        assertEquals(600, deal.price());
    }

    @Test
    void dr13_itsOncePerHaggle() {
        Visit visit = seller(400, 800, 4, 20);
        Haggle haggle = opened(visit);
        assertNull(HaggleRules.refuseLastPrice(haggle));
        HaggleRules.lastPrice(visit, haggle, personalityOf(visit), STEPS);
        assertTrue(haggle.lastPriceUsed());
        assertEquals(Rejected.ALREADY_USED, HaggleRules.refuseLastPrice(haggle));
    }

    /** Asking isn't an offer, so it isn't a round: patience and mood stay where they were (DR12 counts offers). */
    @Test
    void dr13_askingCostsNoPatienceOrMood() {
        Visit visit = seller(400, 800, 4, 20);
        Haggle haggle = opened(visit);
        HaggleRules.lastPrice(visit, haggle, personalityOf(visit), STEPS);
        assertEquals(4, visit.patience());
        assertEquals(20, visit.mood());
        assertEquals(0, haggle.round());
        assertEquals(VisitStatus.HAGGLING, visit.status());
    }

    /** A firm price better for the player than their own offer would be silly: they'd take the offer. */
    @Test
    void dr13_itsNeverBetterForThePlayerThanTheirOwnLastOffer() {
        Visit visit = seller(400, 800, 4, 20);
        Haggle haggle = opened(visit);
        assertEquals(Response.Kind.COUNTER, respond(visit, haggle, 750).kind());
        Response firm = HaggleRules.lastPrice(visit, haggle, personalityOf(visit), STEPS);
        assertEquals(750, firm.price());
    }

    /** Firm means firm: after it, a lower offer meets a customer who holds, round after round. */
    @Test
    void dr13_theCustomerHoldsAtTheFirmPrice() {
        Visit visit = seller(400, 800, 4, 20);
        Haggle haggle = opened(visit);
        HaggleRules.lastPrice(visit, haggle, personalityOf(visit), STEPS);
        Response answer = respond(visit, haggle, 500);
        assertEquals(Response.Kind.COUNTER, answer.kind());
        assertEquals(600, answer.price());
        assertEquals(LineId.REASON_HOLDS, last(haggle).reasonId());
    }

    /** Selling: the tough bargainer gives up 30% of the gap, ₹600 offered up toward their ₹1,000 line: ₹720. */
    @Test
    void dr13_aBuyersFirmPriceIsTheMirror() {
        Visit visit = buyer("shrewd_trader", 1_000, 600, 5, 0);
        Haggle haggle = opened(visit);
        Response firm = HaggleRules.lastPrice(visit, haggle, personalityOf(visit), STEPS);
        assertEquals(720, firm.price());
        Response deal = HaggleRules.accept(visit, haggle);
        assertEquals(720, deal.price());
    }

    /** Through the game: the chip works once, then greys out, and the save remembers it (F2 AC6). */
    @Test
    void dr13_theChipGreysOutAndStaysGreyAfterAReload() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        assertTrue(game.haggle().current().haggle().lastPriceAvailable());
        assertEquals(-1, game.haggle().current().haggle().firmPrice());
        TurnRef before = game.turn();
        Outcome<HaggleStep> asked = game.haggle().askLastPrice(before);
        assertTrue(asked.isOk());
        assertFalse(asked.view().haggle().lastPriceAvailable());
        assertEquals(Rejected.ALREADY_USED, game.haggle().askLastPrice(game.turn()).reason());
        assertEquals(Rejected.STALE_TURN, game.haggle().askLastPrice(before).reason());
        assertTrue(Saves.load(sink.last()).state().day().haggle().lastPriceUsed());
        long firm = asked.view().haggle().priceOnTable();
        assertEquals(firm, asked.view().haggle().firmPrice());
        assertEquals(firm, game.haggle().accept(game.turn()).view().deal().price());
    }

    private static Offer last(Haggle haggle) {
        List<Offer> offers = haggle.offers();
        return offers.get(offers.size() - 1);
    }
}
