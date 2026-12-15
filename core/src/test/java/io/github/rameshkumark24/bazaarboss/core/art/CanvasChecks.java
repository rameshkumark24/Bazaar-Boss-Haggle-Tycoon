package io.github.rameshkumark24.bazaarboss.core.art;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.Color;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/** What the kits' tests check a canvas with: its pixels against the palette, and two canvases against each other. */
final class CanvasChecks {

    private CanvasChecks() {
    }

    /** Whether this pixel and its four neighbours are one colour; {@code pixel} gets this one's. */
    static boolean solid(Canvas canvas, int x, int y, Color pixel, Color next) {
        canvas.color(x, y, pixel);
        int[][] around = {{x - 1, y}, {x + 1, y}, {x, y - 1}, {x, y + 1}};
        for (int[] at : around) {
            canvas.color(at[0], at[1], next);
            if (next.a < 1 || !near(pixel, next)) {
                return false;
            }
        }
        return true;
    }

    static boolean inPalette(Color pixel, List<Color> palette) {
        for (Color color : palette) {
            if (near(pixel, color)) {
                return true;
            }
        }
        return false;
    }

    static boolean near(Color a, Color b) {
        float e = 0.5f / 255;
        return Math.abs(a.r - b.r) <= e && Math.abs(a.g - b.g) <= e && Math.abs(a.b - b.b) <= e;
    }

    static void assertSame(Color expected, Color actual, String message) {
        assertTrue(near(expected, actual), message + ": " + actual + " is not " + expected);
    }

    static int differing(Canvas a, Canvas b) {
        Color one = new Color();
        Color two = new Color();
        int count = 0;
        for (int y = 0; y < a.height; y++) {
            for (int x = 0; x < a.width; x++) {
                a.color(x, y, one);
                b.color(x, y, two);
                if (!one.equals(two)) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Every colour role in {@code Palette}. */
    static List<Color> palette() throws IllegalAccessException {
        List<Color> colors = new ArrayList<>();
        for (Field field : Palette.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == Color.class) {
                colors.add((Color) field.get(null));
            }
        }
        return colors;
    }
}
