package io.github.rameshkumark24.bazaarboss.core.app;

/**
 * How the game fits its window (EDGE-CASES DV-2, DV-6; Phase 23a). Down to 300 dp wide the screens reflow; narrower,
 * they are laid out for 300 dp and everything scales down evenly. Below 480 dp high, laid out so, or 240 dp wide, where
 * the text would shrink past reading, the game waits behind a card instead ({@link SmallWindow}). No phone's own screen
 * is that small: a pane in split screen is.
 */
final class WindowSize {

    /** The narrowest window the screens are laid out for, in dp. */
    static final float FULL_SCALE_WIDTH = 300;
    /** Below either, the card: the narrowest in the phone's own dp, the lowest in the layout's. */
    static final float MIN_WIDTH = 240;
    static final float MIN_HEIGHT = 480;

    /** Screen pixels per layout dp: the phone's density, or less in a window under 300 dp wide. */
    final float density;
    final boolean tooSmall;

    private WindowSize(float density, boolean tooSmall) {
        this.density = density;
        this.tooSmall = tooSmall;
    }

    /**
     * @param width the window's, in screen pixels
     * @param height the window's, in screen pixels, bars included
     * @param phoneDensity screen pixels per dp
     */
    static WindowSize of(int width, int height, float phoneDensity) {
        float widthDp = width / phoneDensity;
        // Never scaled past the card's own width: the card is drawn at this density too.
        float scale = Math.min(1, Math.max(widthDp, MIN_WIDTH) / FULL_SCALE_WIDTH);
        float density = phoneDensity * scale;
        return new WindowSize(density, widthDp < MIN_WIDTH || height / density < MIN_HEIGHT);
    }
}
