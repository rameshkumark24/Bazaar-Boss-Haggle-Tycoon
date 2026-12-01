package io.github.rameshkumark24.bazaarboss.core.ui.style;

/**
 * DESIGN §2.2's type scale: these sizes, in dp at text size M, and nothing else. Line heights and tracking
 * are DESIGN's; {@code DfLabel} applies the tracking to the laid-out glyphs.
 */
public enum Type {
    /** Secondary facts: "3 left", "Day 3", rival names. */
    CAPTION(Face.ROBOTO_400, 13, 20, 0),
    /** Reasons, mood lines, list captions, dialog text. */
    BODY(Face.ROBOTO_400, 15, 22, 0),
    /** Buttons, list titles, the mood word. */
    LABEL(Face.ROBOTO_500, 15, 20, 0),
    /** Screen titles that aren't speech; dialog titles. */
    TITLE(Face.ROBOTO_500, 20, 26, 0),
    /** What a character says, in curly quotes. */
    DISPLAY(Face.ROZHA_ONE, 26, 29, -0.01f),
    /** Prices on paper tags; amounts on the deal result. Tabular figures. */
    TAG(Face.ROBOTO_500, 26, 30, 0),
    /** The price on the table; your offer. Tabular figures. */
    PRICE(Face.ROBOTO_500, 36, 40, -0.01f),
    /** DESIGN §2.5: an icon is 24 dp, whatever the text size. */
    ICON(Face.ICONS, 24, 24, 0);

    public final Face face;
    public final float sizeDp;
    public final float lineHeightDp;
    /** Letter spacing as a share of the size: −1% on display and price. */
    public final float tracking;

    Type(Face face, float sizeDp, float lineHeightDp, float tracking) {
        this.face = face;
        this.sizeDp = sizeDp;
        this.lineHeightDp = lineHeightDp;
        this.tracking = tracking;
    }

    /** Whether the text size step scales it: every style but the icons (DESIGN §2.2, §2.5). */
    public boolean scalesWithTextSize() {
        return this != ICON;
    }
}
