package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import java.util.ArrayList;
import java.util.List;

/**
 * The one-tap offers (F2 AC10; HE-1; DC-1), always in the player's favour: −10% and −25% below a seller's price
 * when buying, +10% and +25% above a buyer's when selling, rounded to a bazaar step in the player's favour. A
 * chip is greyed out when it can't beat the price on the table by a full step, when it would move away from
 * the deal past the player's own last offer, or, buying, when it costs more than their cash.
 */
public final class QuickButtons {

    /** The buying chips, in the order they show. */
    static final int[] BUYING_PERCENTS = {-10, -25};
    /** The selling chips, in the order they show. */
    static final int[] SELLING_PERCENTS = {10, 25};

    private QuickButtons() {
    }

    static List<HaggleView.Quick> of(Side side, long table, long lastPlayerOffer, long cash, BazaarSteps steps) {
        long reach = side.stepTowardPlayer(steps, table);
        List<HaggleView.Quick> chips = new ArrayList<>();
        for (int percent : percents(side)) {
            long price = priceFor(side, percent, table, steps);
            boolean enabled = price >= 1 && reach >= 1 && !side.better(reach, price)
                    && (lastPlayerOffer < 0 || !side.better(price, lastPlayerOffer))
                    && (side == Side.SELLING || price <= cash);
            chips.add(new HaggleView.Quick(percent, price, enabled));
        }
        return chips;
    }

    /** A chip's price: the table price moved by the percentage, then onto the grid in the player's favour. */
    public static long priceFor(Side side, int percent, long table, BazaarSteps steps) {
        return side.roundForPlayer(steps, Math.max(0, Money.applyBp(table, Bp.WHOLE + Bp.percent(percent))));
    }

    /** Whether a percentage is one of this side's chips. */
    public static boolean isChip(Side side, int percent) {
        for (int chip : percents(side)) {
            if (chip == percent) {
                return true;
            }
        }
        return false;
    }

    private static int[] percents(Side side) {
        return side == Side.BUYING ? BUYING_PERCENTS : SELLING_PERCENTS;
    }
}
