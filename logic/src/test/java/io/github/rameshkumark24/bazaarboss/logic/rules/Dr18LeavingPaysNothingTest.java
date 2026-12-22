package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import org.junit.jupiter.api.Test;

/**
 * DR18: leaving an auction (the screen asks first) means not winning, and nothing is paid. Here, the rules: from the
 * peek or the bidding, leaving ends it, even while leading, and nothing moves after. The game's test checks the cash.
 */
class Dr18LeavingPaysNothingTest {

    @Test
    void dr18_leavingDuringThePeek_endsIt() {
        Rng rng = Rng.seeded(1);
        Auction auction = Auctions.open(rng);
        assertEquals(null, AuctionRules.leave(auction));
        assertEquals(AuctionStatus.LEFT, auction.status());
        assertEquals(AuctionRules.Tick.NOTHING, AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng));
    }

    @Test
    void dr18_leavingWhileLeading_winsNothing_andNoBidAfter() {
        Rng rng = Rng.seeded(2);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        assertEquals(null, AuctionRules.placeBid(auction, auction.openingBid(), 1_000_000, 0, Auctions.PACK, rng));
        assertEquals(null, AuctionRules.leave(auction));
        assertEquals(AuctionStatus.LEFT, auction.status(), "not sold: the player doesn't win it");
        for (int i = 0; i < 200; i++) {
            assertEquals(AuctionRules.Tick.NOTHING, AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng));
        }
        assertEquals(Rejected.NOT_AVAILABLE, AuctionRules.placeBid(auction, auction.currentBid() + 50, 1_000_000, 0,
                Auctions.PACK, rng));
    }

    @Test
    void dr18_afterTheHammer_thereIsNothingToLeave() {
        Rng rng = Rng.seeded(3);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        Auctions.toHammer(auction, rng);
        assertEquals(Rejected.NOT_AVAILABLE, AuctionRules.leave(auction));
        assertEquals(AuctionStatus.SOLD, auction.status());
    }
}
