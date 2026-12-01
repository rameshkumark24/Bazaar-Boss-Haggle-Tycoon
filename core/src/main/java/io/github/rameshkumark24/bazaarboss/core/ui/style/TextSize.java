package io.github.rameshkumark24.bazaarboss.core.ui.style;

/** DESIGN §2.2's text size steps, multiplying every size of the type scale. */
public enum TextSize {
    S(0.9f),
    M(1.0f),
    L(1.2f),
    XL(1.4f);

    public final float multiplier;

    TextSize(float multiplier) {
        this.multiplier = multiplier;
    }

    /** The default from Android's font scale: below 0.95 is S, below 1.1 M, below 1.3 L, otherwise XL. */
    public static TextSize forFontScale(float fontScale) {
        if (fontScale < 0.95f) {
            return S;
        }
        if (fontScale < 1.1f) {
            return M;
        }
        return fontScale < 1.3f ? L : XL;
    }
}
