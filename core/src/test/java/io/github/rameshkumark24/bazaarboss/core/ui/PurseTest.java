package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The cash in a top bar, in the larger lettering it has since Phase 30g, where it has the least room. */
class PurseTest {

    /** A small phone at Android's largest display size (EDGE-CASES DV-2). */
    private static final float NARROWEST = 316;
    private static final long RICHEST = 99_99_999;

    private FakeGl gl;

    @BeforeEach
    void setUp() {
        gl = new FakeGl();
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    /** The stall's bar is the fullest: the gear, mute, and the cash at the end. */
    @Test
    void sevenFiguresFitBesideTheStallsTwoButtons_atXlOnASmallPhone() {
        Purse purse = new Purse(FakeGl.realStyles(TextSize.XL));
        purse.show(RICHEST);
        float room = NARROWEST - 2 * Space.SIDE - 2 * Space.S48 - Space.GAP;
        assertTrue(purse.getPrefWidth() <= room, purse.getPrefWidth() + " dp in " + room);
    }
}
