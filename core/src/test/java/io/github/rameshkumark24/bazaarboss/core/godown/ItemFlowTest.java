package io.github.rameshkumark24.bazaarboss.core.godown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.testing.WonLot;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.ItemStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Inspect of the player's own item against a real game (PRD F4, F9 AC4; Q4; Phase 18): each look finds the next clue
 * for nothing, once it's saved; back waits for a look on its way; and an item that's gone opens nothing.
 */
class ItemFlowTest {

    private final List<Long> commits = new ArrayList<>();
    private final SaveResults saves = new SaveResults();
    private final FakeDisplay display = new FakeDisplay();
    private final Game game = WonLot.unopened((seq, document) -> commits.add(seq));
    private final ItemFlow item = new ItemFlow(game);
    private int closed;

    ItemFlowTest() {
        game.reveal().all(game.turn());
        saves.connect(game, item);
        item.onClose(() -> closed++);
        saved();
    }

    @Test
    void eachLook_findsTheNextClue_forNothing_onceItsSaved() {
        assertTrue(item.open(firstItem(), "ui_back_to_lot"));
        item.attach(display);
        int clues = display.rendered.inspect().rows().size();
        long cash = display.rendered.cash();
        for (int found = 0; found < clues; found++) {
            assertEquals(found, display.rendered.inspect().found());
            item.look(null);
            item.look(null);
            item.close();
            assertEquals(found, display.rendered.inspect().found(), "not before it's saved");
            assertEquals(0, closed, "back waits, like any tap");
            saved();
        }
        assertEquals(clues, display.rendered.inspect().found());
        assertFalse(display.rendered.inspect().moreToFind());
        assertEquals(cash, display.rendered.cash());
        int before = commits.size();
        item.look(null);
        assertEquals(before, commits.size(), "nothing left to find");
        item.close();
        assertEquals(1, closed);
        assertFalse(item.active());
    }

    @Test
    void anItemThatsGone_opensNothing() {
        assertFalse(item.open(-1, "ui_back_to_lot"));
        assertFalse(item.active());
        item.look(null);
        item.close();
        assertEquals(0, closed);
    }

    private long firstItem() {
        return game.reveal().current().items().get(0).id();
    }

    private void saved() {
        saves.committed(commits.get(commits.size() - 1));
    }

    private static final class FakeDisplay implements ItemDisplay {
        ItemStep rendered;

        @Override
        public void render(ItemStep step) {
            rendered = step;
        }

        @Override
        public void saveHealth(SaveHealth health) {
        }

        @Override
        public void busy(boolean busy, Object tapped) {
        }
    }
}
