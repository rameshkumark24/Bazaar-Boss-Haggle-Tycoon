package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * When the price tag sits beside the item's name, and when it moves under it (DESIGN §6: layouts reflow and
 * never break a word; the name keeps one line). The widths are dp, measured on the emulator in Phase 15.
 */
class GoodsRowTest {

    @Test
    void atMText_onAnOrdinaryPhone_theTagSitsBesideTheName() {
        // 411 dp wide, less 16 dp each side: 379. A ₹2,170 tag at M is about 112 dp; "Hurricane lantern" on one
        // line about 116.
        assertTrue(GoodsRow.tagFitsBeside(379, 72, 112, 116));
    }

    @Test
    void atXlText_on316dp_theTagMovesUnder_soNoWordBreaks() {
        // 316 dp less 32: 284. The ₹2,170 tag at XL measured 145 dp, which left "table radio" a 35 dp column.
        assertFalse(GoodsRow.tagFitsBeside(284, 72, 145, 75));
    }

    @Test
    void atXlText_on316dp_aShortTag_stillMovesUnder_soTheNameKeepsOneLine() {
        // A ₹655 tag at XL measured 118 dp: a 62 dp column, which holds "Brass" (52) but not "Brass lamp" (103).
        assertFalse(GoodsRow.tagFitsBeside(284, 72, 118, 103));
    }

    @Test
    void theNameColumn_isWhatTheDrawingTheTagAndTheGapsLeave() {
        // 72 drawing + 12, then 12 + tag + 8: a 300 dp row with a 100 dp tag leaves 96 dp.
        assertTrue(GoodsRow.tagFitsBeside(300, 72, 100, 96));
        assertFalse(GoodsRow.tagFitsBeside(300, 72, 100, 96.5f));
    }
}
