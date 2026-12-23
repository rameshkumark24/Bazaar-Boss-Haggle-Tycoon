package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.content.FloorTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;

/**
 * The floor (DR4; PRD F11): when the player is broke, and when Periyappa lends. There's always a way forward: scrap
 * sells at once, a seller asks what the player can pay ({@code haggle.AffordableSeller}), and the loan is there when
 * broke.
 */
public final class Floor {
    private Floor() {
    }

    /**
     * Whether the player is broke: the cash, and what the stock is worth as the player knows it, come to less than
     * {@code brokeBelow} together (Q9). Both are on the player's own screens, so being broke never says what a customer
     * would take (DR7).
     */
    public static boolean isBroke(long cash, long stockWorth, FloorTuning numbers) {
        return Money.add(cash, stockWorth) < numbers.brokeBelow();
    }

    /**
     * Why Periyappa won't lend now, or null. He lends only when the player is broke, and one loan at a time (DR3). The
     * one exception keeps DR4: when nothing else is left, he adds to the loan that's open (K10).
     *
     * @param stuck whether nothing else is left: no stock, and less cash than any seller could take
     */
    public static Rejected refuseLoan(PlayerState player, boolean broke, boolean stuck) {
        if (!broke) {
            return Rejected.NOT_BROKE;
        }
        return player.loan != null && !stuck ? Rejected.LOAN_OPEN : null;
    }

    /**
     * A save whose loan is all paid back still holding it: the player has none (SV-3). A sale that clears a loan drops
     * it at once, so only a save from elsewhere can say this.
     *
     * @return whether there was one to drop
     */
    public static boolean dropRepaidLoan(PlayerState player) {
        if (player.loan == null || player.loan.left() > 0) {
            return false;
        }
        player.loan = null;
        return true;
    }
}
