package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The tag swings when its price moves, comes to rest at its own tilt, and its price is right all along (F23). */
class PriceTagTest {

    private static final float FRAME = 1 / 60f;

    @TempDir
    File folder;

    private FakeGl gl;
    private float animatorScale = 1;
    private PriceTag tag;

    @BeforeEach
    void setUp() throws IOException {
        gl = new FakeGl();
        tag = new PriceTag(FakeGl.styles(folder, new Motion(() -> animatorScale)));
        tag.setCaption("x");
        tag.setAmount(2_920);
        tag.setSize(tag.getPrefWidth(), tag.getPrefHeight());
        tag.validate();
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void itSwingsToBothSides_andRestsAtItsTilt_within1200ms() {
        tag.moveTo(2_885, "x");
        assertEquals("₹2,885", price());
        float least = 0;
        float most = -90;
        float gone = 0;
        int asked = -1;
        while (gl.framesAskedFor() != asked) {
            asked = gl.framesAskedFor();
            tag.act(FRAME);
            gone += FRAME;
            least = Math.min(least, tag.getRotation());
            most = Math.max(most, tag.getRotation());
            assertTrue(gone < 1.2f, "still moving after " + gone);
        }
        assertEquals(PriceTag.TILT, tag.getRotation(), 1e-3);
        assertTrue(most > PriceTag.TILT + 2 && least < PriceTag.TILT - 2, least + " to " + most);
    }

    /** "₹35 down" lifts off it: an effect, which nothing that reads the screen takes for a line of it. */
    @Test
    void whatLiftsOff_isNoPartOfTheScreen() {
        int parts = tag.getChildren().size;
        tag.moveTo(2_885, "x");
        assertEquals(parts, tag.getChildren().size);
    }

    @Test
    void withRemoveAnimationsOn_itHangsStill() {
        animatorScale = 0;
        int asked = gl.framesAskedFor();
        tag.moveTo(2_885, "x");
        tag.act(FRAME);
        assertEquals("₹2,885", price());
        assertEquals(PriceTag.TILT, tag.getRotation());
        assertEquals(asked, gl.framesAskedFor());
    }

    private String price() {
        Actor last = tag.getChildren().peek();
        return ((DfLabel) last).getText().toString();
    }
}
