package io.github.rameshkumark24.bazaarboss.core.ui.style;

/**
 * DESIGN §2.2's type scale: these sizes, in dp at text size M, and nothing else. Line heights are
 * DESIGN's. Since Phase 30k everything people say, pay and tap is in Rubik, a rounded face that reads at a glance; painted letters, each on a shade of its colour
 * ({@link Shade}), are only the game's own name.
 */
public enum Type {
    /** Secondary facts: "3 left", "Day 3", rival names. */
    CAPTION(Face.RUBIK_400, 12.5f, 18, Look.PLAIN),
    /** Reasons, mood lines, list captions, dialog text. */
    BODY(Face.RUBIK_400, 14, 20, Look.PLAIN),
    /** Buttons, list titles; on a short screen the mood word. */
    LABEL(Face.RUBIK_700, 14, 20, Look.PLAIN),
    /** An amount or a time in a row: the cash, the day's profit, the auction's clock. */
    AMOUNT(Face.RUBIK_700, 18, 24, Look.FIGURES),
    /** Screen titles, dialog titles and the mood word. */
    TITLE(Face.RUBIK_700, 22, 28, Look.PLAIN),
    /** What a character says, in curly quotes. */
    DISPLAY(Face.RUBIK_400, 22, 28, Look.PLAIN),
    /** Prices on tags; amounts on the deal result. */
    TAG(Face.RUBIK_700, 26, 30, Look.FIGURES),
    /** The price on the table; your offer. */
    PRICE(Face.RUBIK_700, 34, 40, Look.FIGURES),
    /** The same on a short screen, where the genie's words stand beside it (BUILD-PLAN K55). */
    PRICE_SHORT(Face.RUBIK_700, 29, 40, Look.FIGURES),
    /** The game's own name, on its shop sign. */
    SIGN(Face.ROZHA_ONE, 46, 46, Look.PAINTED),
    /** DESIGN §2.5: an icon is 24 dp, whatever the text size. */
    ICON(Face.ICONS, 24, 24, Look.PLAIN);

    /** How a style's letters are drawn. */
    private enum Look {
        PLAIN, FIGURES, PAINTED
    }

    public final Face face;
    public final float sizeDp;
    public final float lineHeightDp;
    /** Whether each letter stands on its shade. */
    public final boolean painted;
    /** Whether every figure takes the same room, so none moves as the amount changes. */
    public final boolean figuresInCells;

    Type(Face face, float sizeDp, float lineHeightDp, Look look) {
        this.face = face;
        this.sizeDp = sizeDp;
        this.lineHeightDp = lineHeightDp;
        this.painted = look == Look.PAINTED;
        this.figuresInCells = look == Look.FIGURES;
    }

    /** Whether the text size step scales it: every style but the icons and the sign (DESIGN §2.2, §2.5). */
    public boolean scalesWithTextSize() {
        return this != ICON && this != SIGN;
    }
}
