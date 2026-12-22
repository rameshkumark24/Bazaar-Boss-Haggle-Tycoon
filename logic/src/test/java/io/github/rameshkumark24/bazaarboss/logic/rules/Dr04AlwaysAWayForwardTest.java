package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.AffordableSeller;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.ScrapRules;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import org.junit.jupiter.api.Test;

/**
 * DR4: there's always a way forward (F11). A seller the player can pay always comes, a cheap-seller day brings only
 * those, and the loan is there when broke. {@code sim}'s dead-end check plays thousands of days on these rules (AC4).
 */
class Dr04AlwaysAWayForwardTest {

    private static final ContentPack PACK = Packs.slice();

    /** A morning with this much cash and an empty godown. */
    private static Game morning(long seed, long cash, String loan, RecordingSink sink) {
        RecordingSink before = new RecordingSink();
        Play.toTheMorning(seed, before);
        return Play.edited(before, sink, json -> json.replaceFirst("\"cash\":\\d+", "\"cash\":" + cash)
                .replaceFirst("\"loan\":null", "\"loan\":" + loan)
                .replaceFirst("\"godown\":\\[.*?\\],\"day\"", "\"godown\":[],\"day\""));
    }

    private static final String OWING = "{\"principal\":1000,\"repaid\":100,\"repayShareBp\":2000,\"takenOnDay\":1}";

    /** Every seller type, at any cash from the least one could take: they ask no more, and never go below scrap. */
    @Test
    void dr04_anAffordableSeller_asksNoMoreThanTheCash_andNeverBelowScrap() {
        long least = AffordableSeller.leastPrice(PACK);
        assertEquals(12, least, "the spinning top's scrap, ₹10, and its margin");
        long[] purses = {least, least + 1, 40, 99, 130, 250, 480, 999, 2_500};
        for (CustomerTypeDef type : PACK.sellers()) {
            for (long cash : purses) {
                for (long seed = 1; seed <= 300; seed++) {
                    Visit seller = AffordableSeller.make(1, type, PACK, Rng.seeded(seed), (int) (seed % 101), cash);
                    assertTrue(seller.openingPrice() <= cash,
                            type.id() + " asks " + seller.openingPrice() + " of " + cash);
                    assertTrue(seller.walkAway() <= seller.openingPrice(), type.id() + " opens on their own side");
                    assertTrue(PACK.steps().isOnGrid(seller.openingPrice())
                            && PACK.steps().isOnGrid(seller.walkAway()));
                    // HE-2: at the very least they'd take, scrapping it still loses.
                    assertTrue(ScrapRules.priceOf(PACK.item(seller.itemDefId())) < seller.walkAway(),
                            seller.itemDefId() + " at " + seller.walkAway() + " would pay as scrap");
                }
            }
        }
    }

    /** On an ordinary day, one seller asks what the player can pay, however little that is. */
    @Test
    void dr04_everyDay_aSellerThePlayerCanPayComes() {
        for (long seed = 1; seed <= 40; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = morning(seed, 30, OWING, sink);
            game.stall().openStall(game.turn());
            boolean came = false;
            for (int i = 0; i < 12 && !came && game.stall().current().trading(); i++) {
                for (Visit visit : Play.state(sink).day().waiting()) {
                    came |= visit.direction() == Direction.SELLS && visit.openingPrice() <= 30;
                }
                if (!came) {
                    game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
                    Play.leave(game);
                    game.haggle().continueToNext(game.turn());
                }
            }
            assertTrue(came, "seed " + seed + ": nobody the player could pay came");
        }
    }

    /**
     * F11 AC3: chosen in the morning, it's today, and every seller asks what the player can pay. Only the one the last
     * kanakku promised keeps that promise instead, at their own price (DR27).
     */
    @Test
    void f11_aCheapSellerDay_bringsOnlySellersThePlayerCanPay() {
        for (long seed = 1; seed <= 20; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = morning(seed, 220, "null", sink);
            assertTrue(game.player().cheapSellerDay(game.turn()).isOk());
            assertTrue(game.stall().current().lowCash().cheapSellersComing());
            TeaserDef promised = PACK.teaser(Play.state(sink).records().pendingTeaserId());
            game.stall().openStall(game.turn());
            long promisedVisit = promised == null || promised.wants() ? -1
                    : Play.state(sink).day().waiting().get(0).id();
            int sellers = 0;
            while (game.stall().current().trading()) {
                for (Visit visit : Play.state(sink).day().waiting()) {
                    if (visit.direction() == Direction.SELLS && visit.id() != promisedVisit) {
                        sellers++;
                        assertTrue(visit.openingPrice() <= 220,
                                visit.customerTypeId() + " asks " + visit.openingPrice());
                    }
                }
                game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
                Play.leave(game);
                game.haggle().continueToNext(game.turn());
            }
            assertTrue(sellers >= 1, "seed " + seed);
            GameState evening = Play.state(sink);
            assertFalse(evening.day().cheapSellersToday() || evening.day().cheapSellersNext(), "it's one day");
        }
    }

    /** Chosen once the stall is open, it's tomorrow; a second one waits until then. */
    @Test
    void f11_chosenAfterTheMorning_itsTomorrow() {
        RecordingSink sink = new RecordingSink();
        Game game = morning(3, 220, "null", sink);
        game.stall().openStall(game.turn());
        StallStep trading = game.stall().current();
        assertFalse(trading.lowCash().cheapSellersToday());
        assertTrue(game.player().cheapSellerDay(game.turn()).isOk());
        assertEquals(Rejected.NOT_AVAILABLE, game.player().cheapSellerDay(game.turn()).reason());
        assertFalse(Play.state(sink).day().cheapSellersToday());
        game.stall().closeForTheDay(game.turn());
        game.stall().startNextDay(game.turn());
        assertTrue(Play.state(sink).day().cheapSellersToday());
        assertTrue(game.stall().current().lowCash().cheapSellersComing());
    }

    /** K10: a loan open, nothing to sell, and too little for any seller. Periyappa is still there. */
    @Test
    void k10_withALoanOpen_noStock_andLessThanAnySellerTakes_theLoanGrows() {
        RecordingSink sink = new RecordingSink();
        Game game = morning(5, 11, OWING, sink);
        StallStep stall = game.stall().current();
        assertFalse(stall.lowCash().canSendSellers(), "₹11 pays nobody");
        assertEquals(Rejected.NOT_AVAILABLE, game.player().cheapSellerDay(game.turn()).reason());
        assertTrue(stall.lowCash().canBorrow());
        StallStep lent = game.player().takeLoan(game.turn()).view();
        assertEquals(1_011, lent.cash());
        assertEquals(1_900, lent.loanLeft());
        assertNull(lent.lowCash());
    }

    /** With ₹12 a cheap-seller day works, so the open loan stays as it is: one at a time. */
    @Test
    void k10_whileASellerCanStillBePaid_theLoanStaysAsItIs() {
        RecordingSink sink = new RecordingSink();
        Game game = morning(5, 12, OWING, sink);
        StallStep stall = game.stall().current();
        assertTrue(stall.lowCash().canSendSellers());
        assertFalse(stall.lowCash().canBorrow());
        assertEquals(900, stall.lowCash().owed());
        assertEquals(Rejected.LOAN_OPEN, game.player().takeLoan(game.turn()).reason());
        assertNotNull(game.player().cheapSellerDay(game.turn()).view());
    }
}
