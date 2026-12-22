package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The Sort list (PRD F5 AC6, AC10; Phase 18): every item starts as Keep, the marked ones go for scrap at once, and
 * keeping them all, which is what back does, scraps nothing. Every state here goes through the save.
 */
class SortTest {

    private static final int SLOTS = Saves.pack().tuning().stall().displaySlots();

    private final RecordingSink sink = new RecordingSink();

    /** F5 AC10: back keeps everything. F6 AC8: what's kept goes on display while a slot is free. */
    @Test
    void keepingEverything_scrapsNothing_andFillsTheDisplay() {
        Game game = sorting();
        List<OwnedItemView> lot = game.reveal().current().items();
        GameState before = Play.state(sink);
        int free = SLOTS - onDisplay(before);
        int commits = sink.commits();
        StallStep stall = game.reveal().sort(game.turn(), Collections.<Long>emptyList()).view();
        assertEquals(commits + 1, sink.commits());
        assertTrue(stall.morning());
        assertTrue(game.atStall());
        assertFalse(game.revealing());
        GameState after = Play.state(sink);
        assertNull(after.day().reveal());
        assertEquals(before.player().cash(), after.player().cash());
        assertEquals(before.godown().items().size(), after.godown().items().size());
        assertEquals(Math.min(SLOTS, onDisplay(before) + lot.size()), onDisplay(after));
        for (int i = 0; i < lot.size(); i++) {
            assertEquals(i < free, after.godown().item(lot.get(i).id()).displaySlot() != null,
                    "in the order they came out");
        }
        assertTrue(game.stall().openStall(game.turn()).isOk(), "the morning goes on");
    }

    /** F5 AC6: the marked items are sold at once for the total the card shows; the rest are kept. */
    @Test
    void theMarkedItems_goForScrapAtOnce_andTheRestAreKept() {
        Game game = sorting();
        List<OwnedItemView> lot = game.reveal().current().items();
        GameState before = Play.state(sink);
        List<Long> marked = Arrays.asList(lot.get(0).id(), lot.get(2).id());
        long total = lot.get(0).scrapValue() + lot.get(2).scrapValue();
        assertTrue(game.reveal().sort(game.turn(), marked).isOk());
        GameState after = Play.state(sink);
        assertEquals(before.player().cash() + total, after.player().cash());
        assertNull(after.godown().find(marked.get(0)));
        assertNull(after.godown().find(marked.get(1)));
        assertNotNull(after.godown().find(lot.get(1).id()), "not marked, so kept");
        assertEquals(before.player().goalProgress(), after.player().goalProgress(), "scrap never fills the bar (HE-2)");
        assertEquals(before.player().reputation(), after.player().reputation());
        assertFalse(after.day().bohniDone(), "scrap isn't the day's first sale");
    }

    /** What the card asks about is what the dealer pays (F5 AC6), and an id that isn't this lot's adds nothing. */
    @Test
    void theCardsTotal_isWhatTheScrapDealerPays() {
        Game game = sorting();
        RevealStep lot = game.reveal().current();
        List<Long> marked = Arrays.asList(lot.items().get(1).id(), lot.items().get(2).id());
        long total = lot.scrapValueOf(marked);
        assertEquals(lot.items().get(1).scrapValue() + lot.items().get(2).scrapValue(), total);
        assertEquals(total, lot.scrapValueOf(Arrays.asList(marked.get(0), marked.get(1), -1L)));
        assertEquals(0, lot.scrapValueOf(Collections.<Long>emptyList()));
        long cash = lot.cash();
        assertEquals(cash + total, game.reveal().sort(game.turn(), marked).view().cash());
    }

    /** The stall under a won lot is covered, and not by a haggle: nothing there opens one. */
    @Test
    void whileTheLotWaits_theStallIsCovered_butNotByAHaggle() {
        Game game = sorting();
        assertFalse(game.stall().current().haggling());
        assertFalse(game.stall().current().canClose());
        assertFalse(game.atStall());
    }

    @Test
    void aWholeLot_canGoForScrap() {
        Game game = sorting();
        long cash = game.reveal().current().cash();
        long total = 0;
        List<Long> all = new ArrayList<>();
        for (OwnedItemView item : game.reveal().current().items()) {
            all.add(item.id());
            total += item.scrapValue();
        }
        assertTrue(game.reveal().sort(game.turn(), all).isOk());
        assertEquals(cash + total, Play.state(sink).player().cash());
    }

    /** Only this lot's items, each once, and only once the bag is empty: anything else changes nothing. */
    @Test
    void whatIsntOnTheList_cantBeScrappedFromIt() {
        Game game = Play.wonAuction(1, sink);
        long owned = Play.state(sink).godown().items().get(0).id();
        game.auction().continueToStall(game.turn());
        assertEquals(Rejected.NOT_AVAILABLE, game.reveal().sort(game.turn(), Collections.<Long>emptyList()).reason(),
                "the bag is still full");
        TurnRef old = game.turn();
        long first = game.reveal().all(old).view().items().get(0).id();
        int commits = sink.commits();
        assertEquals(Rejected.NOT_AVAILABLE, game.reveal().sort(game.turn(), Arrays.asList(first, owned)).reason(),
                "an item that isn't the lot's");
        assertEquals(Rejected.NOT_AVAILABLE, game.reveal().sort(game.turn(), Arrays.asList(first, first)).reason());
        assertEquals(Rejected.STALE_TURN, game.reveal().sort(old, Collections.<Long>emptyList()).reason());
        assertEquals(commits, sink.commits());
        assertEquals(Rejected.NOT_AVAILABLE, game.stock().scrap(game.turn(), Collections.singletonList(owned)).reason(),
                "the godown isn't on screen");
    }

    /** What's marked is the screen's until it's confirmed: a kill on Sort finds every item in stock, to sort again. */
    @Test
    void aKillOnSort_comesBackToSort_withNothingScrapped() {
        Game game = sorting();
        int size = game.reveal().current().lotSize();
        Game restarted = Saves.resume(sink.last(), sink);
        assertTrue(restarted.revealing());
        assertTrue(restarted.reveal().current().allOut());
        assertEquals(size, restarted.reveal().current().items().size());
        assertTrue(restarted.reveal().sort(restarted.turn(), Collections.<Long>emptyList()).isOk());
    }

    /** APP-FLOW §2.2, 5: Inspect is one tap from each row, and free: the item is the player's own (Q4). */
    @Test
    void anItemOnTheList_canBeInspected_forNothing() {
        Game game = sorting();
        long id = game.reveal().current().items().get(0).id();
        ItemStep before = game.stock().item(id);
        assertEquals(0, before.inspect().patienceCost());
        ItemStep after = game.stock().inspect(game.turn(), id).view();
        assertEquals(before.inspect().found() + 1, after.inspect().found());
        assertTrue(game.revealing(), "still sorting");
        assertEquals(after.inspect().knownFake(), game.reveal().current().items().get(0).knownFake());
        long elsewhere = -1;
        for (OwnedItem item : Play.state(sink).godown().items()) {
            if (!Play.state(sink).day().reveal().itemIds().contains(item.id())) {
                elsewhere = item.id();
            }
        }
        assertEquals(Rejected.NOT_AVAILABLE, game.stock().inspect(game.turn(), elsewhere).reason(),
                "only what's on the list");
    }

    private Game sorting() {
        Game game = Play.wonAuction(1, sink);
        game.auction().continueToStall(game.turn());
        game.reveal().all(game.turn());
        return game;
    }

    private static int onDisplay(GameState state) {
        int shown = 0;
        for (OwnedItem item : state.godown().items()) {
            if (item.displaySlot() != null) {
                shown++;
            }
        }
        return shown;
    }
}
