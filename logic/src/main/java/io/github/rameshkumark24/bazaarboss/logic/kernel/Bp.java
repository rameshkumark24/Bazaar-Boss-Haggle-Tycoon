package io.github.rameshkumark24.bazaarboss.logic.kernel;

/** Basis points: 1 bp is 0.01%, so 10,000 bp is the whole, and −10% is −1,000 bp (TRD §4.2). Never floats. */
public final class Bp {

    public static final int WHOLE = 10_000;

    private Bp() {
    }

    /** A whole percentage in basis points: 25 → 2,500. */
    public static int percent(int percent) {
        return Math.multiplyExact(percent, 100);
    }
}
