package io.github.rameshkumark24.bazaarboss.core.ui.style;

/**
 * DESIGN §2.1's spacing scale, in dp: these values and nothing else for any margin, padding or gap. The named
 * ones are its rules; between groups is at least twice the gap inside one.
 */
public final class Space {

    public static final float S4 = 4;
    public static final float S8 = 8;
    public static final float S12 = 12;
    public static final float S16 = 16;
    public static final float S24 = 24;
    public static final float S32 = 32;
    public static final float S48 = 48;

    /** The screen's side margin. */
    public static final float SIDE = S16;
    /** The widest a screen's text and controls go (DESIGN §2.6); on a wider screen they stay in the middle. */
    public static final float COLUMN = 480;
    /** Inside a group: a label and its value, stacked buttons. */
    public static final float INSIDE = S8;
    /** Between groups. */
    public static final float BETWEEN = S24;
    /** Inside a panel. */
    public static final float PANEL = S16;
    /** Inside a modal card. */
    public static final float MODAL = S24;
    /** A list row's top and bottom. */
    public static final float ROW = S12;
    /** An icon to its label, and between two tap targets. */
    public static final float GAP = S8;

    private Space() {
    }

    /** What's added to each side margin on a screen this wide, so what's inside them is a {@link #COLUMN} at most. */
    public static float beside(float width) {
        return Math.max(0, (width - 2 * SIDE - COLUMN) / 2);
    }
}
