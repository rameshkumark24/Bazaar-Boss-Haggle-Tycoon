package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import java.util.ArrayList;
import java.util.List;

/**
 * The one-tap offers (F2 AC10; HE-1; DC-1). Buying shows −10% and −25%, below the seller's price, rounded down
 * to a bazaar step in the player's favour. A button that can't beat the table price by a full step, would go
 * below the player's own last offer, or costs more than their cash, is greyed out.
 */
public final class QuickButtons {

    /** The buying chips, in the order they show. */
    static final int[] BUYING_PERCENTS = {-10, -25};

    private QuickButtons() {
    }

    static List<HaggleView.Quick> forBuying(long table, long lastPlayerOffer, long cash, BazaarSteps steps) {
        List<HaggleView.Quick> chips = new ArrayList<>();
        for (int percent : BUYING_PERCENTS) {
            long price = priceFor(percent, table, steps);
            boolean enabled = price >= 1 && price <= steps.previous(table) && price >= lastPlayerOffer && price <= cash;
            chips.add(new HaggleView.Quick(percent, price, enabled));
        }
        return chips;
    }

    /** A chip's price: the table price moved by the percentage, then down to the bazaar grid. */
    public static long priceFor(int percent, long table, BazaarSteps steps) {
        return steps.floor(Math.max(0, Money.applyBp(table, Bp.WHOLE + Bp.percent(percent))));
    }

    /** Whether a percentage is one of the buying chips. */
    public static boolean isBuyingChip(int percent) {
        for (int chip : BUYING_PERCENTS) {
            if (chip == percent) {
                return true;
            }
        }
        return false;
    }
}
