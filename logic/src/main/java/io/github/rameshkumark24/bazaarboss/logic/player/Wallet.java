package io.github.rameshkumark24.bazaarboss.logic.player;

import io.github.rameshkumark24.bazaarboss.logic.content.FloorTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;

/**
 * The only class that changes cash (DR1; LLD §2.4). There is no plain "add" or "set": each method is named
 * for the game event that moves money, so cash is earned only by playing. Cash never goes below ₹0 (DR2).
 * shop and ads can't import it (LLD §2.3).
 */
public final class Wallet {

    private final PlayerState player;

    public Wallet(PlayerState player) {
        this.player = player;
    }

    public long cash() {
        return player.cash;
    }

    /** The most any offer, bid or payment may be (DR2): views carry it, and sliders stop there. */
    public long maxAffordable() {
        return player.cash;
    }

    public boolean canAfford(long price) {
        return price <= player.cash;
    }

    /** Pays a seller for an item bought in a haggle. More than the player holds changes nothing (DR2). */
    public Outcome<Long> payForPurchase(long price) {
        Check.arg(price >= 1, "a purchase costs at least ₹1, not " + price);
        if (!canAfford(price)) {
            return Outcome.rejected(Rejected.OVER_CASH);
        }
        player.cash = Money.subtract(player.cash, price);
        return Outcome.ok(player.cash);
    }

    /** A buyer pays for an item the player sold them in a haggle. Selling needs no cash, so it never fails. */
    public long receiveForSale(long price) {
        Check.arg(price >= 1, "a sale brings at least ₹1, not " + price);
        player.cash = Money.add(player.cash, price);
        return player.cash;
    }

    /** The scrap dealer pays for what the player scrapped (DR4). It isn't a sale: the goal bar never sees it (HE-2). */
    public long receiveForScrap(long total) {
        Check.arg(total >= 1, "scrap brings at least ₹1, not " + total);
        player.cash = Money.add(player.cash, total);
        return player.cash;
    }

    /**
     * Periyappa lends (DR3; F11 AC2): the cash arrives at once. When a loan is open already, it grows by as much, and
     * stays one loan ({@link Floor#refuseLoan} says when he does that).
     */
    public long receiveLoan(FloorTuning numbers) {
        player.loan = Loan.lend(player.loan, numbers, player.dayNumber());
        player.cash = Money.add(player.cash, numbers.loan());
        return player.cash;
    }

    /**
     * A share of the sale just paid for goes back to Periyappa, at least ₹1 (DR3, HE-9); once it's all back, the loan
     * is gone. Never more than the sale brought, so cash stays at ₹0 or more (DR2).
     *
     * @return what went back, or 0: no loan is open
     */
    public long repayFromSale(long price) {
        Loan loan = player.loan;
        if (loan == null) {
            return 0;
        }
        long due = loan.dueFrom(price);
        loan.repay(due);
        player.cash = Money.subtract(player.cash, due);
        if (loan.left() == 0) {
            player.loan = null;
        }
        return due;
    }
}
