package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.testing.RecordingPlatform;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The face takes what the player did: it swells as the mood lifts, shakes as it drops, and is soon still (F23). */
class MoodFaceTest {

    private static final float FRAME = 1 / 60f;

    @TempDir
    File folder;

    private FakeGl gl;
    private float animatorScale = 1;
    private MoodFace face;

    @BeforeEach
    void setUp() throws IOException {
        gl = new FakeGl();
        face = new MoodFace(FakeGl.styles(folder, new Motion(() -> animatorScale)), new RecordingPlatform(folder));
        face.setSize(96, 96);
        face.show(7, true, LineId.MOOD_HOPEFUL);
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void aBetterMood_swellsIt_once() {
        face.showAnswer(7, true, LineId.MOOD_PLEASED);
        float[] most = moved();
        assertTrue(most[0] > 1.05f && most[0] < 1.15f, "swelled to " + most[0]);
        assertEquals(0, most[1]);
    }

    @Test
    void aWorseMood_shakesIt_andItNeverGrows() {
        face.showAnswer(7, true, LineId.MOOD_ANNOYED);
        float[] most = moved();
        assertEquals(1, most[0]);
        assertTrue(most[1] > 1 && most[1] <= Motion.FACE_SHAKE, "turned " + most[1]);
    }

    @Test
    void theSameMood_orRemoveAnimationsOn_leavesItStill() {
        face.showAnswer(7, true, LineId.MOOD_HOPEFUL);
        assertEquals(0, moved()[1]);
        animatorScale = 0;
        face.showAnswer(7, true, LineId.MOOD_HURT);
        float[] most = moved();
        assertEquals(1, most[0]);
        assertEquals(0, most[1]);
    }

    /** A second's frames: how big it got and how far it turned. It ends as it was. */
    private float[] moved() {
        float[] most = {1, 0};
        for (float gone = 0; gone < 1; gone += FRAME) {
            face.act(FRAME);
            most[0] = Math.max(most[0], face.getScaleX());
            most[1] = Math.max(most[1], Math.abs(face.getRotation()));
        }
        assertEquals(1, face.getScaleX(), 1e-4);
        assertEquals(0, face.getRotation(), 1e-4);
        return most;
    }
}
