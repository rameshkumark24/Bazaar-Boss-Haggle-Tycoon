package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.g2d.Batch;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.logic.game.TimeOfDay;
import java.util.ArrayDeque;
import java.util.Queue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The light behind every screen (PRD F23; DESIGN §2.4; Phase 30h): each hour's picture is drawn once, off the frame, and
 * fades in over the one before; then nothing is drawn for it again until the hour changes (DV-5). What it looks like
 * takes the emulator, and so does a lost GL context.
 */
class BackdropTest {

    private static final float FRAME = 1 / 60f;

    private final Queue<Runnable> drawing = new ArrayDeque<>();
    private final Queue<Runnable> posted = new ArrayDeque<>();
    private FakeGl gl;
    private Batch batch;
    private float animatorScale = 1;
    private int drawn;
    private Backdrop backdrop;

    @BeforeEach
    void behindAPhonesScreens() {
        gl = new FakeGl();
        batch = FakeGl.batch(() -> drawn++);
        backdrop = new Backdrop(new Motion(() -> animatorScale), drawing::add, posted::add);
        backdrop.setSize(411, 914);
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    @Test
    void itsPicture_isDrawnOnce_offTheFrame_andUntilThenTheWallIsPlain() {
        assertEquals(0, frame(TimeOfDay.MORNING));
        assertEquals(0, frame(TimeOfDay.MORNING));
        assertEquals(1, drawing.size(), "asked for once");
        int asked = gl.framesAskedFor();
        theWorkerDraws();
        assertTrue(gl.framesAskedFor() > asked, "its arrival is drawn");
        assertEquals(1, frame(TimeOfDay.MORNING));
        assertEquals(0, drawing.size());
    }

    @Test
    void theNextHour_fadesInOverTheOneBefore_andThenNothingMoves() {
        lit(TimeOfDay.MORNING);
        assertEquals(1, frame(TimeOfDay.DAY), "the morning's, while noon's is drawn");
        theWorkerDraws();
        assertEquals(2, frame(TimeOfDay.DAY), "one over the other");
        assertEquals(Motion.LIGHT, untilStill(TimeOfDay.DAY), 2 * FRAME);
        assertEquals(1, frame(TimeOfDay.DAY), "the morning's is gone");
        assertEquals(TimeOfDay.DAY, backdrop.showing());

        int asked = gl.framesAskedFor();
        for (int i = 0; i < 100; i++) {
            frame(TimeOfDay.DAY);
        }
        assertEquals(asked, gl.framesAskedFor(), "at rest it asks for no frame");
        assertEquals(0, drawing.size(), "nor for a picture");
    }

    /** The day closed while noon's light was still coming: dusk has its turn once noon's is there. */
    @Test
    void anHourThatChangesMeanwhile_waitsItsTurn() {
        lit(TimeOfDay.MORNING);
        frame(TimeOfDay.DAY);
        frame(TimeOfDay.DUSK);
        assertEquals(1, drawing.size(), "one picture at a time");
        theWorkerDraws();
        frame(TimeOfDay.DUSK);
        assertEquals(0, drawing.size(), "not while the last one fades in");
        untilStill(TimeOfDay.DUSK);
        assertEquals(1, drawing.size());
        theWorkerDraws();
        untilStill(TimeOfDay.DUSK);
        assertEquals(TimeOfDay.DUSK, backdrop.showing());
    }

    /** DV-8: shortened, never gone. */
    @Test
    void withRemoveAnimationsOn_itFadesInATenthOfASecond() {
        lit(TimeOfDay.MORNING);
        animatorScale = 0;
        frame(TimeOfDay.DUSK);
        theWorkerDraws();
        assertEquals(Motion.FADE_REDUCED, untilStill(TimeOfDay.DUSK), 2 * FRAME);
    }

    /** Half of a split screen, or an unfolded phone (DV-6). */
    @Test
    void aScreenOfAnotherSize_hasItsOwnPicture() {
        lit(TimeOfDay.MORNING);
        backdrop.setSize(411, 913);
        frame(TimeOfDay.MORNING);
        assertEquals(0, drawing.size(), "a dp less is in the same pixel of it");
        backdrop.setSize(411, 457);
        frame(TimeOfDay.MORNING);
        assertEquals(1, drawing.size());
    }

    @Test
    void aPictureThatComesAfterTheGameWent_isThrownAway() {
        frame(TimeOfDay.MORNING);
        backdrop.dispose();
        theWorkerDraws();
        assertNull(backdrop.showing());
    }

    /** This hour's light, there and at rest. */
    private void lit(TimeOfDay hour) {
        frame(hour);
        theWorkerDraws();
        untilStill(hour);
        assertEquals(hour, backdrop.showing());
    }

    private void theWorkerDraws() {
        drawing.remove().run();
        posted.remove().run();
    }

    /** One frame, as the game draws it. @return how many pictures were drawn on it */
    private int frame(TimeOfDay hour) {
        drawn = 0;
        backdrop.show(hour);
        backdrop.act(FRAME);
        backdrop.draw(batch, 1);
        return drawn;
    }

    /** Frames, for as long as it asks for them. @return the seconds they took */
    private float untilStill(TimeOfDay hour) {
        float gone = 0;
        int asked;
        do {
            asked = gl.framesAskedFor();
            frame(hour);
            gone += FRAME;
            assertTrue(gone < 3, "it never rests");
        } while (gl.framesAskedFor() != asked);
        return gone;
    }
}
