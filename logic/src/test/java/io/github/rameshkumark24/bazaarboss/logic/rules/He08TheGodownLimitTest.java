package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import org.junit.jupiter.api.Test;

/**
 * HE-8, the bidding half (Phase 17): the godown's limit is soft (PRD §7.6). At or over it, the bid buttons say
 * "Godown full"; under it, the player bids, and a won lot may push the godown past it (the game's test).
 */
class He08TheGodownLimitTest {

    private static final int LIMIT = Auctions.PACK.tuning().auction().godownLimit();

    @Test
    void he08_atTheLimit_noBid_andTheButtonsSayGodownFull() {
        Rng rng = Rng.seeded(8);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        assertEquals(Rejected.GODOWN_FULL, AuctionRules.placeBid(auction, auction.openingBid(), 1_000_000, LIMIT,
                Auctions.PACK, rng));
        for (AuctionView.Bid bid : AuctionView.of(auction, Auctions.PACK, 1_000_000, LIMIT).bids()) {
            assertEquals(Rejected.GODOWN_FULL, bid.refusal());
        }
        assertEquals(null, AuctionRules.placeBid(auction, auction.openingBid(), 1_000_000, LIMIT - 2,
                Auctions.PACK, rng), "58 of 60 bids, and a lot of up to 5 may take it past 60");
    }
}
