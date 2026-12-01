package io.github.rameshkumark24.bazaarboss.tools.fonts;

/**
 * Signed distance fields from binary images, exactly (TD-36: "our own exact distance transform"). The squared
 * Euclidean distance transform is Felzenszwalb and Huttenlocher's (2012): the lower envelope of parabolas, one
 * dimension at a time, linear in the pixels.
 */
final class DistanceField {

    private static final double FAR = 1e20;

    private DistanceField() {
    }

    /**
     * The signed distance, in pixels, from each pixel's centre to the shape's edge: negative inside, positive
     * outside. The edge sits halfway between an inside pixel and an outside one.
     */
    static double[] signed(boolean[] inside, int width, int height) {
        double[] toInside = squared(inside, width, height, true);
        double[] toOutside = squared(inside, width, height, false);
        double[] signed = new double[width * height];
        for (int i = 0; i < signed.length; i++) {
            signed[i] = inside[i] ? -(Math.sqrt(toOutside[i]) - 0.5) : Math.sqrt(toInside[i]) - 0.5;
        }
        return signed;
    }

    /** The squared distance from each pixel to the nearest pixel whose {@code inside} equals {@code target}. */
    static double[] squared(boolean[] inside, int width, int height, boolean target) {
        double[] grid = new double[width * height];
        for (int i = 0; i < grid.length; i++) {
            grid[i] = inside[i] == target ? 0 : FAR;
        }
        int longest = Math.max(width, height);
        double[] f = new double[longest];
        double[] d = new double[longest];
        int[] v = new int[longest];
        double[] z = new double[longest + 1];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                f[y] = grid[y * width + x];
            }
            envelope(f, height, d, v, z);
            for (int y = 0; y < height; y++) {
                grid[y * width + x] = d[y];
            }
        }
        for (int y = 0; y < height; y++) {
            System.arraycopy(grid, y * width, f, 0, width);
            envelope(f, width, d, v, z);
            System.arraycopy(d, 0, grid, y * width, width);
        }
        return grid;
    }

    /** One dimension: d[q] = min over p of (q − p)² + f[p], through the lower envelope of the parabolas. */
    private static void envelope(double[] f, int n, double[] d, int[] v, double[] z) {
        int k = 0;
        v[0] = 0;
        z[0] = Double.NEGATIVE_INFINITY;
        z[1] = Double.POSITIVE_INFINITY;
        for (int q = 1; q < n; q++) {
            double s = intersection(f, q, v[k]);
            while (s <= z[k]) {
                k--;
                s = intersection(f, q, v[k]);
            }
            k++;
            v[k] = q;
            z[k] = s;
            z[k + 1] = Double.POSITIVE_INFINITY;
        }
        k = 0;
        for (int q = 0; q < n; q++) {
            while (z[k + 1] < q) {
                k++;
            }
            double dq = q - v[k];
            d[q] = dq * dq + f[v[k]];
        }
    }

    private static double intersection(double[] f, int q, int p) {
        return ((f[q] + (double) q * q) - (f[p] + (double) p * p)) / (2.0 * q - 2.0 * p);
    }

    /** Bilinear sample of a grid at a point given in pixel-centre space (pixel k's centre is at k + 0.5). */
    static double sample(double[] grid, int width, int height, double x, double y) {
        double gx = Math.max(0, Math.min(width - 1, x - 0.5));
        double gy = Math.max(0, Math.min(height - 1, y - 0.5));
        int x0 = (int) Math.floor(gx);
        int y0 = (int) Math.floor(gy);
        int x1 = Math.min(width - 1, x0 + 1);
        int y1 = Math.min(height - 1, y0 + 1);
        double fx = gx - x0;
        double fy = gy - y0;
        double top = grid[y0 * width + x0] * (1 - fx) + grid[y0 * width + x1] * fx;
        double bottom = grid[y1 * width + x0] * (1 - fx) + grid[y1 * width + x1] * fx;
        return top * (1 - fy) + bottom * fy;
    }
}
