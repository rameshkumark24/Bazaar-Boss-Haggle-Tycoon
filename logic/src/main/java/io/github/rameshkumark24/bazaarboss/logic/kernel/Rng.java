package io.github.rameshkumark24.bazaarboss.logic.kernel;

/**
 * xoroshiro128** 1.0 (Blackman and Vigna, public domain): the game's only randomness (TRD §4.3). Its two longs
 * live in the save, so a resumed game draws exactly what it would have drawn, on the phone or the desktop.
 */
public final class Rng {

    private long s0;
    private long s1;

    private Rng(long s0, long s1) {
        Check.arg(s0 != 0 || s1 != 0, "xoroshiro128**'s state can't be all zeros");
        this.s0 = s0;
        this.s1 = s1;
    }

    /** A new stream. SplitMix64 spreads the seed over both words, as the algorithm's authors advise. */
    public static Rng seeded(long seed) {
        long x = seed + 0x9E3779B97F4A7C15L;
        long first = splitMix(x);
        long second = splitMix(x + 0x9E3779B97F4A7C15L);
        return new Rng(first, second);
    }

    /** The stream a save left off at. */
    public static Rng restore(long s0, long s1) {
        return new Rng(s0, s1);
    }

    public long s0() {
        return s0;
    }

    public long s1() {
        return s1;
    }

    public long nextLong() {
        long a = s0;
        long b = s1;
        long result = Long.rotateLeft(a * 5, 7) * 9;
        b ^= a;
        s0 = Long.rotateLeft(a, 24) ^ b ^ (b << 16);
        s1 = Long.rotateLeft(b, 37);
        return result;
    }

    /** Uniform in [0, bound), without modulo bias: the same method as java.util.Random's. */
    public int nextInt(int bound) {
        Check.arg(bound > 0, "nextInt needs a positive bound, not " + bound);
        int u = next31();
        int m = bound - 1;
        if ((bound & m) == 0) {
            return (int) ((bound * (long) u) >> 31);
        }
        int r = u % bound;
        while (u - r + m < 0) {
            // A draw from the short last bucket, where every value isn't equally likely: draw again.
            u = next31();
            r = u % bound;
        }
        return r;
    }

    private int next31() {
        return (int) (nextLong() >>> 33);
    }

    private static long splitMix(long x) {
        long z = x;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
