package io.github.rameshkumark24.bazaarboss.core.ui.style;

/**
 * DESIGN §2.2's type scale: these sizes, in dp at text size M, and nothing else. Line heights and tracking
 * are DESIGN's; {@code DfLabel} applies the tracking to the laid-out glyphs. Since Phase 30g the titles, the prices and
 * the amounts are in the characters' own face, painted: each letter on a shade of its colour ({@link Shade}).
 */
public enum Type {
    /** Secondary facts: "3 left", "Day 3", rival names. */
    CAPTION(Face.ROBOTO_400, 13, 20, Look.PLAIN),
    /** Reasons, mood lines, list captions, dialog text. */
    BODY(Face.ROBOTO_400, 15, 22, Look.PLAIN),
    /** Buttons, list titles; on a short screen the mood word. */
    LABEL(Face.ROBOTO_500, 15, 20, Look.PLAIN),
    /** An amount or a time in a row: the cash, the day's profit, the auction's clock. */
    AMOUNT(Face.ROZHA_ONE, 22, 26, Look.PAINTED_FIGURES),
    /** Screen titles, dialog titles and the mood word. */
    TITLE(Face.ROZHA_ONE, 24, 26, Look.PAINTED),
    /** What a character says, in curly quotes: never painted, so it reads as easily as it can. */
    DISPLAY(Face.ROZHA_ONE, 26, 29, Look.PLAIN, -0.01f),
    /** Prices on paper tags; amounts on the deal result. */
    TAG(Face.ROZHA_ONE, 30, 30, Look.PAINTED_FIGURES),
    /** The price on the table; your offer. */
    PRICE(Face.ROZHA_ONE, 42, 40, Look.PAINTED_FIGURES),
    /** The same on a short screen, where the genie's words stand beside it (BUILD-PLAN K55). */
    PRICE_SHORT(Face.ROZHA_ONE, 36, 40, Look.PAINTED_FIGURES),
    /** The game's own name, on its shop sign. */
    SIGN(Face.ROZHA_ONE, 46, 46, Look.PAINTED),
    /** DESIGN §2.5: an icon is 24 dp, whatever the text size. */
    ICON(Face.ICONS, 24, 24, Look.PLAIN);

    /** How a style's letters are drawn. */
    private enum Look {
        PLAIN, PAINTED, PAINTED_FIGURES
    }

    public final Face face;
    public final float sizeDp;
    public final float lineHeightDp;
    /** Letter spacing as a share of the size: −1% on what a character says. */
    public final float tracking;
    /** Whether each letter stands on its shade. */
    public final boolean painted;
    /** Whether every figure takes the same room, so none moves as the amount changes. Roboto's do already. */
    public final boolean figuresInCells;

    Type(Face face, float sizeDp, float lineHeightDp, Look look) {
        this(face, sizeDp, lineHeightDp, look, 0);
    }

    Type(Face face, float sizeDp, float lineHeightDp, Look look, float tracking) {
        this.face = face;
        this.sizeDp = sizeDp;
        this.lineHeightDp = lineHeightDp;
        this.tracking = tracking;
        this.painted = look != Look.PLAIN;
        this.figuresInCells = look == Look.PAINTED_FIGURES;
    }

    /** Whether the text size step scales it: every style but the icons and the sign (DESIGN §2.2, §2.5). */
    public boolean scalesWithTextSize() {
        return this != ICON && this != SIGN;
    }
}
