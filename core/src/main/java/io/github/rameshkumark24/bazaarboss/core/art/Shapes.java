package io.github.rameshkumark24.bazaarboss.core.art;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The shapes the game's art and its rounded UI are made of (IDEA D2: shapes in code). Each is an exact or
 * close signed distance, which is all {@link Canvas} needs for an even one-pixel edge.
 */
public final class Shapes {

    private Shapes() {
    }

    public static Shape circle(float cx, float cy, float radius) {
        return new Bounded(cx - radius, cy - radius, cx + radius, cy + radius) {
            @Override
            public float distance(float x, float y, float near) {
                return length(x - cx, y - cy) - radius;
            }
        };
    }

    /** A ring: a circle's outline, this wide, centred on the circle. */
    public static Shape ring(float cx, float cy, float radius, float width) {
        float half = width / 2;
        return new Bounded(cx - radius - half, cy - radius - half, cx + radius + half, cy + radius + half) {
            @Override
            public float distance(float x, float y, float near) {
                return Math.abs(length(x - cx, y - cy) - radius) - half;
            }
        };
    }

    /** An ellipse: a close distance (Quilez's), exact on the axes, within a few percent elsewhere. */
    public static Shape ellipse(float cx, float cy, float rx, float ry) {
        return new Bounded(cx - rx, cy - ry, cx + rx, cy + ry) {
            @Override
            public float distance(float x, float y, float near) {
                float px = x - cx;
                float py = y - cy;
                float k0 = length(px / rx, py / ry);
                float k1 = length(px / (rx * rx), py / (ry * ry));
                if (k1 == 0) {
                    return -Math.min(rx, ry);
                }
                return k0 * (k0 - 1) / k1;
            }
        };
    }

    public static Shape roundRect(float left, float top, float right, float bottom, float radius) {
        return roundRect(left, top, right, bottom, radius, radius, radius, radius);
    }

    /** A rectangle with each corner's own radius: top left, top right, bottom right, bottom left. */
    public static Shape roundRect(float left, float top, float right, float bottom, float topLeft, float topRight,
            float bottomRight, float bottomLeft) {
        Check.arg(right > left && bottom > top, "an empty rectangle");
        float cx = (left + right) / 2;
        float cy = (top + bottom) / 2;
        float hx = (right - left) / 2;
        float hy = (bottom - top) / 2;
        return new Bounded(left, top, right, bottom) {
            @Override
            public float distance(float x, float y, float near) {
                float px = x - cx;
                float py = y - cy;
                float r = px > 0 ? (py < 0 ? topRight : bottomRight) : (py < 0 ? topLeft : bottomLeft);
                float qx = Math.abs(px) - hx + r;
                float qy = Math.abs(py) - hy + r;
                return Math.min(Math.max(qx, qy), 0) + length(Math.max(qx, 0), Math.max(qy, 0)) - r;
            }
        };
    }

    /** A line through these points (x, y pairs), this wide, with round ends and joins. */
    public static Shape stroke(float width, float... points) {
        Check.arg(points.length >= 4 && points.length % 2 == 0, "a stroke needs two points or more");
        float half = width / 2;
        float[] box = box(points);
        return new Bounded(box[0] - half, box[1] - half, box[2] + half, box[3] + half) {
            @Override
            public float distance(float x, float y, float near) {
                float reach = half + near;
                float nearest = Float.MAX_VALUE;
                for (int i = 0; i + 3 < points.length; i += 2) {
                    float ax = points[i];
                    float ay = points[i + 1];
                    float bx = points[i + 2];
                    float by = points[i + 3];
                    // A segment whose box, grown by the reach, misses the point is too far to shade it.
                    if (x < Math.min(ax, bx) - reach || x > Math.max(ax, bx) + reach
                            || y < Math.min(ay, by) - reach || y > Math.max(ay, by) + reach) {
                        continue;
                    }
                    nearest = Math.min(nearest, toSegment(x, y, ax, ay, bx, by));
                }
                return nearest == Float.MAX_VALUE ? reach : nearest - half;
            }
        };
    }

    /** A filled polygon through these points (x, y pairs): its edges close back to the first point. */
    public static Shape polygon(float... points) {
        Check.arg(points.length >= 6 && points.length % 2 == 0, "a polygon needs three points or more");
        float[] box = box(points);
        int n = points.length / 2;
        // Each edge's box, worked out once: the per-pixel loop then only compares (no calls, which the
        // interpreter pays for at launch).
        float[] left = new float[n];
        float[] right = new float[n];
        float[] top = new float[n];
        float[] bottom = new float[n];
        for (int i = 0, j = n - 1; i < n; j = i++) {
            left[i] = Math.min(points[2 * i], points[2 * j]);
            right[i] = Math.max(points[2 * i], points[2 * j]);
            top[i] = Math.min(points[2 * i + 1], points[2 * j + 1]);
            bottom[i] = Math.max(points[2 * i + 1], points[2 * j + 1]);
        }
        return new Bounded(box[0], box[1], box[2], box[3]) {
            @Override
            public float distance(float x, float y, float near) {
                float nearest = Float.MAX_VALUE;
                boolean inside = false;
                for (int i = 0, j = n - 1; i < n; j = i++) {
                    float yi = points[2 * i + 1];
                    float yj = points[2 * j + 1];
                    if ((yi > y) != (yj > y)) {
                        float xi = points[2 * i];
                        float xj = points[2 * j];
                        if (x < (xj - xi) * (y - yi) / (yj - yi) + xi) {
                            inside = !inside;
                        }
                    }
                    // Only an edge whose box, grown by near, holds the point can shade it.
                    if (x >= left[i] - near && x <= right[i] + near && y >= top[i] - near && y <= bottom[i] + near) {
                        nearest = Math.min(nearest,
                                toSegment(x, y, points[2 * i], yi, points[2 * j], yj));
                    }
                }
                float distance = nearest < near ? nearest : near;
                return inside ? -distance : distance;
            }
        };
    }

    /** What's inside the first and outside the second: a hole. */
    public static Shape minus(Shape shape, Shape hole) {
        return new Bounded(shape.left(), shape.top(), shape.right(), shape.bottom()) {
            @Override
            public float distance(float x, float y, float near) {
                return Math.max(shape.distance(x, y, near), -hole.distance(x, y, near));
            }
        };
    }

    /** What's inside both. */
    public static Shape both(Shape first, Shape second) {
        return new Bounded(Math.max(first.left(), second.left()), Math.max(first.top(), second.top()),
                Math.min(first.right(), second.right()), Math.min(first.bottom(), second.bottom())) {
            @Override
            public float distance(float x, float y, float near) {
                return Math.max(first.distance(x, y, near), second.distance(x, y, near));
            }
        };
    }

    /** The distance from a point to a line segment. */
    static float toSegment(float x, float y, float ax, float ay, float bx, float by) {
        float abx = bx - ax;
        float aby = by - ay;
        float lengthSquared = abx * abx + aby * aby;
        float t = lengthSquared == 0 ? 0 : ((x - ax) * abx + (y - ay) * aby) / lengthSquared;
        t = Math.max(0, Math.min(1, t));
        return length(x - ax - abx * t, y - ay - aby * t);
    }

    static float length(float x, float y) {
        return (float) Math.sqrt(x * x + y * y);
    }

    private static float[] box(float[] points) {
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int i = 0; i < points.length; i += 2) {
            box[0] = Math.min(box[0], points[i]);
            box[1] = Math.min(box[1], points[i + 1]);
            box[2] = Math.max(box[2], points[i]);
            box[3] = Math.max(box[3], points[i + 1]);
        }
        return box;
    }

    /** A shape's bounds, fixed when it's made. */
    private abstract static class Bounded implements Shape {
        private final float left;
        private final float top;
        private final float right;
        private final float bottom;

        Bounded(float left, float top, float right, float bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        @Override
        public float left() {
            return left;
        }

        @Override
        public float top() {
            return top;
        }

        @Override
        public float right() {
            return right;
        }

        @Override
        public float bottom() {
            return bottom;
        }
    }
}
