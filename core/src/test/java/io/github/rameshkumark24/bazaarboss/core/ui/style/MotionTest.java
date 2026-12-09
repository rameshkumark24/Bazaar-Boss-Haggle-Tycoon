package io.github.rameshkumark24.bazaarboss.core.ui.style;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** The face's crossfade (DESIGN §4; DV-8): 150 ms, or 100 ms with "Remove animations" on, never gone. */
class MotionTest {

    @Test
    void theFaceCrossfades_in150ms_or100msWithAnimationsOff() {
        assertEquals(0.15f, Motion.faceCrossfade(1), 1e-6);
        assertEquals(0.15f, Motion.faceCrossfade(0.5f), 1e-6);
        assertEquals(0.15f, Motion.faceCrossfade(10), 1e-6);
        assertEquals(0.1f, Motion.faceCrossfade(0), 1e-6);
    }
}
