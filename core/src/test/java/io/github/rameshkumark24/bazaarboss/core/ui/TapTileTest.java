package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Lip;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A tile on its lip (DESIGN §2.4; Phase 30h): only one that a tap does something to, and it goes down under a finger. */
class TapTileTest {

    private static final float Y = 40;

    @TempDir
    File folder;

    private FakeGl gl;
    private float animatorScale = 1;
    private Styles styles;
    private TapTile tile;
    private TapListener tap;
    /** Where the tile was each time something of it was drawn, and how many things that was. */
    private float drawnAt;
    private int drawn;
    private Batch batch;

    @BeforeEach
    void aTileOnTheCounter() throws IOException {
        gl = new FakeGl();
        styles = FakeGl.styles(folder, new Motion(() -> animatorScale));
        batch = FakeGl.batch(() -> {
            drawnAt = tile.getY();
            drawn++;
        });
        tile = new TapTile(styles, Palette.SURFACE_TONAL, Palette.SURFACE_TONAL_PRESSED) {
        };
        tile.setBounds(0, Y, 150, 72);
        tap = new TapListener(() -> { });
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    @Test
    void withoutATap_itLiesFlat_andTakesNone() {
        assertFalse(tile.isTouchable());
        draw();
        assertEquals(1, drawn, "its face, and no lip");
        assertEquals(Y, drawnAt);
    }

    @Test
    void underTheFinger_allOfItGoesDownOntoItsFoot_andStaysWhereItIs() {
        tile.taps(tap);
        assertTrue(tile.isTouchable());
        draw();
        assertEquals(2, drawn, "its foot, and its face over it");
        press();
        draw();
        assertEquals(1, drawn, "the face hides the foot");
        assertEquals(Y - Lip.HIGH, drawnAt);
        assertEquals(Y, tile.getY(), "only its drawing went down: a tap lands where it did");
    }

    /** DV-8: nothing moves, and the pressed colour still shows. */
    @Test
    void withRemoveAnimationsOn_itStaysUp() {
        tile.taps(tap);
        animatorScale = 0;
        press();
        draw();
        assertEquals(2, drawn);
        assertEquals(Y, drawnAt);
    }

    @Test
    void theChosenOne_hasABorderToo() {
        tile.taps(tap);
        tile.choose(true);
        draw();
        assertEquals(3, drawn);
    }

    private void press() {
        InputEvent event = new InputEvent();
        event.setListenerActor(tile);
        tap.touchDown(event, 10, 10, 0, 0);
    }

    private void draw() {
        drawn = 0;
        tile.draw(batch, 1);
    }
}
