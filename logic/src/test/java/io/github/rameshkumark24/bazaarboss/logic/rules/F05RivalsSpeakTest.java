package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionResult;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.auction.RivalState;
import io.github.rameshkumark24.bazaarboss.logic.content.RivalDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** PRD F5: a rival dealer speaks when they bid, stop, win or lose, and gives nothing away (DR19; Phase 27). */
class F05RivalsSpeakTest {

    private static final long CASH = 1_000_000;
    private static final int MORNINGS = 60;

    /** While a rival leads, it's their words, at their bid's price, and their next bid's are other words. */
    @Test
    void aRivalWhoBids_namesTheirBid() {
        int bids = 0;
        int repeated = 0;
        for (long seed = 1; seed <= MORNINGS; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            assertNull(view(auction).said(), "nobody speaks at the peek");
            Auctions.toBidding(auction, rng);
            assertNull(view(auction).said(), "nor before the first bid");
            String lastLine = "";
            while (auction.status() == AuctionStatus.BIDDING) {
                if (AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng) != AuctionRules.Tick.RIVAL_BID) {
                    continue;
                }
                AuctionView.Said said = view(auction).said();
                RivalDef leader = Auctions.PACK.rival(auction.leader());
                assertEquals(leader.nameLineId(), said.speakerNameLineId());
                assertTrue(leader.lines(RivalDef.BIDS).contains(said.lineId()), said.lineId());
                assertEquals(auction.currentBid(), said.price());
                bids++;
                repeated += said.lineId().equals(lastLine) ? 1 : 0;
                lastLine = said.lineId();
            }
        }
        assertTrue(bids > MORNINGS, "they bid: " + bids);
        assertEquals(0, repeated, "no two bids running with the same words");
    }

    /** The player outbids everyone: a rival says so as they stop, once, and one who still bids doesn't. */
    @Test
    void aRivalWhoStops_saysSo_andNotAgainAtEveryBid() {
        int stopped = 0;
        for (long seed = 1; seed <= MORNINGS; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Auctions.toBidding(auction, rng);
            while (auction.status() == AuctionStatus.BIDDING) {
                if (AuctionRules.placeBid(auction, AuctionRules.nextBid(auction, Auctions.PACK.tuning().auction()),
                        CASH, 0, Auctions.PACK, rng) == null) {
                    AuctionView.Said said = view(auction).said();
                    if (said != null) {
                        assertTrue(said.lineId().startsWith(RivalDef.STOPS), said.lineId());
                        RivalState speaker = speaker(auction, said);
                        assertTrue(speaker.out(), "only one who has stopped says so");
                        stopped++;
                    }
                }
                AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
            }
        }
        assertTrue(stopped > MORNINGS / 2, "they said so: " + stopped);
        assertTrue(stopped < MORNINGS * 4, "and didn't go on saying it: " + stopped);
    }

    /** After the hammer the winner speaks, or one the player beat; nobody when nobody bid. */
    @Test
    void theResult_isTheWinnersWords_orTheBeatensOwn() {
        Set<String> beaten = new HashSet<>();
        for (long seed = 1; seed <= MORNINGS; seed++) {
            for (boolean playerBids : new boolean[] {false, true}) {
                Rng rng = Rng.seeded(seed);
                Auction auction = Auctions.open(rng);
                Auctions.toBidding(auction, rng);
                while (auction.status() == AuctionStatus.BIDDING) {
                    if (playerBids) {
                        AuctionRules.placeBid(auction, AuctionRules.nextBid(auction, Auctions.PACK.tuning().auction()),
                                CASH, 0, Auctions.PACK, rng);
                    }
                    AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
                }
                AuctionResult result = AuctionResult.of(auction, Auctions.PACK);
                AuctionView.Said said = result.said();
                if (result.winner() == AuctionView.Leader.NOBODY) {
                    assertNull(said);
                    continue;
                }
                assertNotNull(said);
                assertTrue(said.lineId().startsWith(result.playerWon() ? RivalDef.LOSES : RivalDef.WINS), said.lineId());
                if (result.playerWon()) {
                    beaten.add(said.lineId());
                } else {
                    assertEquals(result.winnerNameLineId(), said.speakerNameLineId());
                }
            }
        }
        assertTrue(beaten.size() >= 1, "the player won some: " + beaten);
    }

    /** What they say comes from the auction as it stands: a reopened one reads the same (F5; F15). */
    @Test
    void theSameAuction_saysTheSame() {
        Rng rng = Rng.seeded(5);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        while (AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng) != AuctionRules.Tick.RIVAL_BID) {
            assertEquals(AuctionStatus.BIDDING, auction.status());
        }
        String said = view(auction).said().lineId();
        AuctionRules.pause(auction);
        assertEquals(said, view(auction).said().lineId());
        AuctionRules.resume(auction, Auctions.PACK, rng);
        assertEquals(said, view(auction).said().lineId());
    }

    private static RivalState speaker(Auction auction, AuctionView.Said said) {
        for (RivalState rival : auction.rivals()) {
            if (Auctions.PACK.rival(rival.rivalDefId()).nameLineId().equals(said.speakerNameLineId())) {
                return rival;
            }
        }
        throw new AssertionError("nobody here is " + said.speakerNameLineId());
    }

    private static AuctionView view(Auction auction) {
        return AuctionView.of(auction, Auctions.PACK, CASH, 0);
    }
}
