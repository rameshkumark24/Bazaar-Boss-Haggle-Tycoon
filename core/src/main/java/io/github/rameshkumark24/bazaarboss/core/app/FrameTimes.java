package io.github.rameshkumark24.bazaarboss.core.app;

import java.util.Arrays;

/**
 * The render's own time on the CPU, act and draw, over the last frames drawn, read from the dev menu. It isn't
 * F20 AC3's whole frame (TRD §0: p95 at most 33 ms), which adds the GPU's work and the buffer swap: Phase 29
 * measures that on the phone (BUILD-PLAN K18). A fixed ring, so recording a frame allocates nothing (TRD §4.10);
 * only reading it sorts a copy. Drawing on demand, an idle screen adds no frames.
 */
public final class FrameTimes {

    /** The frames kept: about 5 s of steady drawing at 60 fps. */
    public static final int FRAMES = 300;

    private final long[] nanos = new long[FRAMES];
    private int next;
    private int count;

    /** One frame's render, in nanoseconds. */
    public void add(long renderNanos) {
        nanos[next] = renderNanos;
        next = (next + 1) % FRAMES;
        if (count < FRAMES) {
            count++;
        }
    }

    /** How many frames it holds, up to {@link #FRAMES}. */
    public int count() {
        return count;
    }

    /** The 95th percentile, in milliseconds, by nearest rank; 0 before any frame. */
    public float p95Ms() {
        return percentileMs(95);
    }

    /** The slowest frame it holds, in milliseconds. */
    public float maxMs() {
        return percentileMs(100);
    }

    float percentileMs(int percent) {
        if (count == 0) {
            return 0;
        }
        // Until the ring is full, the frames are its first count slots.
        long[] sorted = Arrays.copyOf(nanos, count);
        Arrays.sort(sorted);
        int rank = (int) Math.ceil(percent / 100.0 * count);
        return sorted[Math.max(0, rank - 1)] / 1_000_000f;
    }
}
