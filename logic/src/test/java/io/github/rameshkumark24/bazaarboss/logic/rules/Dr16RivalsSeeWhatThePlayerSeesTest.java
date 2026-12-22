package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.Lot;
import io.github.rameshkumark24.bazaarboss.logic.auction.LotFactory;
import io.github.rameshkumark24.bazaarboss.logic.auction.RivalState;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.ItemFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * DR16: rivals see what the player sees. A rival's budget and estimate come from the peek alone, never the hidden
 * items or the player's cash; a rival never bids past their budget, and never while the game is paused.
 */
class Dr16RivalsSeeWhatThePlayerSeesTest {

    private static final Tuning.Auction TUNING = Auctions.PACK.tuning().auction();

    /** Two lots that differ only in what the peek doesn't show: the same budgets and estimates, draw for draw. */
    @Test
    void dr16_aRivalsEstimate_readsOnlyThePeek_neverTheHiddenItems() {
        for (long seed = 1; seed <= 100; seed++) {
            Lot lot = LotFactory.make(Auctions.PACK, Rng.seeded(seed));
            Lot other = hiddenItemsSwapped(lot, seed);
            Auction one = AuctionRules.open(1, lot, Auctions.PACK, Rng.seeded(seed * 7));
            Auction two = AuctionRules.open(1, other, Auctions.PACK, Rng.seeded(seed * 7));
            for (int r = 0; r < one.rivals().size(); r++) {
                RivalState a = one.rivals().get(r);
                RivalState b = two.rivals().get(r);
                assertEquals(a.estimate(), b.estimate(), "seed " + seed + ": the hidden items change no estimate");
                assertEquals(a.budget(), b.budget());
            }
            assertEquals(one.openingBid(), two.openingBid());
        }
    }

    @Test
    void dr16_aRivalNeverBidsPastTheirBudget() {
        int rivalBids = 0;
        for (long seed = 1; seed <= 300; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Auctions.toBidding(auction, rng);
            for (int i = 0; i < 100_000; i++) {
                AuctionRules.Tick tick = AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
                if (tick == AuctionRules.Tick.RIVAL_BID) {
                    rivalBids++;
                    RivalState leader = auction.rival(auction.leader());
                    assertTrue(auction.currentBid() <= leader.budget(), "seed " + seed + ": ₹"
                            + auction.currentBid() + " past " + leader.rivalDefId() + "'s ₹" + leader.budget());
                }
                if (tick == AuctionRules.Tick.HAMMER) {
                    break;
                }
            }
        }
        assertTrue(rivalBids > 1_000, "rivals bid: " + rivalBids);
    }

    /** The player's cash only refuses the player's own bid: the rivals answer a bid the same, rich or poor. */
    @Test
    void dr16_aRivalNeverSeesThePlayersCash() {
        for (long seed = 1; seed <= 100; seed++) {
            assertEquals(bidsAfterOneOfOurs(seed, true), bidsAfterOneOfOurs(seed, false), "seed " + seed);
        }
    }

    @Test
    void dr16_paused_noRivalBids_andNothingMoves() {
        for (long seed = 1; seed <= 50; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Auctions.toBidding(auction, rng);
            AuctionRules.pause(auction);
            long price = auction.currentBid();
            int countdown = auction.countdownMs();
            for (int i = 0; i < 600; i++) {
                assertEquals(AuctionRules.Tick.NOTHING, AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng));
            }
            assertEquals(price, auction.currentBid(), "seed " + seed);
            assertEquals(Auction.NOBODY, auction.leader());
            assertEquals(countdown, auction.countdownMs());
        }
    }

    /** @param poor the player has exactly the bid, and not a rupee more; else a fortune */
    private static List<String> bidsAfterOneOfOurs(long seed, boolean poor) {
        Rng rng = Rng.seeded(seed);
        Auction auction = Auctions.open(rng);
        Auctions.toBidding(auction, rng);
        long bid = AuctionRules.nextBid(auction, TUNING);
        assertEquals(null, AuctionRules.placeBid(auction, bid, poor ? bid : 1_000_000, 0, Auctions.PACK, rng));
        List<String> bids = new ArrayList<>();
        for (int i = 0; i < 100_000; i++) {
            AuctionRules.Tick tick = AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
            if (tick == AuctionRules.Tick.RIVAL_BID) {
                bids.add(auction.leader() + " " + auction.currentBid() + " at tick " + i);
            }
            if (tick == AuctionRules.Tick.HAMMER) {
                break;
            }
        }
        return bids;
    }

    private static Lot hiddenItemsSwapped(Lot lot, long seed) {
        List<OfferedItem> items = new ArrayList<>(lot.items());
        Rng rng = Rng.seeded(seed + 10_000);
        for (int i = 0; i < items.size(); i++) {
            if (!lot.peekIndices().contains(i)) {
                ItemDef other = Auctions.PACK.items().get(rng.nextInt(Auctions.PACK.items().size()));
                items.set(i, ItemFactory.make(other, true, rng));
            }
        }
        return new Lot(items, lot.peekIndices());
    }
}
