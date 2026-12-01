package io.github.rameshkumark24.bazaarboss.core.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The shapes' edges and the shadow's blur, on the float canvas: no GL or natives needed. */
class CanvasTest {

    @Test
    void anEdgeIsOnePixelWide() {
        Canvas canvas = new Canvas(40, 8).fillWhite(Shapes.roundRect(0, 0, 20.5f, 8, 0), 1);
        assertEquals(1, canvas.alpha(19, 4), 1e-6);
        assertEquals(0.5f, canvas.alpha(20, 4), 1e-6);
        assertEquals(0, canvas.alpha(21, 4), 1e-6);
    }

    @Test
    void aCircleCoversItsArea() {
        Canvas canvas = new Canvas(64, 64).fillWhite(Shapes.circle(32, 32, 20), 1);
        assertEquals(Math.PI * 20 * 20, total(canvas), Math.PI * 400 * 0.005);
    }

    @Test
    void unitsScaleTheShapeNotTheEdge() {
        Canvas canvas = new Canvas(64, 64).units(2).fillWhite(Shapes.roundRect(0, 0, 10.25f, 32, 0), 1);
        assertEquals(1, canvas.alpha(19, 10), 1e-6);
        assertEquals(0.5f, canvas.alpha(20, 10), 1e-6);
        assertEquals(0, canvas.alpha(21, 10), 1e-6);
    }

    @Test
    void paintingGoesOverWhatsThere() {
        Canvas canvas = new Canvas(4, 4);
        canvas.fillWhite(Shapes.roundRect(0, 0, 4, 4, 0), 0.5f);
        canvas.fillWhite(Shapes.roundRect(0, 0, 4, 4, 0), 0.5f);
        assertEquals(0.75f, canvas.alpha(1, 1), 1e-6);
    }

    @Test
    void aHoleIsClear() {
        Shape holed = Shapes.minus(Shapes.roundRect(0, 0, 40, 40, 0), Shapes.circle(20, 20, 6));
        Canvas canvas = new Canvas(40, 40).fillWhite(holed, 1);
        assertEquals(0, canvas.alpha(20, 20), 1e-6);
        assertEquals(1, canvas.alpha(3, 3), 1e-6);
    }

    @Test
    void aPolygonIsFilledInsideOnly() {
        Canvas canvas = new Canvas(40, 40).fillWhite(Shapes.polygon(4, 4, 36, 4, 4, 36), 1);
        assertEquals(1, canvas.alpha(8, 8), 1e-6);
        assertEquals(0, canvas.alpha(32, 32), 1e-6);
    }

    @Test
    void theBlurKeepsTheWeightAndSpreadsIt() {
        Canvas canvas = new Canvas(120, 120).fillWhite(Shapes.roundRect(40, 40, 80, 80, 0), 1);
        double before = total(canvas);
        canvas.blur(6);
        assertEquals(before, total(canvas), before * 0.001);
        assertTrue(canvas.alpha(60, 60) > 0.99f, "the middle of a big shape stays solid");
        assertTrue(canvas.alpha(36, 60) > 0.05f, "the blur reaches past the edge");
        assertTrue(canvas.alpha(2, 2) < 1e-4f, "and fades out within three sigmas");
    }

    /** The shadow's sigma is 12 dp: 12 px at density 1, up to 54 px at density 4.5. */
    @Test
    void theThreeBoxesMatchTheSigma() {
        for (float sigma : new float[] {12, 21, 31.5f, 54}) {
            double variance = 0;
            for (int box : Canvas.boxes(sigma)) {
                assertEquals(1, box % 2, "a box is odd, so it has a middle");
                variance += (box * (double) box - 1) / 12;
            }
            assertEquals(sigma * sigma, variance, sigma * sigma * 0.05, "sigma " + sigma);
        }
    }

    private static double total(Canvas canvas) {
        double sum = 0;
        for (int y = 0; y < canvas.height; y++) {
            for (int x = 0; x < canvas.width; x++) {
                sum += canvas.alpha(x, y);
            }
        }
        return sum;
    }
}
