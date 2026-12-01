package io.github.rameshkumark24.bazaarboss.logic.game;

/**
 * The turn a screen last saw: the number of the last command applied (LLD §3.1; TD-31). A command carrying an
 * older one changes nothing, which absorbs double taps, two-finger taps and late callbacks (IN-1, HO-2). It
 * lives in memory only: after a restart the screens are new, and so is the count.
 */
public final class TurnRef {

    private final long value;

    TurnRef(long value) {
        this.value = value;
    }

    public long value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TurnRef && ((TurnRef) other).value == value;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }

    @Override
    public String toString() {
        return "turn " + value;
    }
}
