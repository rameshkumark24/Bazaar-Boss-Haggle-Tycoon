package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import org.junit.jupiter.api.Test;

/**
 * HE-4: the player can't outbid themselves. While they lead, a bid is refused ("leading"), and every bid button
 * says so: "You lead". A double tap bids once.
 */
class He04ThePlayerCantOutbidThemselvesTest {

    private static final AuctionTuning TUNING = Auctions.PACK.tuning().auction();

    @Test
    void he04_aBidTwiceInARow_theSecondIsRefused_andThePriceIsTheFirst() {
        Rng rng = Rng.seeded(4);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        long first = AuctionRules.nextBid(auction, TUNING);
        assertEquals(null, AuctionRules.placeBid(auction, first, 1_000_000, 0, Auctions.PACK, rng));
        assertEquals(Rejected.LEADING, AuctionRules.placeBid(auction, first + TUNING.bidStep(0), 1_000_000, 0,
                Auctions.PACK, rng));
        assertEquals(first, auction.currentBid(), "the extra was never bid");
    }

    @Test
    void he04_whileLeading_everyBidButtonSaysYouLead() {
        Rng rng = Rng.seeded(5);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        AuctionRules.placeBid(auction, auction.openingBid(), 1_000_000, 0, Auctions.PACK, rng);
        AuctionView view = AuctionView.of(auction, Auctions.PACK, 1_000_000, 0);
        assertEquals(AuctionView.Leader.PLAYER, view.leader());
        for (AuctionView.Bid bid : view.bids()) {
            assertEquals(Rejected.LEADING, bid.refusal());
        }
    }
}
