package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.FloorTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.player.Floor;
import io.github.rameshkumark24.bazaarboss.logic.player.Loan;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.player.Wallet;
import org.junit.jupiter.api.Test;

/**
 * DR3: Periyappa's loan (F11 AC2). Interest-free, with no deadline; only when broke; paid back from each sale, at least
 * ₹1 of it (HE-9); one at a time.
 */
class Dr03PeriyappasLoanTest {

    /** The tuning file's own shape, with numbers easy to check by hand. */
    private static final FloorTuning NUMBERS = new FloorTuning(500, 1_000, 2_000);

    private static PlayerState player(long cash, Loan loan) {
        return new PlayerState(cash, 50, "stall", 4, 6_000, true, loan);
    }

    @Test
    void dr03_theCashArrivesAtOnce_andThatMuchIsOwed_noMore() {
        PlayerState player = player(40, null);
        assertEquals(1_040, new Wallet(player).receiveLoan(NUMBERS));
        assertEquals(1_000, player.loan().principal());
        assertEquals(1_000, player.loan().left(), "no interest: what's owed is what was lent");
        assertEquals(2_000, player.loan().repayShareBp());
        assertEquals(4, player.loan().takenOnDay());
        assertEquals(6_000, player.goalProgress(), "a loan isn't profit");
    }

    @Test
    void dr03_aShareOfEachSalePaysItBack_andNothingElseDoes() {
        PlayerState player = player(1_000, new Loan(1_000, 0, 2_000, 1));
        Wallet wallet = new Wallet(player);
        wallet.receiveForSale(450);
        assertEquals(90, wallet.repayFromSale(450));
        assertEquals(1_360, player.cash());
        assertEquals(910, player.loan().left());
        wallet.receiveForScrap(150);
        wallet.payForPurchase(200);
        assertEquals(910, player.loan().left(), "scrap isn't a sale, and neither is buying");
        for (int day = 0; day < 100; day++) {
            player.nextDay();
        }
        assertEquals(910, player.loan().left(), "no deadline, and nothing grows");
    }

    /** HE-9: a fifth of ₹4 is 80 paise. It still pays back ₹1, so the loan clears. */
    @Test
    void he09_tenSalesOfFourRupees_eachPayBackOne() {
        PlayerState player = player(0, new Loan(1_000, 0, 2_000, 1));
        Wallet wallet = new Wallet(player);
        for (int sale = 1; sale <= 10; sale++) {
            wallet.receiveForSale(4);
            assertEquals(1, wallet.repayFromSale(4));
            assertEquals(1_000 - sale, player.loan().left());
        }
        assertEquals(30, player.cash());
    }

    @Test
    void dr03_theLastSalePaysOnlyWhatsLeft_andTheLoanIsGone() {
        PlayerState player = player(0, new Loan(1_000, 960, 2_000, 1));
        Wallet wallet = new Wallet(player);
        wallet.receiveForSale(900);
        assertEquals(40, wallet.repayFromSale(900), "₹40 was left, not the ₹180 share");
        assertNull(player.loan());
        assertEquals(860, player.cash());
        wallet.receiveForSale(900);
        assertEquals(0, wallet.repayFromSale(900));
        assertEquals(1_760, player.cash());
    }

    @Test
    void dr03_onlyWhenBroke_andOneAtATime() {
        assertEquals(Rejected.NOT_BROKE, Floor.refuseLoan(player(600, null), false, false));
        assertNull(Floor.refuseLoan(player(40, null), true, false));
        PlayerState owing = player(40, new Loan(1_000, 100, 2_000, 1));
        assertEquals(Rejected.LOAN_OPEN, Floor.refuseLoan(owing, true, false));
    }

    /** K10: nothing to sell, and less cash than any seller could take. He adds to the loan, which stays one loan. */
    @Test
    void dr03_withNothingElseLeft_heAddsToTheOpenLoan() {
        PlayerState player = player(8, new Loan(1_000, 100, 1_500, 2));
        assertNull(Floor.refuseLoan(player, true, true));
        new Wallet(player).receiveLoan(NUMBERS);
        assertEquals(1_008, player.cash());
        assertEquals(1_900, player.loan().left());
        assertEquals(1_500, player.loan().repayShareBp(), "on the terms it was taken on");
        assertEquals(2, player.loan().takenOnDay());
    }

    @Test
    void dr03_brokeCountsTheCashAndWhatTheStockIsWorth() {
        assertTrue(Floor.isBroke(499, 0, NUMBERS));
        assertFalse(Floor.isBroke(500, 0, NUMBERS));
        assertTrue(Floor.isBroke(100, 399, NUMBERS));
        assertFalse(Floor.isBroke(0, 500, NUMBERS), "stock worth ₹500 is something to sell");
    }

    @Test
    void sv03_aLoanAllPaidBack_isDropped_andNoOther() {
        assertTrue(Floor.dropRepaidLoan(player(40, new Loan(1_000, 1_000, 2_000, 1))));
        PlayerState owing = player(40, new Loan(1_000, 999, 2_000, 1));
        assertFalse(Floor.dropRepaidLoan(owing));
        assertNotNull(owing.loan());
        assertFalse(Floor.dropRepaidLoan(player(40, null)));
    }
}
