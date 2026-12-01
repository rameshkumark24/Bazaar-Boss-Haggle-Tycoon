package io.github.rameshkumark24.bazaarboss.logic.kernel;

import java.util.Arrays;

/**
 * The prices a bazaar uses: below ₹100 any rupee, from ₹100 steps of ₹5, from ₹1,000 steps of ₹10, and so on
 * (TRD §4.2; the table itself is content). Every price the game names sits on this grid, and "one step" is
 * the smallest move a quick button must make (F2 AC10, DC-1). Prices here are never negative.
 */
public final class BazaarSteps {

    private final long[] from;
    private final long[] step;

    /** Pairs of (from, step), in rising order of "from". The first band starts at ₹0. */
    public static BazaarSteps of(long... fromThenStep) {
        Check.arg(fromThenStep.length >= 2 && fromThenStep.length % 2 == 0, "bazaar steps come in (from, step) pairs");
        long[] from = new long[fromThenStep.length / 2];
        long[] step = new long[from.length];
        for (int i = 0; i < from.length; i++) {
            from[i] = fromThenStep[2 * i];
            step[i] = fromThenStep[2 * i + 1];
        }
        return new BazaarSteps(from, step);
    }

    private BazaarSteps(long[] from, long[] step) {
        Check.arg(from[0] == 0, "the first band of bazaar steps starts at ₹0");
        for (int i = 0; i < from.length; i++) {
            Check.arg(step[i] > 0, "a bazaar step is at least ₹1");
            Check.arg(from[i] % step[i] == 0, "a band starts on its own grid: ₹" + from[i] + " by ₹" + step[i]);
            if (i > 0) {
                Check.arg(from[i] > from[i - 1], "bands of bazaar steps rise");
                Check.arg(from[i] % step[i - 1] == 0, "a band starts on the grid below it too: ₹" + from[i]);
            }
        }
        this.from = from;
        this.step = step;
    }

    /** The steps as (from, step) pairs, as {@link #of} takes them: for the save and the pack. */
    public long[] pairs() {
        long[] pairs = new long[from.length * 2];
        for (int i = 0; i < from.length; i++) {
            pairs[2 * i] = from[i];
            pairs[2 * i + 1] = step[i];
        }
        return pairs;
    }

    /** The step size at a price. */
    public long stepAt(long price) {
        Check.arg(price >= 0, "a price is never negative: " + price);
        int band = 0;
        while (band + 1 < from.length && price >= from[band + 1]) {
            band++;
        }
        return step[band];
    }

    public boolean isOnGrid(long price) {
        return price >= 0 && price % stepAt(price) == 0;
    }

    /** The highest grid price at or below this one. */
    public long floor(long price) {
        return price - price % stepAt(price);
    }

    /** The lowest grid price at or above this one. */
    public long ceil(long price) {
        long down = floor(price);
        return down == price ? price : Money.add(down, stepAt(down));
    }

    /** The nearest grid price; a tie goes up. */
    public long round(long price) {
        long down = floor(price);
        if (down == price) {
            return price;
        }
        long up = ceil(price);
        return (price - down) * 2 >= up - down ? up : down;
    }

    /** The grid price one step above. */
    public long next(long price) {
        return ceil(Money.add(price, 1));
    }

    /** The grid price one step below. There's none below ₹0. */
    public long previous(long price) {
        Check.arg(price >= 1, "nothing on the grid is below ₹0");
        return floor(price - 1);
    }

    @Override
    public String toString() {
        return "BazaarSteps" + Arrays.toString(pairs());
    }
}
