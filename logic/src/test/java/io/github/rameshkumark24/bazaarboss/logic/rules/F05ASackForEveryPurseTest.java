package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.auction.Lot;
import io.github.rameshkumark24.bazaarboss.logic.auction.LotFactory;
import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import org.junit.jupiter.api.Test;

/**
 * F5 since Phase 30j, from the owner's "why can't I buy; options are disabled": a player short of cash gets a small
 * sack they can bid on, and the peek ends when they've seen enough. Neither touches the lot once it's made (DR15).
 */
class F05ASackForEveryPurseTest {

    private static final AuctionTuning TUNING = Auctions.PACK.tuning().auction();
    private static final int MORNINGS = 1_000;

    @Test
    void f5_withFiveHundredRupees_everyMorningsFirstBidCanBeMade() {
        for (long cash : new long[] {500, 700, 1_000, 2_000}) {
            for (long seed = 1; seed <= MORNINGS; seed++) {
                Auction auction = open(cash, Rng.seeded(seed));
                assertTrue(auction.openingBid() <= cash, "seed " + seed + " with " + cash + ": " + auction.openingBid());
            }
        }
    }

    /** Most mornings a player who bids up to what the peek is worth wins, even with little: it isn't a show. */
    @Test
    void f5_aPlayerShortOfCash_oftenWins() {
        int won = 0;
        for (long seed = 1; seed <= MORNINGS; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = open(700, rng);
            while (auction.status().running()) {
                long next = AuctionRules.nextBid(auction, TUNING);
                if (auction.status() == AuctionStatus.BIDDING && !auction.playerLeads() && next <= 700) {
                    assertNull(AuctionRules.placeBid(auction, next, 700, 0, Auctions.PACK, rng));
                }
                AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
            }
            won += auction.playerLeads() ? 1 : 0;
        }
        assertTrue(won * 2 > MORNINGS, "won " + won + " of " + MORNINGS);
    }

    /** With cash enough the lot drawn is the lot that comes: a small sack is only for a purse that can't open it. */
    @Test
    void f5_withCashEnough_noLotIsChanged() {
        for (long seed = 1; seed <= 200; seed++) {
            Lot rich = LotFactory.make(Auctions.PACK, Auctions.RICH, Rng.seeded(seed));
            Lot richer = LotFactory.make(Auctions.PACK, Auctions.RICH * 10, Rng.seeded(seed));
            assertEquals(rich.items().get(0).itemDefId(), richer.items().get(0).itemDefId());
            assertEquals(rich.size(), richer.size());
        }
    }

    @Test
    void f5_startBidding_endsThePeek_andChangesNothingElse() {
        Rng rng = Rng.seeded(7);
        Auction auction = Auctions.open(rng);
        Lot lot = auction.lot();
        long opening = auction.openingBid();
        AuctionRules.pause(auction);
        assertEquals(Rejected.NOT_AVAILABLE, AuctionRules.startBidding(auction, Auctions.PACK, rng), "not under Pause");
        AuctionRules.resume(auction, Auctions.PACK, rng);
        assertNull(AuctionRules.startBidding(auction, Auctions.PACK, rng));
        assertEquals(AuctionStatus.BIDDING, auction.status());
        assertEquals(0, auction.peekRemainingMs());
        assertEquals(TUNING.countdownMs(), auction.countdownMs(), "the countdown starts in full");
        assertTrue(auction.lot() == lot, "the same lot (DR15)");
        assertEquals(opening, auction.openingBid());
        assertEquals(Rejected.NOT_AVAILABLE, AuctionRules.startBidding(auction, Auctions.PACK, rng), "once");
    }

    private static Auction open(long cash, Rng rng) {
        return AuctionRules.open(1, LotFactory.make(Auctions.PACK, cash, rng), Auctions.PACK, rng);
    }
}
