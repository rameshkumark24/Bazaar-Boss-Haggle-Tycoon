package io.github.rameshkumark24.bazaarboss.core.godown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.testing.WonLot;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GodownStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The godown against a real game (PRD F9; EF-2; Phase 18): the list through its filter and in its order, an item on
 * and off display, scrapped only through its card, and each result shown once it's saved. The writer is played by
 * the test, through {@link SaveResults} as the launch wires it.
 */
class GodownFlowTest {

    private final List<Long> commits = new ArrayList<>();
    private final SaveResults saves = new SaveResults();
    private final FakeDisplay display = new FakeDisplay();
    private final Game game = WonLot.unopened((seq, document) -> commits.add(seq));
    private final GodownFlow godown = new GodownFlow(game);
    private StallStep backAt;
    private Long inspected;

    GodownFlowTest() {
        game.reveal().all(game.turn());
        game.reveal().sort(game.turn(), new ArrayList<>());
        saves.connect(game, godown);
        godown.onBackAtStall(step -> backAt = step);
        godown.onInspect(id -> inspected = id);
        saved();
        godown.begin();
        godown.attach(display);
    }

    @Test
    void itOpensOnEverythingHeld_newestFirst_andOtherOrdersStartAtTheTop() {
        assertEquals(game.stall().current().held(), items().size());
        assertTrue(items().get(0).id() > items().get(1).id());
        assertFalse(display.fromTop);
        godown.ask(GodownFlow.Card.ORDER);
        assertEquals(GodownFlow.Card.ORDER, display.card);
        godown.orderBy(GodownView.Order.CONDITION);
        assertNull(display.card, "a choice closes its card");
        assertTrue(display.fromTop);
        for (int i = 1; i < items().size(); i++) {
            assertTrue(items().get(i - 1).condition() >= items().get(i).condition());
        }
        godown.close();
        godown.begin();
        assertEquals(GodownView.Order.CONDITION, godown.shown().godown().order(), "the order stays as chosen");
    }

    /** F9 AC3: a category with nothing in it says so, and Clear brings everything back; so does opening it again. */
    @Test
    void aFilter_canHideEverything_andIsClearedByItsButton_orByOpeningAgain() {
        String empty = null;
        for (GodownView.Category category : display.rendered.godown().categories()) {
            empty = category.held() == 0 ? category.id() : empty;
        }
        godown.ask(GodownFlow.Card.FILTER);
        godown.filterBy(empty);
        assertTrue(display.rendered.godown().filteredToNothing());
        assertFalse(display.rendered.godown().empty());
        godown.filterBy(null);
        assertFalse(items().isEmpty());
        godown.filterBy(empty);
        godown.close();
        godown.begin();
        assertFalse(godown.shown().godown().filteredToNothing(), "nothing is hidden from a player who just came in");
    }

    /** F9 AC4: off display and back on, into the first empty slot, each once it's saved. */
    @Test
    void anItem_goesOffDisplay_andBackOn_onceSaved() {
        OwnedItemView item = displayed();
        godown.choose(item);
        assertEquals(GodownFlow.Card.ITEM, display.card);
        godown.moveDisplay();
        assertNull(display.card);
        assertTrue(find(item.id()).onDisplay(), "not before it's saved");
        assertTrue(godown.isBusy());
        saved();
        assertFalse(find(item.id()).onDisplay());
        godown.choose(find(item.id()));
        godown.moveDisplay();
        saved();
        assertTrue(find(item.id()).onDisplay());
        godown.close();
        assertEquals(display.rendered.turn(), backAt.turn(), "the stall gets the display as it now is");
    }

    /** F9 AC4; DESIGN §7: nothing goes for scrap without its card, and Close or Cancel keeps it. */
    @Test
    void anItem_isScrappedOnlyThroughItsCard() {
        OwnedItemView item = items().get(0);
        long cash = display.rendered.cash();
        int before = commits.size();
        godown.choose(item);
        godown.scrap(null);
        godown.askScrap();
        assertEquals(GodownFlow.Card.SCRAP, display.card);
        godown.closeCard();
        godown.scrap(null);
        assertEquals(before, commits.size());
        godown.choose(item);
        godown.askScrap();
        godown.scrap(null);
        assertEquals(GodownFlow.Card.SCRAP, display.card, "its button shows it saving");
        assertEquals(cash, display.rendered.cash());
        saved();
        assertNull(display.card);
        assertNull(find(item.id()));
        assertEquals(cash + item.scrapValue(), display.rendered.cash());
    }

    /** EF-2: with the last item scrapped under a filter, the godown is empty, not "filtered to nothing". */
    @Test
    void theLastItemScrappedUnderAFilter_leavesItEmpty_notFiltered() {
        while (!godown.shown().godown().empty()) {
            godown.filterBy(null);
            OwnedItemView item = items().get(0);
            godown.filterBy(item.categoryId());
            godown.choose(item);
            godown.askScrap();
            godown.scrap(null);
            saved();
        }
        assertNotNull(display.rendered.godown().filter(), "the filter is still on");
        assertTrue(display.rendered.godown().empty());
        assertFalse(display.rendered.godown().filteredToNothing());
    }

    /** A fake found out by Inspect says so once the godown is back on top. */
    @Test
    void afterInspect_theListIsReadAgain_andTheNextCommandIsntStale() {
        OwnedItemView item = items().get(0);
        godown.choose(item);
        godown.inspect();
        assertEquals(Long.valueOf(item.id()), inspected);
        assertNull(display.card);
        assertTrue(game.stock().inspect(game.turn(), item.id()).isOk());
        saved();
        godown.attach(display);
        assertEquals(game.turn(), display.rendered.turn());
        godown.choose(find(item.id()));
        godown.askScrap();
        godown.scrap(null);
        saved();
        assertNull(find(item.id()));
    }

    /** LC-2: a rebuilt screen shows the same list, and the card that was up. */
    @Test
    void aRebuiltScreen_showsTheListAndTheCard() {
        godown.orderBy(GodownView.Order.PAID);
        godown.choose(items().get(1));
        FakeDisplay rebuilt = new FakeDisplay();
        godown.attach(rebuilt);
        assertEquals(GodownView.Order.PAID, rebuilt.rendered.godown().order());
        assertEquals(GodownFlow.Card.ITEM, rebuilt.card);
        assertEquals(items().get(1).id(), rebuilt.item.id());
    }

    @Test
    void whileAStepSaves_everythingWaits_backToo() {
        godown.choose(displayed());
        godown.moveDisplay();
        int before = commits.size();
        godown.ask(GodownFlow.Card.FILTER);
        godown.choose(items().get(0));
        godown.close();
        assertNull(display.card);
        assertNull(backAt);
        assertEquals(before, commits.size());
        saved();
        godown.close();
        assertNotNull(backAt);
        assertFalse(godown.active());
    }

    private List<OwnedItemView> items() {
        return display.rendered.godown().items();
    }

    private OwnedItemView displayed() {
        for (OwnedItemView item : items()) {
            if (item.onDisplay()) {
                return item;
            }
        }
        throw new AssertionError("a kept lot fills the empty slots (F6 AC8)");
    }

    private OwnedItemView find(long id) {
        for (OwnedItemView item : items()) {
            if (item.id() == id) {
                return item;
            }
        }
        return null;
    }

    private void saved() {
        saves.committed(commits.get(commits.size() - 1));
    }

    private static final class FakeDisplay implements GodownDisplay {
        GodownStep rendered;
        boolean fromTop;
        GodownFlow.Card card;
        OwnedItemView item;

        @Override
        public void render(GodownStep step, boolean top) {
            rendered = step;
            fromTop = top;
        }

        @Override
        public void showCard(GodownFlow.Card now, OwnedItemView about) {
            card = now;
            item = about;
        }

        @Override
        public void saveHealth(SaveHealth health) {
        }

        @Override
        public void busy(boolean busy, Object tapped) {
        }
    }
}
