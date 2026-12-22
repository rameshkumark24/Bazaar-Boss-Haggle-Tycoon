package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * A won lot coming out of the gunny bag (PRD F5; Phase 18): item by item into the godown (AC5), all at once on back
 * (AC10), and on with the rest after a kill ("when it fails"). Every state here goes through the save and its
 * invariants.
 */
class RevealCommandsTest {

    private final RecordingSink sink = new RecordingSink();

    @Test
    void eachItemOut_isInTheGodown_found_andNotYetOnDisplay() {
        Game game = revealing();
        Auction won = Play.state(sink).day().auction();
        int stock = Play.state(sink).godown().items().size();
        for (int i = 0; i < won.lot().size(); i++) {
            int commits = sink.commits();
            RevealStep step = game.reveal().next(game.turn()).view();
            assertEquals(commits + 1, sink.commits(), "each item is one commit");
            assertEquals(i + 1, step.items().size());
            assertEquals(won.lot().size() - i - 1, step.left());
            GameState saved = Play.state(sink);
            assertEquals(stock + i + 1, saved.godown().items().size());
            OwnedItemView shown = step.items().get(i);
            OwnedItem owned = saved.godown().item(shown.id());
            OfferedItem inLot = won.lot().items().get(i);
            assertEquals(inLot.itemDefId(), owned.itemDefId(), "in the lot's order");
            assertEquals(inLot.condition(), owned.condition());
            assertEquals(inLot.giveawayClueId(), owned.giveawayClueId(), "fake or genuine as the lot was made (DR15)");
            assertFalse(shown.knownFake(), "and never said before an Inspect (F4)");
            assertNull(owned.displaySlot(), "on display only once it's kept (F6 AC8)");
            assertTrue(saved.records().discovered().contains(owned.itemDefId()), "found (F4)");
        }
        assertTrue(game.reveal().current().allOut());
        assertEquals(Rejected.NOT_AVAILABLE, game.reveal().next(game.turn()).reason(), "the bag is empty");
        assertTrue(game.revealing(), "and waits to be sorted");
    }

    /** F5 AC5: each item costs its share of the lot's price, and together they cost it exactly. */
    @Test
    void theItems_costThePrice_betweenThem() {
        for (long seed = 1; seed <= 200; seed += 20) {
            Game game = Play.wonAuction(seed, sink);
            long price = game.auction().current().result().price();
            long cash = game.auction().current().cash();
            game.auction().continueToStall(game.turn());
            RevealStep step = game.reveal().all(game.turn()).view();
            long paid = 0;
            for (OwnedItemView item : step.items()) {
                assertTrue(item.paid() >= 0);
                paid += item.paid();
            }
            assertEquals(price, paid);
            assertEquals(cash, step.cash(), "the price was paid at the hammer");
        }
    }

    /** F5 AC10: back shows them all at once, from wherever the bag had got to. */
    @Test
    void back_bringsOutTheRest_inOneCommit() {
        Game game = revealing();
        int size = game.reveal().current().lotSize();
        long first = game.reveal().next(game.turn()).view().items().get(0).id();
        int commits = sink.commits();
        RevealStep step = game.reveal().all(game.turn()).view();
        assertEquals(commits + 1, sink.commits());
        assertTrue(step.allOut());
        assertEquals(size, step.items().size());
        assertEquals(first, step.items().get(0).id(), "what was out stays out, and comes out once");
        assertEquals(Rejected.NOT_AVAILABLE, game.reveal().all(game.turn()).reason());
    }

    /** F5, "when it fails": killed at any point of the reveal, the items out are in stock, and the rest come out. */
    @Test
    void aKillMidReveal_keepsWhatsOut_andGoesOnWithTheRest() {
        Game game = revealing();
        int size = game.reveal().current().lotSize();
        for (int out = 0; out <= size; out++) {
            Game restarted = Saves.resume(sink.last(), new RecordingSink());
            assertTrue(restarted.revealing());
            assertFalse(restarted.atStall());
            assertEquals(out, restarted.reveal().current().items().size());
            assertEquals(out, stockOutOfTheBag(restarted), "in stock already");
            if (out < size) {
                assertEquals(out + 1, restarted.reveal().next(restarted.turn()).view().items().size());
                game.reveal().next(game.turn());
            }
        }
    }

    @Test
    void aStaleTap_isRefused_andBringsNothingOut() {
        Game game = revealing();
        TurnRef seen = game.turn();
        game.reveal().next(seen);
        int commits = sink.commits();
        assertEquals(Rejected.STALE_TURN, game.reveal().next(seen).reason(), "a double tap (IN-1)");
        assertEquals(Rejected.STALE_TURN, game.reveal().all(seen).reason());
        assertEquals(commits, sink.commits());
        assertEquals(1, game.reveal().current().items().size());
    }

    /** Killed under the result, the result shows again first, then the full bag (LC-3). */
    @Test
    void aKillUnderTheResult_showsTheResult_thenTheBag() {
        Play.wonAuction(1, sink);
        Game restarted = Saves.resume(sink.last(), sink);
        assertTrue(restarted.inAuction());
        assertFalse(restarted.revealing());
        restarted.auction().continueToStall(restarted.turn());
        assertTrue(restarted.revealing());
        assertEquals(0, restarted.reveal().current().items().size());
    }

    private Game revealing() {
        Game game = Play.wonAuction(1, sink);
        game.auction().continueToStall(game.turn());
        return game;
    }

    private static int stockOutOfTheBag(Game game) {
        int inStock = 0;
        for (long id : game.state().day().reveal().itemIds()) {
            if (game.state().godown().find(id) != null) {
                inStock++;
            }
        }
        return inStock;
    }
}
