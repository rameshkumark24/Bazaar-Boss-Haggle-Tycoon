package io.github.rameshkumark24.bazaarboss.core.auction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.testing.WonLot;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The Reveal's pace against a real game (PRD F5 AC9, AC10; DESIGN §4; Phase 18): each item is shown only once it's
 * saved (DV-8), 400 ms after the last; a tap brings the next now; back brings them all; and Sort follows by itself.
 * The writer is played by the test, through {@link SaveResults} as the launch wires it.
 */
class RevealFlowTest {

    private static final float FRAME = 1 / 60f;

    private final List<Long> commits = new ArrayList<>();
    private final SaveResults saves = new SaveResults();
    private final FakeDisplay display = new FakeDisplay();
    private final Game game = WonLot.unopened((seq, document) -> commits.add(seq));
    private final RevealFlow reveal = new RevealFlow(game);
    private final int lot = game.reveal().current().lotSize();
    private int sorts;

    RevealFlowTest() {
        saves.connect(game, reveal);
        reveal.onAllOut(() -> sorts++);
        reveal.attach(display);
        saved();
    }

    @Test
    void theBagEmptiesItself_anItemEvery400ms_eachShownOnlyOnceSaved() {
        assertEquals(0, display.out());
        frames(0.38f);
        assertEquals(0, commitsSince(), "the full bag is seen first");
        frames(0.05f);
        assertEquals(1, commitsSince());
        assertEquals(0, display.out(), "not before it's on disk (DV-8)");
        frames(1f);
        assertEquals(0, commitsSince(), "while an item saves, the next waits");
        saved();
        assertEquals(1, display.out());
        frames(0.38f);
        assertEquals(0, commitsSince(), "280 ms to fall, then 120 ms");
        frames(0.05f);
        saved();
        assertEquals(2, display.out());
    }

    @Test
    void leftAlone_everyItemComesOut_thenSortOpensByItself_once() {
        for (int i = 0; i < 1_000 && sorts == 0; i++) {
            reveal.frame(FRAME);
            saved();
        }
        assertEquals(1, sorts);
        assertEquals(lot, display.out());
        assertFalse(reveal.active());
        assertTrue(game.reveal().current().allOut());
        frames(5f);
        reveal.hurry();
        assertEquals(1, sorts, "nothing left to do here");
    }

    @Test
    void aTap_bringsTheNextNow_andOneWhileSavingIsRemembered_onlyOnce() {
        reveal.hurry();
        assertEquals(1, commitsSince());
        reveal.hurry();
        reveal.hurry();
        reveal.hurry();
        saved();
        assertEquals(1, display.out());
        assertEquals(1, commitsSince(), "the taps while it saved bring one more, not three");
        saved();
        assertEquals(2, display.out());
        assertEquals(0, commitsSince());
    }

    /** F5 AC10; APP-FLOW §1.7: back reveals everything at once, in one commit, and decides nothing. */
    @Test
    void back_bringsThemAllAtOnce_thenSort() {
        reveal.hurry();
        saved();
        reveal.back();
        assertEquals(1, commitsSince());
        saved();
        assertEquals(lot, display.out());
        assertEquals(0, sorts, "they're seen first");
        reveal.back();
        assertEquals(1, sorts, "and back again hurries on to Sort");
        assertEquals(0, commitsSince());
    }

    @Test
    void backWhileAnItemSaves_isRemembered() {
        reveal.hurry();
        reveal.back();
        saved();
        assertEquals(1, commitsSince());
        saved();
        assertEquals(lot, display.out());
    }

    /** F5, "when it fails": a kill mid-reveal comes back to the rest of the bag, or, with every item out, to Sort. */
    @Test
    void afterARestart_theRestComeOut_andAnEmptyBagIsSorts() {
        reveal.hurry();
        saved();
        RevealFlow again = new RevealFlow(game);
        assertTrue(again.active());
        assertEquals(1, again.shown().items().size());
        assertFalse(new SortFlow(game).active(), "not until every item is out");
        reveal.back();
        saved();
        assertFalse(new RevealFlow(game).active());
        assertTrue(new SortFlow(game).active());
    }

    @Test
    void withNoWonLot_thereIsNothingToShow() {
        reveal.back();
        saved();
        game.reveal().sort(game.turn(), new ArrayList<>());
        RevealFlow none = new RevealFlow(game);
        assertFalse(none.active());
        assertNull(none.shown());
        none.frame(1f);
        none.hurry();
        none.back();
        assertFalse(none.isBusy());
    }

    private void frames(float seconds) {
        for (float t = 0; t < seconds; t += FRAME) {
            reveal.frame(FRAME);
        }
    }

    private int seen;

    /** How many commits came since the last look or save. */
    private int commitsSince() {
        int since = commits.size() - seen;
        seen = commits.size();
        return since;
    }

    private void saved() {
        seen = commits.size();
        saves.committed(commits.get(commits.size() - 1));
    }

    private static final class FakeDisplay implements RevealDisplay {
        RevealStep rendered;

        int out() {
            return rendered.items().size();
        }

        @Override
        public void render(RevealStep step) {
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
