package io.github.rameshkumark24.bazaarboss.core.auction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.WonLot;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Sort against a real game (PRD F5 AC6, AC10; IN-5; Phase 18): everything starts on Keep, a mark is only a mark until
 * the card's Scrap, back keeps everything, and the first 400 ms take no tap at all. The writer is played by the test.
 */
class SortFlowTest {

    private final List<Long> commits = new ArrayList<>();
    private final SaveResults saves = new SaveResults();
    private final FakeDisplay display = new FakeDisplay();
    private final Game game = WonLot.unopened((seq, document) -> commits.add(seq));
    private final SortFlow sort;
    private final List<OwnedItemView> lot;
    private final long cash;
    private StallStep backAt;
    private Long inspected;

    SortFlowTest() {
        game.reveal().all(game.turn());
        sort = new SortFlow(game);
        saves.connect(game, sort);
        sort.onBackAtStall(step -> backAt = step);
        sort.onInspect(id -> inspected = id);
        sort.attach(display);
        lot = game.reveal().current().items();
        cash = game.reveal().current().cash();
        saved();
    }

    /** IN-5: the Reveal's last fast tap, or back, lands on nothing. */
    @Test
    void theFirst400ms_takeNoTapAndNoBack() {
        int before = commits.size();
        long id = lot.get(0).id();
        sort.toggle(id);
        sort.inspect(id);
        sort.keepAll(null);
        sort.frame(0.39f);
        sort.toggle(id);
        assertTrue(display.marked.isEmpty());
        assertNull(inspected);
        assertEquals(before, commits.size());
        sort.frame(0.02f);
        sort.toggle(id);
        assertEquals(1, display.marked.size(), "then it takes them");
    }

    @Test
    void everythingStartsOnKeep_andATapMarksAndUnmarks_withNothingSaved() {
        settled();
        assertTrue(display.marked.isEmpty(), "F5 AC6");
        int before = commits.size();
        sort.toggle(lot.get(1).id());
        assertTrue(display.marked.contains(lot.get(1).id()));
        sort.toggle(lot.get(1).id());
        assertTrue(display.marked.isEmpty());
        assertEquals(before, commits.size());
        sort.askScrap();
        assertFalse(display.asking, "nothing marked, nothing to ask");
    }

    /** F5 AC6: nothing goes until the card's Scrap; then what's marked goes at once, and the rest are kept. */
    @Test
    void markedItems_goOnlyThroughTheCard() {
        settled();
        sort.toggle(lot.get(2).id());
        sort.toggle(lot.get(0).id());
        sort.scrap(null);
        assertNull(backAt, "not without the card");
        sort.askScrap();
        assertTrue(display.asking);
        assertEquals(lot.get(0).id(), sort.markedItems().get(0).id(), "listed in the lot's order");
        assertEquals(lot.get(2).id(), sort.markedItems().get(1).id());
        sort.cancelScrap();
        assertFalse(display.asking);
        assertEquals(2, display.marked.size(), "Cancel keeps the marks, and the items");
        sort.askScrap();
        sort.scrap(null);
        assertNull(backAt, "not before it's saved");
        saved();
        assertEquals(cash + lot.get(0).scrapValue() + lot.get(2).scrapValue(), backAt.cash());
        assertFalse(sort.active());
        assertNull(game.stock().item(lot.get(0).id()));
        assertNotNull(game.stock().item(lot.get(1).id()));
    }

    /** F5 AC10: back keeps everything, whatever was marked; so does Keep all. */
    @Test
    void keepAll_keepsEverything_evenWhatWasMarked() {
        settled();
        sort.toggle(lot.get(0).id());
        sort.keepAll(null);
        saved();
        assertEquals(cash, backAt.cash());
        for (OwnedItemView item : lot) {
            assertNotNull(game.stock().item(item.id()));
        }
    }

    @Test
    void underTheCard_nothingElseHappens() {
        settled();
        sort.toggle(lot.get(0).id());
        sort.askScrap();
        sort.toggle(lot.get(1).id());
        sort.inspect(lot.get(1).id());
        sort.keepAll(null);
        assertEquals(1, display.marked.size());
        assertNull(inspected);
        assertFalse(sort.isBusy());
    }

    /** LC-2: a rebuilt screen shows the marks and the card; back from Inspect, its commit is in the turn sent. */
    @Test
    void aRebuiltScreen_showsTheMarksAndTheCard_andALookInBetweenChangesNothing() {
        settled();
        sort.toggle(lot.get(0).id());
        sort.inspect(lot.get(0).id());
        assertEquals(Long.valueOf(lot.get(0).id()), inspected);
        assertTrue(game.stock().inspect(game.turn(), inspected).isOk());
        saved();
        FakeDisplay rebuilt = new FakeDisplay();
        sort.attach(rebuilt);
        assertTrue(rebuilt.marked.contains(lot.get(0).id()));
        sort.askScrap();
        sort.attach(rebuilt);
        assertTrue(rebuilt.asking);
        sort.scrap(null);
        saved();
        assertNotNull(backAt, "the look's turn isn't a stale one");
    }

    /** DESIGN §7; APP-FLOW row 6b: the button counts what goes, and with everything marked says the total. */
    @Test
    void theScrapButton_saysHowMany_andTheTotalOnlyForAll() {
        Content.useVoice(Voice.ENGLISH);
        RevealStep step = game.reveal().current();
        Set<Long> marked = new LinkedHashSet<>();
        marked.add(lot.get(0).id());
        assertEquals("Scrap 1 item", SortScreen.scrapLabel(step, marked));
        marked.add(lot.get(1).id());
        assertEquals("Scrap 2 items", SortScreen.scrapLabel(step, marked));
        long total = 0;
        for (OwnedItemView item : lot) {
            marked.add(item.id());
            total += item.scrapValue();
        }
        assertEquals("Scrap all for " + IndianNumberFormat.rupees(total), SortScreen.scrapLabel(step, marked));
    }

    private void settled() {
        sort.frame(0.5f);
    }

    private void saved() {
        saves.committed(commits.get(commits.size() - 1));
    }

    private static final class FakeDisplay implements SortDisplay {
        Set<Long> marked;
        boolean asking;

        @Override
        public void render(RevealStep step, Set<Long> now) {
            marked = new LinkedHashSet<>(now);
        }

        @Override
        public void askScrap(boolean now) {
            asking = now;
        }

        @Override
        public void saveHealth(SaveHealth health) {
        }

        @Override
        public void busy(boolean busy, Object tapped) {
        }
    }
}
