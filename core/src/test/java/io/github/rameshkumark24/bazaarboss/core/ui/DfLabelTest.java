package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Shade;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Painted lettering (DESIGN §2.2; Phase 30g), measured in the game's own baked faces. */
class DfLabelTest {

    private static final Type[] AMOUNTS = {Type.AMOUNT, Type.TAG, Type.PRICE, Type.PRICE_SHORT};
    /** Every figure at every place, the narrowest and the widest together. */
    private static final String[] PRICES = {"₹1,111", "₹8,000", "₹2,345", "₹6,789", "₹9,876", "₹5,432", "₹4,747"};

    private FakeGl gl;
    private Styles styles;

    @BeforeEach
    void setUp() {
        gl = new FakeGl();
        styles = FakeGl.realStyles(TextSize.M);
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void aPricesFigures_keepTheirPlaceWhateverTheyAre() {
        for (Type type : AMOUNTS) {
            for (int length = 2; length <= PRICES[0].length(); length++) {
                float there = width(type, PRICES[0].substring(0, length));
                for (String price : PRICES) {
                    assertEquals(there, width(type, price.substring(0, length)), 0.01f,
                            type + ": where the figure after " + price.substring(0, length) + " stands");
                }
            }
        }
        assertNotEquals(width(Type.TITLE, PRICES[0]), width(Type.TITLE, PRICES[1]), 1f,
                "in a title they're set by their own widths, so this measure can tell");
    }

    @Test
    void theCashKeepsItsPlaceToo_upToItsSevenFigures() {
        assertEquals(width(Type.AMOUNT, "₹11,11,111"), width(Type.AMOUNT, "₹80,60,908"), 0.01f);
    }

    @Test
    void itsTextIsWhatWasWritten_figuresInCellsOrNot() {
        DfLabel price = new DfLabel(styles, "₹1,234", Type.PRICE, Palette.TEXT);
        assertEquals("₹1,234", price.getText().toString());
        price.setType(Type.BODY);
        assertEquals("₹1,234", price.getText().toString());
        assertEquals(width(Type.BODY, "₹1,234"), price.oneLineWidth(), 0.01f, "and in Roboto it's Roboto's own figures");
    }

    @Test
    void paintedLettersAreDrawnOnTheirShade_andPlainOnesOnce() {
        assertEquals(1, timesDrawn(Type.BODY, Palette.TEXT));
        assertEquals(1, timesDrawn(Type.DISPLAY, Palette.TEXT), "what a character says is never painted");
        assertTrue(timesDrawn(Type.PRICE, Palette.TEXT) > 1);
        assertTrue(timesDrawn(Type.TITLE, Palette.TEXT) > 1);
        assertEquals(1, timesDrawn(Type.PRICE, Palette.TEXT_DISABLED), "an offer nobody can make has no shade");
    }

    @Test
    void everyColourALetterIsPaintedIn_hasItsShade() {
        for (Color letters : new Color[] {Palette.TEXT, Palette.PROFIT, Palette.LOSS, Palette.SCENE_INK,
            Palette.MARIGOLD_LIGHT}) {
            assertNotEquals(letters, Shade.under(letters));
            assertNotEquals(null, Shade.under(letters));
        }
        assertNull(Shade.under(Palette.TEXT_DISABLED));
    }

    /** A profit that turns into a loss takes its shade with it. */
    @Test
    void itsShadeFollowsItsColour() {
        DfLabel amount = new DfLabel(styles, "₹90", Type.TAG, Palette.TEXT_DISABLED);
        assertEquals(1, timesDrawn(amount));
        amount.setTextColor(Palette.PROFIT);
        assertTrue(timesDrawn(amount) > 1);
    }

    private float width(Type type, String text) {
        return new DfLabel(styles, text, type, Palette.TEXT).oneLineWidth();
    }

    private int timesDrawn(Type type, Color letters) {
        return timesDrawn(new DfLabel(styles, "₹90", type, letters));
    }

    private static int timesDrawn(DfLabel label) {
        int[] draws = new int[1];
        label.setSize(label.getPrefWidth(), label.getPrefHeight());
        label.draw(FakeGl.batch(() -> draws[0]++), 1);
        return draws[0];
    }
}
