package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.nio.ByteBuffer;

/**
 * Where the game's shapes are drawn, at the screen's own pixel size so nothing is scaled afterwards (DESIGN
 * §2.4, §8; TRD TD-19). A pixel's coverage is 0.5 minus the signed distance from its centre to the shape's
 * edge, in pixels, clamped to 0–1: a one-pixel ramp on every edge, straight or curved. It holds premultiplied
 * floats, so painting is "over" and blurring is a plain average, and copies into a Pixmap at the end.
 */
public final class Canvas {

    /** A colour for each pixel from where it is: for light on a wall, which has no edge to be a {@link Shape}'s. */
    public interface Paint {
        /** The colour this share of the way across and down, 0 to 1 from the top left: red, green and blue. */
        void at(float across, float down, float[] out);
    }

    public final int width;
    public final int height;
    private final float[] red;
    private final float[] green;
    private final float[] blue;
    private final float[] alpha;
    private float pixelsPerUnit = 1;

    public Canvas(int width, int height) {
        Check.arg(width > 0 && height > 0, "an empty canvas: " + width + " × " + height);
        this.width = width;
        this.height = height;
        red = new float[width * height];
        green = new float[width * height];
        blue = new float[width * height];
        alpha = new float[width * height];
    }

    /** Shapes from here on are measured in units of this many pixels: dp at the screen's density, say. */
    public Canvas units(float pixels) {
        Check.arg(pixels > 0, "a unit needs some pixels");
        this.pixelsPerUnit = pixels;
        return this;
    }

    /** Every pixel opaque, in its own colour: nothing of what was there is left. */
    public Canvas paint(Paint paint) {
        float[] color = new float[3];
        for (int y = 0, i = 0; y < height; y++) {
            for (int x = 0; x < width; x++, i++) {
                paint.at((x + 0.5f) / width, (y + 0.5f) / height, color);
                red[i] = color[0];
                green[i] = color[1];
                blue[i] = color[2];
                alpha[i] = 1;
            }
        }
        return this;
    }

    /** Paints the shape over what's there. */
    public Canvas fill(Shape shape, Color color) {
        return fill(shape, color.r, color.g, color.b, color.a);
    }

    /** Paints the shape over what's there, in white at this opacity: for a texture that's tinted to its role. */
    public Canvas fillWhite(Shape shape, float opacity) {
        return fill(shape, 1, 1, 1, opacity);
    }

    /**
     * Blurs every channel with a Gaussian of this sigma, in units: three box blurs one way, then three the
     * other, as SVG does. Outside the canvas counts as clear, so leave a margin of three sigmas.
     */
    public Canvas blur(float sigma) {
        float sigmaPixels = sigma * pixelsPerUnit;
        if (sigmaPixels < 0.5f) {
            return this;
        }
        int[] boxes = boxes(sigmaPixels);
        float[] line = new float[Math.max(width, height)];
        for (float[] channel : new float[][] {red, green, blue, alpha}) {
            for (int box : boxes) {
                for (int y = 0; y < height; y++) {
                    boxBlur(channel, y * width, 1, width, box, line);
                }
                for (int x = 0; x < width; x++) {
                    boxBlur(channel, x, width, height, box, line);
                }
            }
        }
        return this;
    }

    /**
     * {@link #blur}, for a canvas whose every pixel is this one colour at some opacity, as a shadow is: only the
     * opacity is blurred, then the colour is put back, a quarter of the work.
     */
    public Canvas blurAlpha(float sigma, Color color) {
        float sigmaPixels = sigma * pixelsPerUnit;
        if (sigmaPixels >= 0.5f) {
            int[] boxes = boxes(sigmaPixels);
            float[] line = new float[Math.max(width, height)];
            for (int box : boxes) {
                for (int y = 0; y < height; y++) {
                    boxBlur(alpha, y * width, 1, width, box, line);
                }
                for (int x = 0; x < width; x++) {
                    boxBlur(alpha, x, width, height, box, line);
                }
            }
        }
        for (int i = 0; i < alpha.length; i++) {
            red[i] = color.r * alpha[i];
            green[i] = color.g * alpha[i];
            blue[i] = color.b * alpha[i];
        }
        return this;
    }

    /** This pixel's opacity, 0–1. */
    public float alpha(int x, int y) {
        return alpha[y * width + x];
    }

    /** This pixel's colour, with its opacity taken out again. */
    public Color color(int x, int y, Color out) {
        int i = y * width + x;
        float a = alpha[i];
        return a <= 0 ? out.set(0, 0, 0, 0) : out.set(red[i] / a, green[i] / a, blue[i] / a, a);
    }

    /**
     * A new RGBA8888 Pixmap with straight alpha, which the batch's blending expects. The caller disposes it. The
     * bytes go in with one bulk put: a put per byte took 400 ms for a 127 px square at launch, before the JIT.
     */
    public Pixmap toPixmap() {
        byte[] bytes = new byte[width * height * 4];
        for (int i = 0, b = 0; i < width * height; i++, b += 4) {
            float a = alpha[i];
            float keep = a <= 0 ? 0 : 1 / a;
            bytes[b] = toByte(red[i] * keep);
            bytes[b + 1] = toByte(green[i] * keep);
            bytes[b + 2] = toByte(blue[i] * keep);
            bytes[b + 3] = toByte(a);
            // toByte is plain arithmetic: these loops run interpreted at launch, where every call costs.
        }
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        ByteBuffer pixels = pixmap.getPixels();
        pixels.position(0);
        pixels.put(bytes);
        pixels.position(0);
        return pixmap;
    }

    private Canvas fill(Shape shape, float r, float g, float b, float opacity) {
        int x0 = Math.max(0, (int) Math.floor(shape.left() * pixelsPerUnit) - 1);
        int y0 = Math.max(0, (int) Math.floor(shape.top() * pixelsPerUnit) - 1);
        int x1 = Math.min(width - 1, (int) Math.ceil(shape.right() * pixelsPerUnit) + 1);
        int y1 = Math.min(height - 1, (int) Math.ceil(shape.bottom() * pixelsPerUnit) + 1);
        // Exact within two pixels of an edge; the ramp shades only the one.
        float near = 2 / pixelsPerUnit;
        for (int y = y0; y <= y1; y++) {
            float uy = (y + 0.5f) / pixelsPerUnit;
            for (int x = x0; x <= x1; x++) {
                float distance = shape.distance((x + 0.5f) / pixelsPerUnit, uy, near) * pixelsPerUnit;
                float cover = 0.5f - distance;
                if (cover > 1) {
                    cover = 1;
                }
                if (cover > 0) {
                    float a = opacity * cover;
                    int i = y * width + x;
                    float keep = 1 - a;
                    red[i] = r * a + red[i] * keep;
                    green[i] = g * a + green[i] * keep;
                    blue[i] = b * a + blue[i] * keep;
                    alpha[i] = a + alpha[i] * keep;
                }
            }
        }
        return this;
    }

    /** The three box widths whose blur is closest to a Gaussian of this sigma (Kovesi's method). */
    static int[] boxes(float sigma) {
        int n = 3;
        double ideal = Math.sqrt(12 * sigma * sigma / n + 1);
        int lower = (int) Math.floor(ideal);
        if (lower % 2 == 0) {
            lower--;
        }
        int upper = lower + 2;
        double m = (12 * sigma * sigma - n * lower * lower - 4 * n * lower - 3 * n) / (-4.0 * lower - 4);
        int useLower = (int) Math.round(m);
        int[] boxes = new int[n];
        for (int i = 0; i < n; i++) {
            boxes[i] = i < useLower ? lower : upper;
        }
        return boxes;
    }

    /** A running-sum box blur along one row or column, from {@code start} in steps of {@code stride}. */
    private static void boxBlur(float[] channel, int start, int stride, int count, int box, float[] line) {
        int radius = box / 2;
        for (int i = 0; i < count; i++) {
            line[i] = channel[start + i * stride];
        }
        float sum = 0;
        for (int i = 0; i <= radius && i < count; i++) {
            sum += line[i];
        }
        for (int i = 0; i < count; i++) {
            channel[start + i * stride] = sum / box;
            int in = i + radius + 1;
            int out = i - radius;
            if (in < count) {
                sum += line[in];
            }
            if (out >= 0) {
                sum -= line[out];
            }
        }
    }

    private static byte toByte(float value) {
        int scaled = (int) (value * 255 + 0.5f);
        return (byte) (scaled < 0 ? 0 : scaled > 255 ? 255 : scaled);
    }
}
