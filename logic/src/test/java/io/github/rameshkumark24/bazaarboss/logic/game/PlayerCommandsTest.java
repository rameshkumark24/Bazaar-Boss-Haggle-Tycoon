package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.player.LowCashView;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/** The ways out when broke (PRD F11): the loan and the cheap-seller day, each one commit, each kept by a restart. */
class PlayerCommandsTest {

    private static final String OWING = "{\"principal\":1000,\"repaid\":100,\"repayShareBp\":2000,\"takenOnDay\":1}";

    /** A morning at the stall with this much cash and nothing in the godown. */
    private static Game broke(long cash, RecordingSink sink) {
        RecordingSink before = new RecordingSink();
        Play.toTheMorning(7, before);
        return Play.edited(before, sink, json -> withCash(json, cash)
                .replaceFirst("\"godown\":\\[.*?\\],\"day\"", "\"godown\":[],\"day\""));
    }

    private static String withCash(String json, long cash) {
        return json.replaceFirst("\"cash\":\\d+", "\"cash\":" + cash);
    }

    @Test
    void aPlayerWithCashOrStock_isntBroke() {
        RecordingSink sink = new RecordingSink();
        Game game = Play.toTheMorning(7, sink);
        assertNull(game.stall().current().lowCash());
        assertEquals(Rejected.NOT_BROKE, game.player().takeLoan(game.turn()).reason());
        assertEquals(Rejected.NOT_BROKE, game.player().cheapSellerDay(game.turn()).reason());
        // No cash at all, but the lamp bought on day 1 is worth more than the line.
        RecordingSink poor = new RecordingSink();
        Game stocked = Play.edited(sink, poor, json -> withCash(json, 0));
        assertFalse(Play.state(poor).godown().items().isEmpty());
        assertNull(stocked.stall().current().lowCash());
    }

    @Test
    void theCard_saysTheTermsFirst() {
        LowCashView card = broke(200, new RecordingSink()).stall().current().lowCash();
        assertEquals(1_000, card.loan());
        assertEquals(20, card.repayPercent());
        assertEquals(0, card.owed());
        assertTrue(card.canBorrow());
        assertFalse(card.canScrap(), "nothing in the godown");
        assertTrue(card.canSendSellers());
        assertTrue(card.cheapSellersToday(), "it's still morning");
    }

    /** IN-1: a second tap answers the turn before the loan, and borrows nothing. */
    @Test
    void takingTheLoan_isOneCommit_andADoubleTapBorrowsOnce() {
        RecordingSink sink = new RecordingSink();
        Game game = broke(200, sink);
        int commits = sink.commits();
        TurnRef seen = game.turn();
        StallStep lent = game.player().takeLoan(seen).view();
        assertEquals(commits + 1, sink.commits());
        assertEquals(1_200, lent.cash());
        assertEquals(1_000, lent.loanLeft());
        assertNull(lent.lowCash(), "with ₹1,200 the player isn't broke");
        assertEquals(Rejected.STALE_TURN, game.player().takeLoan(seen).reason());
        assertEquals(commits + 1, sink.commits());
        StallStep again = Saves.resume(sink.last(), new RecordingSink()).stall().current();
        assertEquals(1_200, again.cash());
        assertEquals(1_000, again.loanLeft());
    }

    @Test
    void theCheapSellerDay_survivesARestart() {
        RecordingSink sink = new RecordingSink();
        Game game = broke(200, sink);
        assertTrue(game.player().cheapSellerDay(game.turn()).isOk());
        assertTrue(Saves.resume(sink.last(), new RecordingSink()).stall().current().lowCash().cheapSellersComing());
    }

    @Test
    void nothingIsLent_overAHaggle() {
        RecordingSink before = new RecordingSink();
        Saves.newGame(7, before);
        Game haggling = Play.edited(before, new RecordingSink(), json -> withCash(json, 40));
        assertEquals(Rejected.NOT_AVAILABLE, haggling.player().takeLoan(haggling.turn()).reason());
    }

    /** DR3, end to end: a sale through the haggle pays its share back; the deal card says how much and what's left. */
    @Test
    void aSale_paysItsShareBack_andTheResultSaysSo_acrossARestart() {
        RecordingSink before = new RecordingSink();
        Game first = Saves.newGame(11, before);
        assertTrue(Play.untilABuyer(first, before, 30));
        RecordingSink sink = new RecordingSink();
        Game game = Play.edited(before, sink, json -> json.replaceFirst("\"loan\":null", "\"loan\":" + OWING));
        Visit buyer = Play.haggling(sink);
        assertEquals(Direction.BUYS, buyer.direction());
        long cash = Play.state(sink).player().cash();
        long price = game.haggle().current().haggle().priceOnTable();
        Play.accept(game);
        DealResult result = game.haggle().current().deal();
        long share = Math.min(900, Math.max(1, price / 5));
        assertEquals(share, result.loanRepaid());
        assertEquals(900 - share, result.loanLeft());
        assertEquals(cash + price - share, game.haggle().current().cash());
        assertEquals(price - result.costBasis(), result.profit(), "what went back isn't a loss");
        DealResult again = Saves.resume(sink.last(), new RecordingSink()).haggle().current().deal();
        assertNotNull(again);
        assertEquals(share, again.loanRepaid());
        assertEquals(900 - share, again.loanLeft());
    }

    /** SV-3: a save whose loan is all paid back loads without it, repaired, not refused. */
    @Test
    void aSaveWithARepaidLoan_loadsWithoutIt() {
        RecordingSink before = new RecordingSink();
        Play.toTheMorning(7, before);
        Game game = Play.edited(before, new RecordingSink(), json -> json.replaceFirst("\"loan\":null",
                "\"loan\":{\"principal\":1000,\"repaid\":1000,\"repayShareBp\":2000,\"takenOnDay\":1}"));
        assertEquals(0, game.stall().current().loanLeft());
        assertNull(game.state().player().loan());
    }
}
