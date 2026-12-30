package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import org.junit.jupiter.api.Test;

/** Which screens get the tight layout (DV-2; Phase 23a): heights in dp between the phone's own bars, widths inside 16. */
class ScreenFitTest {

    @Test
    void anOrdinaryPhone_hasRoom_evenAtXl() {
        assertFalse(ScreenFit.tight(914 - 24 - 24, TextSize.XL), "411 x 914, swipe navigation");
        assertFalse(ScreenFit.tight(914 - 24 - 48, TextSize.XL), "and with three buttons");
        assertFalse(ScreenFit.tight(800 - 24 - 48, TextSize.M), "360 x 800");
    }

    @Test
    void aShortPhone_isTight_atMToo() {
        assertTrue(ScreenFit.tight(640 - 24 - 48, TextSize.M), "360 x 640, LowEnd_A9");
        assertTrue(ScreenFit.tight(640 - 24 - 48, TextSize.S));
    }

    @Test
    void largeText_makesAnOrdinaryPhoneTight() {
        assertTrue(ScreenFit.tight(703 - 24 - 48, TextSize.XL), "316 x 703");
        assertTrue(ScreenFit.tight(800 - 24 - 48, TextSize.XL), "360 x 800");
    }

    @Test
    void onlyLargeTextOnANarrowPhone_isNarrow() {
        assertTrue(ScreenFit.narrow(316 - 32, TextSize.XL));
        assertTrue(ScreenFit.narrow(360 - 32, TextSize.XL));
        assertFalse(ScreenFit.narrow(360 - 32, TextSize.M));
        assertFalse(ScreenFit.narrow(411 - 32, TextSize.XL));
    }
}
