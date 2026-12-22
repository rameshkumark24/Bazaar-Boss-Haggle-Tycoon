package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * HE-8, the bidding half (Phase 17): the godown's limit is soft (PRD §7.6). At or over it, the bid buttons say
 * "Godown full"; under it, the player bids, and a won lot may push the godown past it (the game's test).
 */
class He08TheGodownLimitTest {

    private static final int LIMIT = Auctions.PACK.tuning().godownLimit();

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

    /** The buying half (Phase 18): at the limit a seller's price can't be offered or taken, and the view says why. */
    @Test
    void he08_atTheLimit_nothingIsBoughtFromASeller() {
        RecordingSink sink = new RecordingSink();
        Saves.newGame(1, sink);
        byte[] save = sink.last();
        Game full = Saves.resume(Saves.withStockOf(save, LIMIT), sink);
        HaggleView view = full.haggle().current().haggle();
        assertTrue(view.buying());
        assertTrue(view.godownFull());
        assertFalse(view.acceptAvailable());
        assertFalse(view.offerAvailable());
        for (HaggleView.Quick chip : view.quick()) {
            assertFalse(chip.enabled());
            assertEquals(Rejected.GODOWN_FULL, full.haggle().quick(full.turn(), chip).reason());
        }
        assertEquals(Rejected.GODOWN_FULL, full.haggle().accept(full.turn()).reason());
        assertEquals(Rejected.GODOWN_FULL, full.haggle().offer(full.turn(), view.priceOnTable()).reason());
        assertTrue(full.haggle().walkAway(full.turn()).isOk(), "they can always leave");
        HaggleView room = Saves.resume(Saves.withStockOf(save, LIMIT - 1), sink).haggle().current().haggle();
        assertFalse(room.godownFull(), "59 of 60 still buys");
        assertTrue(room.acceptAvailable());
    }

    /** Selling makes room, so a full godown never stops it. */
    @Test
    void he08_atTheLimit_sellingGoesOn() {
        for (long seed = 1; seed <= 60; seed++) {
            RecordingSink sink = new RecordingSink();
            Play.atTheStall(seed, sink);
            Visit buyer = Play.waitingBuyer(Play.state(sink));
            if (buyer == null) {
                continue;
            }
            Game full = Saves.resume(Saves.withStockOf(sink.last(), LIMIT + 3), sink);
            full.stall().serve(full.turn(), buyer.id());
            HaggleView view = full.haggle().current().haggle();
            assertFalse(view.buying());
            assertFalse(view.godownFull());
            assertTrue(full.haggle().accept(full.turn()).isOk());
            return;
        }
        throw new AssertionError("no seed from 1 to 60 brought a buyer");
    }
}
