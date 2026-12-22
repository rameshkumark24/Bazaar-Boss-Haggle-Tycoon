package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionResult;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

/**
 * DR19: after every auction, every rival's estimate is shown, whoever won; before the hammer, none is (PRD §7.8).
 */
class Dr19EstimatesAfterTheHammerTest {

    @Test
    void dr19_theResultShowsEveryRivalsEstimate_whoeverWon() {
        int playerWins = 0;
        int rivalWins = 0;
        for (long seed = 1; seed <= 100; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Auctions.toBidding(auction, rng);
            if (seed % 2 == 0) {
                bidUntilItsTheirs(auction, rng);
            } else {
                Auctions.toHammer(auction, rng);
            }
            AuctionResult result = AuctionResult.of(auction, Auctions.PACK);
            assertEquals(auction.rivals().size(), result.estimates().size(), "seed " + seed);
            for (int r = 0; r < auction.rivals().size(); r++) {
                assertEquals(auction.rivals().get(r).rivalDefId(), result.estimates().get(r).rivalDefId());
                assertEquals(auction.rivals().get(r).estimate(), result.estimates().get(r).estimate());
            }
            playerWins += result.playerWon() ? 1 : 0;
            rivalWins += result.winner() == AuctionView.Leader.RIVAL ? 1 : 0;
        }
        assertFalse(playerWins == 0 || rivalWins == 0, "both kinds of ending: " + playerWins + " / " + rivalWins);
    }

    /** The player answers every bid until the hammer: with this much cash, the lot is theirs. */
    private static void bidUntilItsTheirs(Auction auction, Rng rng) {
        do {
            if (!auction.playerLeads()) {
                AuctionRules.placeBid(auction, AuctionRules.nextBid(auction, Auctions.PACK.tuning().auction()),
                        1_000_000, 0, Auctions.PACK, rng);
            }
        } while (AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng) != AuctionRules.Tick.HAMMER);
    }

    @Test
    void dr19_beforeTheHammer_thereIsNoResult_andTheViewHasNoEstimate() {
        Rng rng = Rng.seeded(5);
        Auction auction = Auctions.open(rng);
        assertThrows(IllegalArgumentException.class, () -> AuctionResult.of(auction, Auctions.PACK));
        for (Method method : AuctionView.class.getMethods()) {
            assertFalse(method.getName().toLowerCase(java.util.Locale.ROOT).contains("estimate"),
                    "the running auction's view has no estimate: " + method.getName());
        }
        for (Method method : AuctionView.Rival.class.getMethods()) {
            assertFalse(method.getName().toLowerCase(java.util.Locale.ROOT).contains("estimate")
                    || method.getName().toLowerCase(java.util.Locale.ROOT).contains("budget"), method.getName());
        }
    }
}
