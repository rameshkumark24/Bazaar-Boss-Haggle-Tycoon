package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Evenings;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The goal's fill slides from where the player last saw it, on whatever screen that was (F23; Phase 30e). */
class GoalBarTest {

    private static final float FRAME = 1 / 60f;

    @TempDir
    File folder;

    private FakeGl gl;
    private float animatorScale = 1;
    private Styles styles;
    private GoalView gift;
    private GoalView full;

    @BeforeEach
    void setUp() throws IOException {
        Content.useVoice(Voice.ENGLISH);
        gl = new FakeGl();
        styles = FakeGl.styles(folder, new Motion(() -> animatorScale));
        gift = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> { }, 42L, 1).stall().current().goal();
        full = Evenings.withTheBarFull(folder, (seq, document) -> { }).day().current().goal();
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void theFirstTime_itIsSimplyThere() {
        GoalBar bar = new GoalBar(styles);
        int asked = gl.framesAskedFor();
        bar.show(gift);
        bar.getChildren().peek().act(FRAME);
        assertEquals(0.2f, bar.filled());
        assertEquals(asked, gl.framesAskedFor());
    }

    @Test
    void whenItGrew_itSlides_forLessThan700ms_andSaysTheTruthAtOnce() {
        new GoalBar(styles).show(gift);
        GoalBar elsewhere = new GoalBar(styles);
        elsewhere.show(full);
        assertEquals(1, elsewhere.filled(), "on another screen, the same goal");
        assertTrue(moves(elsewhere) > 0.5f);
        assertEquals(0, moves(elsewhere), "and then it rests");
        elsewhere.show(full);
        assertEquals(0, moves(elsewhere), "nothing new, nothing slides");
    }

    @Test
    void onTheDaysAccounts_itFillsOnlyAsTheyFirstCome() {
        GoalBar bar = new GoalBar(styles);
        bar.showDay(full, 2_000, true);
        assertTrue(moves(bar) > 0.5f);
        bar.showDay(full, 2_000, false);
        assertEquals(0, moves(bar));
    }

    @Test
    void withRemoveAnimationsOn_itNeverSlides() {
        animatorScale = 0;
        new GoalBar(styles).show(gift);
        GoalBar bar = new GoalBar(styles);
        bar.show(full);
        assertEquals(0, moves(bar));
        assertEquals(1, bar.filled());
    }

    /** How long it goes on asking for frames, in seconds. */
    private float moves(GoalBar bar) {
        float gone = 0;
        while (true) {
            int asked = gl.framesAskedFor();
            bar.act(FRAME);
            if (gl.framesAskedFor() == asked) {
                return gone;
            }
            gone += FRAME;
            assertTrue(gone < 0.7f, "still sliding after " + gone);
        }
    }
}
