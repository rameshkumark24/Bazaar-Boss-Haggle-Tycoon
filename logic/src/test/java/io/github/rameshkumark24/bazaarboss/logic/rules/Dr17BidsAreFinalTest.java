package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import org.junit.jupiter.api.Test;

/**
 * DR17: bids are final. A bid can't be taken back, a new one must beat the current one, the player can't bid while
 * leading (HE-4's test has the buttons), never past their cash (§7.6), and when the countdown ends the highest bid
 * wins.
 */
class Dr17BidsAreFinalTest {

    private static final AuctionTuning TUNING = Auctions.PACK.tuning().auction();
    private static final long RICH = 1_000_000;

    @Test
    void dr17_aNewBidMustBeatTheCurrentOne_inWholeSteps() {
        Rng rng = Rng.seeded(17);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        long next = AuctionRules.nextBid(auction, TUNING);
        assertEquals(auction.openingBid(), next, "the first bid is at least the opening bid");
        assertEquals(Rejected.TOO_LOW, AuctionRules.placeBid(auction, next - TUNING.bidStep(0), RICH, 0,
                Auctions.PACK, rng));
        assertEquals(Rejected.OFF_GRID, AuctionRules.placeBid(auction, next + 1, RICH, 0, Auctions.PACK, rng));
        assertEquals(null, AuctionRules.placeBid(auction, next, RICH, 0, Auctions.PACK, rng));
        assertEquals(next, auction.currentBid());
        assertEquals(Auction.PLAYER, auction.leader());
    }

    @Test
    void dr17_neverPastTheCash() {
        Rng rng = Rng.seeded(18);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        long next = AuctionRules.nextBid(auction, TUNING);
        assertEquals(Rejected.OVER_CASH, AuctionRules.placeBid(auction, next, next - 1, 0, Auctions.PACK, rng));
        assertEquals(null, AuctionRules.placeBid(auction, next, next, 0, Auctions.PACK, rng), "all of it is fine");
    }

    /** Nothing takes a bid back: through bids, ticks and the hammer, the price only rises. */
    @Test
    void dr17_thePriceOnlyRises_andTheHighestBidWinsAtTheHammer() {
        for (long seed = 1; seed <= 200; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Auctions.toBidding(auction, rng);
            long last = auction.currentBid();
            String lastBidder = auction.leader();
            for (int i = 0; i < 100_000 && auction.status() == AuctionStatus.BIDDING; i++) {
                if (i % 37 == 0 && !auction.playerLeads()) {
                    AuctionRules.placeBid(auction, AuctionRules.nextBid(auction, TUNING), 4_000, 0, Auctions.PACK,
                            rng);
                }
                AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
                assertTrue(auction.currentBid() >= last, "seed " + seed + ": the price fell");
                // The first bid is at the opening price: the leader changes, the price doesn't.
                if (auction.currentBid() > last || !auction.leader().equals(lastBidder)) {
                    lastBidder = auction.leader();
                }
                last = auction.currentBid();
            }
            assertEquals(AuctionStatus.SOLD, auction.status());
            assertEquals(lastBidder, auction.leader(), "seed " + seed + ": the last, highest bid wins");
        }
    }

    @Test
    void dr17_noBidDuringThePeek() {
        Rng rng = Rng.seeded(19);
        Auction auction = Auctions.open(rng);
        assertEquals(Rejected.NOT_AVAILABLE, AuctionRules.placeBid(auction, auction.openingBid(), RICH, 0,
                Auctions.PACK, rng), "the peek is for looking (F5 AC1)");
    }
}
