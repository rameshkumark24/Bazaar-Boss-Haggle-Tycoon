package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import org.junit.jupiter.api.Test;

/**
 * HE-6: (a) a bid and the countdown's last tick in one frame: taps come before the tick, so the bid counts and the
 * countdown starts again. (b) A resumed auction starts its countdown again in full, so it never ends as it resumes.
 */
class He06TheHammersFrameTest {

    private static final AuctionTuning TUNING = Auctions.PACK.tuning().auction();

    @Test
    void he06a_aBidThenTheLastTickInOneFrame_theBidCounts() {
        int checked = 0;
        for (long seed = 1; seed <= 100; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Auctions.toBidding(auction, rng);
            while (auction.status() == AuctionStatus.BIDDING && auction.countdownMs() > Auctions.TICK) {
                AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
            }
            if (auction.status() != AuctionStatus.BIDDING || auction.playerLeads()) {
                continue;
            }
            long bid = AuctionRules.nextBid(auction, TUNING);
            assertEquals(null, AuctionRules.placeBid(auction, bid, 1_000_000, 0, Auctions.PACK, rng));
            AuctionRules.Tick tick = AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
            assertTrue(tick != AuctionRules.Tick.HAMMER, "seed " + seed + ": the bid started the countdown again");
            assertEquals(bid, auction.currentBid());
            assertTrue(auction.playerLeads());
            checked++;
        }
        assertTrue(checked > 50, checked + " seeds reached the last tick");
    }

    @Test
    void he06b_aResumedAuction_startsItsCountdownAgainInFull() {
        for (long seed = 1; seed <= 50; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Auctions.toBidding(auction, rng);
            while (auction.status() == AuctionStatus.BIDDING && auction.countdownMs() > 300) {
                AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
            }
            if (auction.status() != AuctionStatus.BIDDING) {
                continue;
            }
            AuctionRules.pause(auction);
            AuctionRules.resume(auction, Auctions.PACK, rng);
            assertEquals(TUNING.countdownMs(), auction.countdownMs(), "seed " + seed);
            assertEquals(AuctionRules.Tick.NOTHING, AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng));
        }
    }

    /** The peek goes on where it stopped: pausing it never gives the player more of it (HE-11). */
    @Test
    void aResumedPeek_goesOnWhereItStopped() {
        Rng rng = Rng.seeded(9);
        Auction auction = Auctions.open(rng);
        for (int i = 0; i < 30; i++) {
            AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
        }
        AuctionRules.pause(auction);
        AuctionRules.resume(auction, Auctions.PACK, rng);
        assertEquals(TUNING.peekMs() - 3_000, auction.peekRemainingMs());
    }
}
