package io.github.rameshkumark24.bazaarboss.core.ui.style;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** DESIGN §4's motion with Android's "Remove animations" on (DV-8): every fade in 100 ms, and nothing moves or grows. */
class MotionTest {

    private static final float[] FADES = {Motion.CARD_IN, Motion.CARD_OUT, Motion.SCREEN_IN, Motion.FACE_CROSSFADE,
        Motion.REVEAL_ITEM};

    @Test
    void withAnimationsOn_everythingTakesItsOwnTime_howeverAndroidScalesIts() {
        for (float scale : new float[] {0.5f, 1, 10}) {
            Motion motion = new Motion(() -> scale);
            assertTrue(motion.moves());
            for (float seconds : FADES) {
                assertEquals(seconds, motion.fade(seconds));
            }
            assertEquals(0.95f, motion.enterScale());
            assertEquals(0.97f, motion.pressedScale());
        }
    }

    @Test
    void withAnimationsOff_everyFadeTakes100ms_andNothingMovesOrGrows() {
        Motion motion = new Motion(() -> 0);
        assertFalse(motion.moves());
        for (float seconds : FADES) {
            assertEquals(0.1f, motion.fade(seconds));
        }
        assertEquals(1, motion.enterScale());
        assertEquals(1, motion.pressedScale());
    }

    @Test
    void theSettingIsAskedEachTime_soItCountsFromTheNextMotionOn() {
        float[] scale = {1};
        Motion motion = new Motion(() -> scale[0]);
        assertEquals(0.25f, motion.fade(Motion.CARD_IN));
        scale[0] = 0;
        assertEquals(0.1f, motion.fade(Motion.CARD_IN));
    }
}
