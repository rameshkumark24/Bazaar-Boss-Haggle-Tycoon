package io.github.rameshkumark24.bazaarboss.logic.kernel;

/** Bugs fail loudly, never as an error code or a null (LLD §4.2). Expected failures are {@link Rejected}. */
public final class Check {

    private Check() {
    }

    /** For a state that can't happen. */
    public static void state(boolean condition, String whatBroke) {
        if (!condition) {
            throw new IllegalStateException(whatBroke);
        }
    }

    /** For an argument no caller should pass. */
    public static void arg(boolean condition, String whatBroke) {
        if (!condition) {
            throw new IllegalArgumentException(whatBroke);
        }
    }
}
