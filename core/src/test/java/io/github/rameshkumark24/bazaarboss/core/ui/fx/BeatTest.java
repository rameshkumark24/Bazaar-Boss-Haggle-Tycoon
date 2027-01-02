package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What every effect runs on: it asks for frames while it runs, and for none once it's over (F23 AC5; DV-5). */
class BeatTest {

    private FakeGl gl;

    @BeforeEach
    void setUp() {
        gl = new FakeGl();
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void itRunsForItsTime_askingForEachFrame_thenForNone() {
        Beat beat = new Beat();
        beat.start(0.1f);
        assertTrue(beat.running());
        assertEquals(0, beat.share());
        for (int i = 0; i < 4; i++) {
            beat.pass(0.03f);
        }
        assertFalse(beat.running());
        assertEquals(1, beat.share());
        assertEquals(0.1f, beat.seconds(), 1e-6, "never past its end");

        int asked = gl.framesAskedFor();
        beat.pass(0.03f);
        assertEquals(asked, gl.framesAskedFor());
    }

    @Test
    void neverStarted_orEnded_itIsOver() {
        Beat beat = new Beat();
        assertFalse(beat.running());
        assertEquals(1, beat.share());
        beat.start(5);
        beat.end();
        assertFalse(beat.running());
        assertEquals(1, beat.share());
    }

    @Test
    void startedAgain_itGoesFromTheStart() {
        Beat beat = new Beat();
        beat.start(1);
        beat.pass(0.9f);
        beat.start(1);
        assertEquals(0, beat.seconds());
        beat.pass(0.5f);
        assertTrue(beat.running());
    }
}
