package io.github.rameshkumark24.bazaarboss.core.art;

import com.badlogic.gdx.utils.FloatArray;

/**
 * Points along lines and quadratic curves, for {@link Shapes#polygon} and {@link Shapes#stroke}: the same
 * moves as an SVG path's M, L and Q, so the waitlist page's sketches carry over.
 */
public final class Path {

    /** Enough straight pieces per curve that none shows at the face's 96 dp, and no more: each costs per pixel. */
    private static final int PIECES = 8;

    private final FloatArray points = new FloatArray();
    private float x;
    private float y;

    private Path(float x, float y) {
        add(x, y);
    }

    public static Path from(float x, float y) {
        return new Path(x, y);
    }

    public Path line(float toX, float toY) {
        add(toX, toY);
        return this;
    }

    /** A quadratic curve to (toX, toY), pulled towards (cx, cy). */
    public Path quad(float cx, float cy, float toX, float toY) {
        float fromX = x;
        float fromY = y;
        for (int i = 1; i <= PIECES; i++) {
            float t = i / (float) PIECES;
            float u = 1 - t;
            add(u * u * fromX + 2 * u * t * cx + t * t * toX, u * u * fromY + 2 * u * t * cy + t * t * toY);
        }
        return this;
    }

    public float[] points() {
        return points.toArray();
    }

    private void add(float px, float py) {
        points.add(px, py);
        x = px;
        y = py;
    }
}
