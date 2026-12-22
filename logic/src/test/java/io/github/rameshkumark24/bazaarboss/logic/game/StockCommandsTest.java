package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

/**
 * The godown's commands (PRD F9; Phase 18): the list, a free look at the player's own item, and scrap, which sells at
 * once (DR4), fills nothing on the goal bar (HE-2), and never takes what a buyer has asked for (HE-7).
 */
class StockCommandsTest {

    private final RecordingSink sink = new RecordingSink();

    @Test
    void theList_showsWhatsHeld_againstTheLimit_andWhatsFound() {
        Game game = stocked(6);
        GodownView godown = game.stock().current(null, GodownView.Order.NEWEST).godown();
        assertEquals(6, godown.held());
        assertEquals(6, godown.items().size());
        assertEquals(60, godown.limit(), "§7.6");
        assertEquals(Play.state(sink).records().discovered().size(), godown.found());
        assertEquals(40, godown.foundOf());
        assertFalse(godown.empty());
        StallStep stall = game.stall().current();
        assertEquals(6, stall.held(), "the stall's way in says the same");
        assertEquals(60, stall.godownLimit());
    }

    /** F9 AC4: "Put on display" puts an item in the first empty slot, and has nowhere to put it once all are taken. */
    @Test
    void theFreeSlot_isTheFirstEmptyOne_untilTheDisplayIsFull() {
        Game game = stocked(6);
        int slots = game.stall().current().slots().size();
        for (int i = 0; i < slots; i++) {
            GodownStep step = game.stock().current(null, GodownView.Order.NEWEST);
            if (step.freeSlot() < 0) {
                break;
            }
            assertNull(game.stall().current().slots().get(step.freeSlot()).item());
            assertTrue(game.stall().putOnDisplay(step.turn(), game.stall().current().offDisplay().get(0).itemId(),
                    step.freeSlot()).isOk());
        }
        assertEquals(-1, game.stock().current(null, GodownView.Order.NEWEST).freeSlot());
        for (StallStep.Slot slot : game.stall().current().slots()) {
            assertTrue(slot.item() != null);
        }
    }

    /** F9 AC4; DR4: scrap sells at once, for the item's scrap value, and it's gone. */
    @Test
    void scrap_paysAtOnce_andFillsNoGoal() {
        Game game = stocked(6);
        GameState before = Play.state(sink);
        OwnedItemView item = unreserved(game);
        int commits = sink.commits();
        StallStep stall = game.stock().scrap(game.turn(), Collections.singletonList(item.id())).view();
        assertEquals(commits + 1, sink.commits());
        assertEquals(before.player().cash() + item.scrapValue(), stall.cash());
        GameState after = Play.state(sink);
        assertNull(after.godown().find(item.id()));
        assertEquals(before.player().goalProgress(), after.player().goalProgress());
        assertEquals(before.day().bohniDone(), after.day().bohniDone());
        assertNull(game.stock().item(item.id()), "\"That item's gone\" (APP-FLOW §1.8)");
        assertEquals(Rejected.NOT_AVAILABLE, game.stock().scrap(game.turn(), Collections.singletonList(item.id()))
                .reason(), "once");
    }

    /** HE-7: an item a waiting buyer has asked for stays, and refuses the whole tap. */
    @Test
    void anItemSpokenFor_isNeverScrapped() {
        for (long seed = 1; seed <= 60; seed++) {
            Game game = Play.atTheStall(seed, sink);
            Visit buyer = Play.waitingBuyer(Play.state(sink));
            if (buyer == null) {
                continue;
            }
            game = Saves.resume(Saves.withStockOf(sink.last(), 5), sink);
            long wanted = buyer.wantsItemId();
            long free = unreserved(game).id();
            int commits = sink.commits();
            assertTrue(game.stock().item(wanted).item().reserved());
            assertEquals(Rejected.NOT_AVAILABLE, game.stock().scrap(game.turn(), Arrays.asList(free, wanted))
                    .reason());
            assertEquals(commits, sink.commits(), "all of them or none");
            assertTrue(game.stock().inspect(game.turn(), wanted).isOk(), "looking is always free");
            return;
        }
        throw new AssertionError("no seed from 1 to 60 brought a buyer");
    }

    /** Q4: in the player's own godown a look costs nothing, and each finds one clue, until there are none. */
    @Test
    void inspectingYourOwnItem_isFree_andFindsEachClueOnce() {
        Game game = stocked(3);
        OwnedItemView item = unreserved(game);
        long cash = game.stall().current().cash();
        int clues = game.stock().item(item.id()).inspect().rows().size();
        for (int found = 1; found <= clues; found++) {
            ItemStep step = game.stock().inspect(game.turn(), item.id()).view();
            assertEquals(found, step.inspect().found());
            assertEquals(cash, step.cash());
        }
        assertEquals(Rejected.NOT_AVAILABLE, game.stock().inspect(game.turn(), item.id()).reason());
        assertEquals(clues, Saves.resume(sink.last(), sink).stock().item(item.id()).inspect().found(), "saved");
    }

    @Test
    void aStaleTap_changesNothing() {
        Game game = stocked(4);
        TurnRef seen = game.turn();
        OwnedItemView item = unreserved(game);
        game.stock().inspect(seen, item.id());
        int commits = sink.commits();
        assertEquals(Rejected.STALE_TURN, game.stock().scrap(seen, Collections.singletonList(item.id())).reason());
        assertEquals(Rejected.STALE_TURN, game.stock().inspect(seen, item.id()).reason());
        assertEquals(commits, sink.commits());
    }

    /** The godown is the stall's: nothing goes for scrap under an open haggle. */
    @Test
    void duringAHaggle_nothingIsScrapped() {
        Game game = stocked(4);
        long id = unreserved(game).id();
        game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
        assertFalse(game.atStall());
        assertEquals(Rejected.NOT_AVAILABLE, game.stock().scrap(game.turn(), Collections.singletonList(id)).reason());
        assertEquals(Rejected.NOT_AVAILABLE, game.stock().inspect(game.turn(), id).reason());
    }

    /** At the stall on day 1, holding this many items. */
    private Game stocked(int items) {
        Play.atTheStall(3, sink);
        Game game = Saves.resume(Saves.withStockOf(sink.last(), items), sink);
        // The lamps added are in the state, not yet in the sink: any command would save them.
        sink.commit(0, Saves.withStockOf(sink.last(), items));
        return game;
    }

    private static OwnedItemView unreserved(Game game) {
        for (OwnedItemView item : game.stock().current(null, GodownView.Order.NEWEST).godown().items()) {
            if (!item.reserved()) {
                return item;
            }
        }
        throw new AssertionError("every item is spoken for");
    }
}
