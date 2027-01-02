package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The petals: gone within 3 s, never in a finger's way, and none with "Remove animations" on (F23 AC3, AC4, AC6). */
class PetalsTest {

    @TempDir
    File folder;

    private FakeGl gl;
    private float animatorScale = 1;
    private Petals petals;

    @BeforeEach
    void setUp() throws IOException {
        gl = new FakeGl();
        petals = new Petals(FakeGl.styles(folder, new Motion(() -> animatorScale)));
        petals.setSize(360, 800);
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void theyFall_forLessThan3Seconds_thenAskForNothing() {
        petals.fall(Petals.MANY);
        int[] drawn = {0};
        float gone = 0;
        while (petals.falling()) {
            petals.draw(FakeGl.batch(() -> drawn[0]++), 1);
            petals.act(0.05f);
            gone += 0.05f;
            assertTrue(gone <= 3, "still falling after " + gone);
        }
        assertTrue(drawn[0] > Petals.MANY, "they were drawn: " + drawn[0]);
        drawn[0] = 0;
        int asked = gl.framesAskedFor();
        petals.act(0.05f);
        petals.draw(FakeGl.batch(() -> drawn[0]++), 1);
        assertEquals(0, drawn[0]);
        assertEquals(asked, gl.framesAskedFor());
    }

    @Test
    void aFingerNeverMeetsThem() {
        petals.fall(Petals.SOME);
        assertEquals(Touchable.disabled, petals.getTouchable());
    }

    @Test
    void noneFall_withRemoveAnimationsOn_orWhenNoneAreDue_orOnceStopped() {
        petals.fall(0);
        assertFalse(petals.falling());
        petals.fall(Petals.SOME);
        petals.stop();
        assertFalse(petals.falling());
        animatorScale = 0;
        petals.fall(Petals.MANY);
        assertFalse(petals.falling());
    }
}
