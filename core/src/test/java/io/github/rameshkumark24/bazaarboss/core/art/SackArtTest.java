package io.github.rameshkumark24.bazaarboss.core.art;

import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.differing;
import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.inPalette;
import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.palette;
import static io.github.rameshkumark24.bazaarboss.core.art.CanvasChecks.solid;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.badlogic.gdx.graphics.Color;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The gunny bag (DESIGN §4; Phase 18): full, half and empty, each its own, in the palette's colours, by what's left. */
class SackArtTest {

    /** One grid unit per pixel. */
    private static final int PIXELS = 120;
    private static final String[] KITS = {SackArt.FULL, SackArt.HALF, SackArt.EMPTY};

    @Test
    void theBag_isFull_thenHalf_thenEmpty() {
        assertEquals(SackArt.FULL, SackArt.kit(3, 3));
        assertEquals(SackArt.FULL, SackArt.kit(2, 3));
        assertEquals(SackArt.HALF, SackArt.kit(1, 3));
        assertEquals(SackArt.EMPTY, SackArt.kit(0, 3));
        assertEquals(SackArt.FULL, SackArt.kit(1, 1));
        assertEquals(SackArt.HALF, SackArt.kit(2, 4));
    }

    @Test
    void eachBag_isItsOwn_theSameEveryTime_andNoItemUsesItsKit() {
        for (int a = 0; a < KITS.length; a++) {
            assertEquals(0, differing(ItemKit.draw(KITS[a], PIXELS), ItemKit.draw(KITS[a], PIXELS)));
            assertFalse(ItemKit.knows(KITS[a]), "content may not name it");
            for (int b = a + 1; b < KITS.length; b++) {
                assertTrue(differing(ItemKit.draw(KITS[a], PIXELS), ItemKit.draw(KITS[b], PIXELS)) > 1_000);
            }
        }
    }

    @Test
    void everySolidPixel_isAPaletteColour() throws IllegalAccessException {
        List<Color> palette = palette();
        Color pixel = new Color();
        Color next = new Color();
        for (String kit : KITS) {
            Canvas drawn = ItemKit.draw(kit, PIXELS);
            int checked = 0;
            for (int y = 1; y < PIXELS - 1; y++) {
                for (int x = 1; x < PIXELS - 1; x++) {
                    if (drawn.alpha(x, y) < 1 || !solid(drawn, x, y, pixel, next)) {
                        continue;
                    }
                    checked++;
                    if (!inPalette(pixel, palette)) {
                        fail(kit + " at " + x + "," + y + ": " + pixel);
                    }
                }
            }
            assertTrue(checked > 500, kit + " is mostly solid colour");
        }
    }
}
