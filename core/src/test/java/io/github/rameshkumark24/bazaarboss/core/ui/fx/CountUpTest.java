package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** An amount that counts says the truth from its first frame, and gets there in 0.6 s (F23 AC4, AC6, AC7). */
class CountUpTest {

    private static final float FRAME = 1 / 60f;

    @TempDir
    File folder;

    private FakeGl gl;
    private float animatorScale = 1;
    private CountUp cash;

    @BeforeEach
    void setUp() throws IOException {
        gl = new FakeGl();
        cash = new CountUp(FakeGl.styles(folder, new Motion(() -> animatorScale)), Type.LABEL, Palette.TEXT, Align.right);
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void itPassesEveryAmountInOrder_andEndsOnTheTrueOne_within600ms() {
        cash.count(1_000, 1_500, amount -> "x" + amount, 0);
        assertEquals("x1000", cash.showing());
        long last = 1_000;
        float gone = 0;
        while (cash.counting()) {
            long now = Long.parseLong(cash.showing().toString().substring(1));
            assertTrue(now >= last && now <= 1_500, last + " then " + now);
            last = now;
            cash.act(FRAME);
            gone += FRAME;
            assertTrue(gone < 0.65f, "still counting after " + gone);
        }
        assertEquals("x1500", cash.showing());
    }

    /** Whatever reads the screen, a test or one day a screen reader, never meets a number on its way. */
    @Test
    void itsLabelSaysTheFinalAmount_fromTheFirstFrame() {
        cash.count(1_000, 400, amount -> "x" + amount, 0.2f);
        cash.act(FRAME);
        assertEquals("x400", ((DfLabel) cash.getChildren().first()).getText().toString());
        assertEquals(1, cash.getChildren().size, "what it passes is drawn, and is no part of the screen");
    }

    @Test
    void itTakesTheRoomOfTheWider_soNothingIsDrawnOver() {
        cash.show(100_000, amount -> "x" + amount);
        float wide = cash.getPrefWidth();
        cash.show(9, amount -> "x" + amount);
        float narrow = cash.getPrefWidth();
        cash.count(100_000, 9, amount -> "x" + amount, 0);
        assertEquals(wide, cash.getPrefWidth());
        while (cash.counting()) {
            cash.act(FRAME);
        }
        assertEquals(narrow, cash.getPrefWidth());
    }

    @Test
    void withRemoveAnimationsOn_orNothingChanged_itIsSimplyThere() {
        animatorScale = 0;
        cash.count(1_000, 1_500, amount -> "x" + amount, 0);
        assertFalse(cash.counting());
        assertEquals("x1500", cash.showing());

        animatorScale = 1;
        cash.count(1_500, 1_500, amount -> "x" + amount, 0);
        assertFalse(cash.counting());
    }
}
