package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Lip;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A button's pressed look ends by itself, with frames drawn on demand (BUILD-PLAN K24). libGDX's own button asks
 * for the next frame only once it has drawn, so a look that ended meanwhile was asked about too late, and stayed.
 */
class GameButtonTest {

    /** Longer than libGDX keeps a quick tap's look, 0.1 s. */
    private static final long PAST_THE_LOOK_MS = 130;

    @TempDir
    File folder;

    private FakeGl gl;
    private Styles styles;
    private float animatorScale = 1;
    private GameButton button;
    private int taps;
    private boolean slowDraw;
    private Batch batch;

    @BeforeEach
    void aButtonOnAStage() throws IOException {
        gl = new FakeGl();
        batch = FakeGl.batch(() -> {
            if (slowDraw) {
                slowDraw = false;
                sleep(PAST_THE_LOOK_MS);
            }
        });
        styles = FakeGl.styles(folder, new Motion(() -> animatorScale));
        button = GameButton.labelled(styles, GameButton.Kind.PRIMARY, "x").onTap(() -> taps++);
        button.setSize(100, 52);
        new Stage(new ScreenViewport(), batch).addActor(button);
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    @Test
    void aLookThatEndsWhileItsDrawn_getsTheFrameThatClearsIt() {
        quickTap();
        assertEquals(1, taps);
        slowDraw = true;
        button.draw(batch, 1);
        assertFalse(slowDraw, "something was drawn, so the look ended meanwhile");
        assertTrue(gl.framesAskedFor() > 0, "it was drawn pressed, so it needs one more frame");

        int asked = gl.framesAskedFor();
        button.draw(batch, 1);
        assertFalse(button.isPressed());
        assertEquals(asked, gl.framesAskedFor(), "and nothing's asked for once it's drawn as it is");
    }

    /** The look libGDX's own button already asked about in time: it still has its frames. */
    @Test
    void aLookThatOutlivesItsDraw_getsTheNextFrame() {
        quickTap();
        button.draw(batch, 1);
        assertTrue(button.isPressed());
        assertTrue(gl.framesAskedFor() > 0);
    }

    @Test
    void underTheFinger_itAsksForNothing_itsLiftingDrawsTheNextFrame() {
        fire(InputEvent.Type.touchDown);
        button.draw(batch, 1);
        assertTrue(button.isPressed());
        assertEquals(0, gl.framesAskedFor());
    }

    @Test
    void busyOrDisabled_itShowsNoPress_andTakesNoTap() {
        button.setBusy(true, false);
        quickTap();
        assertFalse(button.isPressed());
        button.setBusy(false, false);
        button.setDisabled(true);
        quickTap();
        assertFalse(button.isPressed());
        assertEquals(0, taps);
    }

    /** DESIGN §2.4, "The lip" (Phase 30h): its face and its label go down together, and the button keeps its size. */
    @Test
    void underTheFinger_itsLabelGoesDownWithItsFace() {
        float standing = labelAt();
        fire(InputEvent.Type.touchDown);
        assertEquals(standing - Lip.HIGH, labelAt());
        assertEquals(1, button.getScaleX(), "a face goes down; it doesn't shrink");
        fire(InputEvent.Type.touchUp);
        sleep(PAST_THE_LOOK_MS);
        assertEquals(standing, labelAt(), "and up again, though libGDX counts a tapped button as checked");

        animatorScale = 0;
        fire(InputEvent.Type.touchDown);
        assertEquals(standing, labelAt(), "with Remove animations it stays up, in its pressed colour");
    }

    /** It lies there without its lip, its label where it was. */
    @Test
    void disabled_itsLabelStaysWhereItWas() {
        float standing = labelAt();
        button.setDisabled(true);
        assertEquals(standing, labelAt());
    }

    @Test
    void theLipIsInsideTheButton_whichIsAsHighAsEver() throws IOException {
        float[] heights = {52, 48, 48, 48};
        for (GameButton.Kind kind : GameButton.Kind.values()) {
            GameButton each = kind == GameButton.Kind.ICON ? GameButton.icon(styles, 'x', "x")
                    : GameButton.labelled(styles, kind, "x");
            assertEquals(heights[kind.ordinal()], each.getPrefHeight(), kind.name());
        }
    }

    /** Where the label is as the button draws it. */
    private float labelAt() {
        float[] at = {0};
        button.draw(FakeGl.batch(() -> at[0] = button.getChildren().first().getY()), 1);
        return at[0];
    }

    private void quickTap() {
        fire(InputEvent.Type.touchDown);
        fire(InputEvent.Type.touchUp);
    }

    private void fire(InputEvent.Type type) {
        InputEvent event = new InputEvent();
        event.setType(type);
        event.setTouchFocus(false);
        event.setStageX(10);
        event.setStageY(10);
        button.fire(event);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
