package io.github.rameshkumark24.bazaarboss.core.ui;

import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;

/**
 * Whether a screen has room for its ordinary layout (EDGE-CASES DV-2; DESIGN §6; BUILD-PLAN K14, K25, K35; Phase 23a):
 * from its size and the text size alone, never from what it's showing, so nothing jumps in the middle of a haggle.
 */
final class ScreenFit {

    /** What the haggle's top bar, panel, customer, goods and a two-line speech need: this, in dp... */
    static final float ROOMY = 500;
    /** ...and this for the lines of text in them, at M. */
    static final float ROOMY_LINES = 220;
    /** Narrower than this at M text, a price tag doesn't fit beside the item's name. */
    static final float NARROW = 240;

    private ScreenFit() {
    }

    /** Whether to use the tight layout: the same things in less height. The height is between the phone's own bars. */
    static boolean tight(float height, TextSize text) {
        return height < ROOMY + ROOMY_LINES * text.multiplier;
    }

    /** Whether the text is so large for the width that what sits side by side stacks. Inside the side margins. */
    static boolean narrow(float width, TextSize text) {
        return width < NARROW * text.multiplier;
    }
}
