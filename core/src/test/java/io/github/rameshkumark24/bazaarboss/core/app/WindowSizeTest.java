package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** How the game fits its window (DV-2, DV-6): it reflows to 300 dp, scales down below that, and then says so. */
class WindowSizeTest {

    private static final float HAIR = 0.001f;

    /** The sizes the game is played at: the emulators' and the owner's phone, and "Display size: Largest" on them. */
    @Test
    void aWholePhone_isFullScale_howeverLargeItsDisplaySize() {
        assertFullScale(1080, 2400, 2.625f);
        assertFullScale(1080, 2400, 3.4125f);
        assertFullScale(720, 1280, 2);
        assertFullScale(720, 1280, 2.28f);
        assertFullScale(1080, 1700, 3.4125f);
        assertFullScale(300, 480, 1);
        assertFullScale(1600, 2560, 2);
    }

    @Test
    void under300DpWide_everythingScalesDownEvenly_andStaysPlayable() {
        WindowSize window = WindowSize.of(270, 600, 1);
        assertEquals(0.9f, window.density, HAIR, "laid out for 300 dp");
        assertFalse(window.tooSmall);
        // A lower window counts in the layout's own dp: scaled down, more of it fits.
        assertFalse(WindowSize.of(270, 433, 1).tooSmall);
        assertTrue(WindowSize.of(270, 431, 1).tooSmall);
    }

    @Test
    void halfOfASplitScreen_isTooSmall_andTwoThirdsIsNot() {
        assertTrue(WindowSize.of(1080, 1170, 2.625f).tooSmall);
        assertFalse(WindowSize.of(1080, 1600, 2.625f).tooSmall);
        assertTrue(WindowSize.of(300, 479, 1).tooSmall);
    }

    /** Past 240 dp the text would shrink too far to read, and the card itself stops shrinking there. */
    @Test
    void under240DpWide_itIsTooSmall_howeverHigh() {
        assertFalse(WindowSize.of(240, 900, 1).tooSmall);
        assertTrue(WindowSize.of(239, 900, 1).tooSmall);
        assertEquals(0.8f, WindowSize.of(120, 900, 1).density, HAIR);
    }

    private static void assertFullScale(int width, int height, float phoneDensity) {
        WindowSize window = WindowSize.of(width, height, phoneDensity);
        assertEquals(phoneDensity, window.density, width + " x " + height);
        assertFalse(window.tooSmall, width + " x " + height);
    }
}
