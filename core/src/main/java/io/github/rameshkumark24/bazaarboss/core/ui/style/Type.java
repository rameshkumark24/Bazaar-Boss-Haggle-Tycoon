package io.github.rameshkumark24.bazaarboss.core.ui.style;

/**
 * DESIGN §2.2's type scale: these sizes, in dp at text size M, and nothing else. Line heights are DESIGN's.
 * Tracking (−1% on display and price) isn't applied yet: libGDX lays out by whole advances.
 */
public enum Type {
    /** Secondary facts: "3 left", "Day 3", rival names. */
    CAPTION(Face.ROBOTO_400, 13, 20),
    /** Reasons, mood lines, list captions, dialog text. */
    BODY(Face.ROBOTO_400, 15, 22),
    /** Buttons, list titles, the mood word. */
    LABEL(Face.ROBOTO_500, 15, 20),
    /** Screen titles that aren't speech; dialog titles. */
    TITLE(Face.ROBOTO_500, 20, 26),
    /** What a character says, in curly quotes. */
    DISPLAY(Face.ROZHA_ONE, 26, 29),
    /** Prices on paper tags; amounts on the deal result. Tabular figures. */
    TAG(Face.ROBOTO_500, 26, 30),
    /** The price on the table; your offer. Tabular figures. */
    PRICE(Face.ROBOTO_500, 36, 40),
    /** DESIGN §2.5: an icon is 24 dp, whatever the text size. */
    ICON(Face.ICONS, 24, 24);

    public final Face face;
    public final float sizeDp;
    public final float lineHeightDp;

    Type(Face face, float sizeDp, float lineHeightDp) {
        this.face = face;
        this.sizeDp = sizeDp;
        this.lineHeightDp = lineHeightDp;
    }

    /** Whether the text size step scales it: every style but the icons (DESIGN §2.2, §2.5). */
    public boolean scalesWithTextSize() {
        return this != ICON;
    }
}
