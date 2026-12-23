package io.github.rameshkumark24.bazaarboss.core.ui.style;

/**
 * DESIGN §2.2's text size steps, multiplying every size of the type scale. Saved by its fixed id, never by a lowercased
 * name (DV-1).
 */
public enum TextSize {
    S("s", 0.9f),
    M("m", 1.0f),
    L("l", 1.2f),
    XL("xl", 1.4f);

    public final String id;
    public final float multiplier;

    TextSize(String id, float multiplier) {
        this.id = id;
        this.multiplier = multiplier;
    }

    /** The step with this id, or null if there's none. */
    public static TextSize fromId(String id) {
        for (TextSize size : values()) {
            if (size.id.equals(id)) {
                return size;
            }
        }
        return null;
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
