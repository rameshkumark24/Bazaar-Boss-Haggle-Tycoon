package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.Auctions;
import org.junit.jupiter.api.Test;

/**
 * HE-5: a frame stall never skips the countdown. {@code core} clamps a frame's time to 100 ms; {@code logic} refuses
 * a larger step, so a 2 s stall arrives as one 100 ms tick and the countdown moves 100 ms (Phase 16 measured it).
 */
class He05AStallSlowsTheAuctionTest {

    @Test
    void he05_aStepPast100ms_isRefused() {
        Rng rng = Rng.seeded(1);
        Auction auction = Auctions.open(rng);
        assertThrows(IllegalArgumentException.class,
                () -> AuctionRules.tick(auction, AuctionRules.MAX_STEP_MS + 1, Auctions.PACK, rng));
        assertThrows(IllegalArgumentException.class, () -> AuctionRules.tick(auction, -1, Auctions.PACK, rng));
    }

    /** With under a second left, the stalled frame's clamped tick leaves the auction running. */
    @Test
    void he05_aStalledFramesTick_movesTheCountdown100ms_neverToTheHammer() {
        for (long seed = 1; seed <= 100; seed++) {
            Rng rng = Rng.seeded(seed);
            Auction auction = Auctions.open(rng);
            Auctions.toBidding(auction, rng);
            AuctionRules.placeBid(auction, auction.openingBid(), 1_000_000, 0, Auctions.PACK, rng);
            while (auction.status() == AuctionStatus.BIDDING && auction.countdownMs() > 600) {
                AuctionRules.tick(auction, Auctions.TICK, Auctions.PACK, rng);
            }
            if (auction.status() != AuctionStatus.BIDDING) {
                continue;
            }
            int before = auction.countdownMs();
            AuctionRules.Tick tick = AuctionRules.tick(auction, AuctionRules.MAX_STEP_MS, Auctions.PACK, rng);
            if (tick == AuctionRules.Tick.NOTHING) {
                assertEquals(before - 100, auction.countdownMs(), "seed " + seed);
                assertEquals(AuctionStatus.BIDDING, auction.status());
            }
        }
    }
}
