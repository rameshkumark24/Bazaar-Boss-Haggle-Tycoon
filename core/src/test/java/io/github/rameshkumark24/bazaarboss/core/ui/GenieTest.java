package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.rameshkumark24.bazaarboss.core.art.GenieArt;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieMoment;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The genie's figure moves only when it has something new to say, then lets the screen rest (DV-5, DV-8; Phase 30d). */
class GenieTest {

    private static final float FRAME = 1 / 60f;

    @TempDir
    File folder;

    private FakeGl gl;
    private float animatorScale = 1;

    @BeforeEach
    void setUp() {
        gl = new FakeGl();
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    private Genie genie() throws IOException {
        return new Genie(FakeGl.styles(folder, new Motion(() -> animatorScale)), Genie.SIZE);
    }

    @Test
    void itStirs_thenRests_andAsksForNoMoreFrames() throws IOException {
        Genie genie = genie().show(GenieSays.Mood.CHEER);
        float moved = 0;
        for (float gone = 0; gone < Motion.GENIE_STIR + 0.1f; gone += FRAME) {
            genie.act(FRAME);
            moved = Math.max(moved, genie.getChildren().first().getY());
        }
        assertTrue(moved > Motion.GENIE_BOB, "it hopped: " + moved);
        assertFalse(genie.isStirring());
        for (Actor part : genie.getChildren()) {
            assertEquals(0, part.getY(), 0.01f, "back in its place");
        }
        int asked = gl.framesAskedFor();
        for (int i = 0; i < 60; i++) {
            genie.act(FRAME);
        }
        assertEquals(asked, gl.framesAskedFor(), "at rest it costs nothing (DV-5)");
    }

    @Test
    void withRemoveAnimationsOn_itNeverMoves() throws IOException {
        animatorScale = 0;
        Genie genie = genie().show(GenieSays.Mood.WOW);
        assertFalse(genie.isStirring());
        genie.act(FRAME);
        assertEquals(0, genie.getChildren().first().getY());
    }

    @Test
    void hidden_itAsksForNothing() throws IOException {
        Genie genie = genie().show(GenieSays.Mood.HELLO);
        genie.setVisible(false);
        int asked = gl.framesAskedFor();
        genie.act(FRAME);
        assertEquals(asked, gl.framesAskedFor());
    }

    /** What's there to say again isn't news: a corner told the same thing each frame doesn't stir for it. */
    @Test
    void theSameWordsAgain_dontStirIt() throws IOException {
        GenieCorner corner = new GenieCorner(FakeGl.styles(folder), null);
        corner.show(GenieMoment.MORNING.say(0));
        int asked = gl.framesAskedFor();
        corner.show(GenieMoment.MORNING.say(0));
        assertEquals(asked, gl.framesAskedFor());
        corner.show(GenieMoment.EVENING.say(0));
        assertTrue(gl.framesAskedFor() > asked);
    }

    /** On a slow phone the drawings come one by one: nothing of it shows until its body is there. */
    @Test
    void smokeAlone_neverShows() throws IOException {
        Genie genie = genie().show(GenieSays.Mood.CALM);
        assertEquals(1, genie.getChildren().size, "only the smoke so far: no drawing is ever made here");
        assertFalse(genie.getChildren().first().isVisible());
    }

    /** They're one figure: a solid tail under a see-through body looked broken (seen on the emulator, 2027-01-02). */
    @Test
    void theFirstTime_bodyAndSmokeFadeInTogether() throws IOException {
        Genie genie = genie().show(GenieSays.Mood.HELLO);
        genie.arrived(GenieArt.Pose.HELLO, new TextureRegion());
        Actor smoke = genie.getChildren().first();
        Actor body = genie.getChildren().get(1);
        assertTrue(smoke.isVisible());
        assertEquals(0, body.getColor().a);
        for (float gone = 0; gone < Motion.FACE_CROSSFADE + 0.1f; gone += FRAME) {
            assertEquals(body.getColor().a, smoke.getColor().a, 0.001f);
            genie.act(FRAME);
        }
        assertEquals(1, body.getColor().a);
        assertEquals(1, smoke.getColor().a);
    }

    @Test
    void everyMood_hasItsPose() {
        for (GenieSays.Mood mood : GenieSays.Mood.values()) {
            assertNotNull(Genie.poseOf(mood), mood.name());
        }
        assertEquals(GenieArt.Pose.values().length, GenieSays.Mood.values().length, "and no pose is unused");
    }
}
