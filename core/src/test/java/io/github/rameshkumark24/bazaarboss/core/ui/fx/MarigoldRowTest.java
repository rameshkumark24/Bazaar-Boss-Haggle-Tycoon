package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A deal's marigolds: its words are there from the first frame, and its flowers soon open, or are open already. */
class MarigoldRowTest {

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

    private MarigoldRow row(int earned) throws IOException {
        return new MarigoldRow(FakeGl.styles(folder, new Motion(() -> animatorScale)), earned, 3, "x");
    }

    @Test
    void threeOpenInLessThanTwoSeconds_thenTheRowRests() throws IOException {
        MarigoldRow row = row(3);
        float gone = 0;
        int asked = -1;
        while (gl.framesAskedFor() != asked) {
            asked = gl.framesAskedFor();
            row.act(FRAME);
            gone += FRAME;
            assertTrue(gone < 2, "still opening after " + gone);
        }
        assertTrue(gone > 0.5f, "they did open one after another: " + gone);
    }

    @Test
    void noneEarned_orRemoveAnimationsOn_nothingMoves() throws IOException {
        int before = gl.framesAskedFor();
        row(0).act(FRAME);
        animatorScale = 0;
        row(3).act(FRAME);
        assertEquals(before, gl.framesAskedFor());
    }

    @Test
    void itsWordsAreTheOnlyWords() throws IOException {
        int labels = 0;
        for (Actor child : row(2).getChildren()) {
            labels += child instanceof DfLabel ? 1 : 0;
        }
        assertEquals(1, labels);
    }
}
