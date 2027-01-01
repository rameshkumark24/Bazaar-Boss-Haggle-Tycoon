package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter.Kind;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A window too small to play in (DV-6): the game waits behind the card, and nothing in it goes on meanwhile. */
class SmallWindowTest {

    @TempDir
    File folder;

    private WholeApp app;

    @BeforeEach
    void aPhone() {
        Content.useVoice(Voice.ENGLISH);
        app = new WholeApp(folder);
    }

    @AfterEach
    void afterwards() {
        app.close();
    }

    @Test
    void aHaggle_isPausedUnderIt_andStillPausedAfter() {
        app.holding(Saves.haggle()).launch();
        assertFalse(app.smallWindowUp());
        app.window(true);
        assertTrue(app.smallWindowUp());
        assertTrue(app.flows().haggle.isPaused());
        app.window(false);
        assertFalse(app.smallWindowUp());
        assertEquals(Kind.HAGGLE, app.top());
        app.says(UiLine.PAUSED);
    }

    @Test
    void anAuction_isPausedUnderIt_soNobodyBids() {
        app.holding(Saves.bidding()).launch();
        app.back();
        assertTrue(app.flows().auction.running());
        app.window(true);
        assertFalse(app.flows().auction.running());
        app.window(false);
        app.says(UiLine.PAUSED);
    }

    /** The bag empties itself, an item every 0.4 s: not where nobody can see it. */
    @Test
    void theBagsClockStands_andGoesOnAfter() {
        app.holding(Saves.halfRevealed()).launch();
        int left = app.flows().reveal.shown().left();
        app.window(true);
        app.time(8);
        assertEquals(left, app.flows().reveal.shown().left());
        app.window(false);
        // Each item may wait this long for its drawing, which a busy computer makes slowly.
        app.time(8 + left * Motion.REVEAL_ART_WAIT);
        assertEquals(Kind.SORT, app.top(), "out by itself, and on to Sort");
    }

    /** Dragging the divider makes the window's styles again below 300 dp, card and all. */
    @Test
    void screensMadeAgainMeanwhile_areStillCovered() {
        app.holding(Saves.stall()).launch();
        app.window(true);
        app.rebuild();
        app.window(true);
        assertTrue(app.smallWindowUp());
        app.window(false);
        assertEquals(Kind.STALL, app.top());
    }
}
