package io.github.rameshkumark24.bazaarboss.tools.fonts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** TD-36's "exact distance transform": the fast transform equals brute force, pixel for pixel. */
class DistanceFieldTest {

    @Test
    void theTransformIsExact_againstBruteForce() {
        Random random = new Random(36);
        for (int image = 0; image < 40; image++) {
            int width = 3 + random.nextInt(30);
            int height = 3 + random.nextInt(30);
            boolean[] inside = new boolean[width * height];
            for (int i = 0; i < inside.length; i++) {
                inside[i] = random.nextInt(4) == 0;
            }
            inside[random.nextInt(inside.length)] = true;
            double[] fast = DistanceField.squared(inside, width, height, true);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    assertEquals(bruteForce(inside, width, height, x, y), fast[y * width + x], 1e-6,
                            "image " + image + " at " + x + "," + y);
                }
            }
        }
    }

    @Test
    void theSignedFieldIsNegativeInside_positiveOutside_andHalfAPixelAtTheEdge() {
        int width = 9;
        int height = 9;
        boolean[] inside = new boolean[width * height];
        for (int y = 3; y < 6; y++) {
            for (int x = 3; x < 6; x++) {
                inside[y * width + x] = true;
            }
        }
        double[] field = DistanceField.signed(inside, width, height);
        assertEquals(-0.5, field[3 * width + 3], 1e-9, "an inside pixel at the edge");
        assertEquals(0.5, field[3 * width + 2], 1e-9, "an outside pixel at the edge");
        assertTrue(field[4 * width + 4] < field[3 * width + 3], "deeper inside is more negative");
        assertEquals(2.5, field[4 * width], 1e-9, "three pixels out, less the half pixel");
    }

    @Test
    void samplingInterpolatesBetweenPixelCentres() {
        double[] grid = {0, 10, 20, 30};
        assertEquals(0, DistanceField.sample(grid, 2, 2, 0.5, 0.5), 1e-9);
        assertEquals(5, DistanceField.sample(grid, 2, 2, 1.0, 0.5), 1e-9);
        assertEquals(15, DistanceField.sample(grid, 2, 2, 1.0, 1.0), 1e-9);
        assertEquals(30, DistanceField.sample(grid, 2, 2, 9.0, 9.0), 1e-9, "clamped at the edge");
    }

    private static double bruteForce(boolean[] inside, int width, int height, int x, int y) {
        double best = Double.MAX_VALUE;
        for (int qy = 0; qy < height; qy++) {
            for (int qx = 0; qx < width; qx++) {
                if (inside[qy * width + qx]) {
                    best = Math.min(best, (double) (qx - x) * (qx - x) + (double) (qy - y) * (qy - y));
                }
            }
        }
        return best;
    }
}
