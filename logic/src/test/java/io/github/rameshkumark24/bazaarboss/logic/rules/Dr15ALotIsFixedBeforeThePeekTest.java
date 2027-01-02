package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.Lot;
import io.github.rameshkumark24.bazaarboss.logic.auction.LotFactory;
import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * DR15: a lot is fixed before the peek, and never changes after it: not with the bids, and not with how well the
 * player is doing. {@code LotFactory.make} reads only the pack and the draws, never the player's cash or progress.
 */
class Dr15ALotIsFixedBeforeThePeekTest {

    @Test
    void dr15_theSameDrawsMakeTheSameLot() {
        for (long seed = 1; seed <= 200; seed++) {
            assertEquals(describe(LotFactory.make(Auctions.PACK, Auctions.RICH, Rng.seeded(seed))),
                    describe(LotFactory.make(Auctions.PACK, Auctions.RICH, Rng.seeded(seed))), "seed " + seed);
        }
    }

    @Test
    void dr15_aLotHoldsItsSize_andThePeekShowsPartOfIt_eachItemAsOftenAsAnother() {
        AuctionTuning tuning = Auctions.PACK.tuning().auction();
        int[] shownAt = new int[tuning.lotMax()];
        int[] sizes = new int[tuning.lotMax() + 1];
        for (long seed = 1; seed <= 3_000; seed++) {
            Lot lot = LotFactory.make(Auctions.PACK, Auctions.RICH, Rng.seeded(seed));
            assertTrue(lot.size() >= tuning.lotMin() && lot.size() <= tuning.lotMax(), "seed " + seed);
            assertEquals(tuning.peekShown(), lot.peekIndices().size(), "the peek shows part of the lot, never all");
            sizes[lot.size()]++;
            for (int index : lot.peekIndices()) {
                shownAt[index]++;
            }
        }
        for (int size = tuning.lotMin(); size <= tuning.lotMax(); size++) {
            assertTrue(sizes[size] > 700, "each size is drawn: " + size + " came " + sizes[size] + " times");
        }
        assertTrue(shownAt[0] > 1_000 && shownAt[1] > 1_000 && shownAt[2] > 1_000, "every place is peeked at");
    }

    /** Through the peek, the player's bid, the rivals' and the hammer, the lot is the one made at the start. */
    @Test
    void dr15_theLotNeverChanges_throughThePeekTheBidsAndTheHammer() {
        for (long seed = 1; seed <= 100; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Lot lot = auction.lot();
            String before = describe(lot);
            Auctions.toBidding(auction, rng);
            assertEquals(null, AuctionRules.placeBid(auction, AuctionRules.nextBid(auction,
                    Auctions.PACK.tuning().auction()), 1_000_000, 0, Auctions.PACK, rng));
            Auctions.toHammer(auction, rng);
            assertTrue(auction.lot() == lot, "the same lot");
            assertEquals(before, describe(auction.lot()), "seed " + seed);
        }
    }

    private static String describe(Lot lot) {
        List<String> parts = new ArrayList<>();
        for (OfferedItem item : lot.items()) {
            parts.add(item.itemDefId() + "/" + item.condition() + "/" + item.giveawayClueId() + "/" + item.cluesSeen());
        }
        return parts + " peek " + lot.peekIndices();
    }
}
