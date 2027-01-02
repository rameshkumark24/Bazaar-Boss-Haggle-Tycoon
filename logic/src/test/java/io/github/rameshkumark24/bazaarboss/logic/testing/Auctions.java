package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.auction.Lot;
import io.github.rameshkumark24.bazaarboss.logic.auction.LotFactory;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;

/** Auctions for tests of the auction's rules (PRD F5): opened on the real pack, and run tick by tick. */
public final class Auctions {

    public static final ContentPack PACK = Packs.slice();
    /** A tick's most (HE-5), as {@code core} sends during a smooth frame or a stalled one. */
    public static final int TICK = AuctionRules.MAX_STEP_MS;
    /** More cash than any lot opens at: the lot drawn is the lot that comes. */
    public static final long RICH = 1_000_000;

    private Auctions() {
    }

    /** A morning's auction on this seed: its lot and its rivals drawn from the one Rng, as the game does. */
    public static Auction open(Rng rng) {
        Lot lot = LotFactory.make(PACK, RICH, rng);
        return AuctionRules.open(1, lot, PACK, rng);
    }

    /** Ticks until the peek ends and bidding opens. */
    public static void toBidding(Auction auction, Rng rng) {
        for (int i = 0; i < 1_000 && auction.status() == AuctionStatus.PEEK; i++) {
            AuctionRules.tick(auction, TICK, PACK, rng);
        }
        if (auction.status() != AuctionStatus.BIDDING) {
            throw new AssertionError("bidding never opened: " + auction.status());
        }
    }

    /** Ticks with nobody but the rivals bidding, until the hammer. Returns how many ticks it took. */
    public static int toHammer(Auction auction, Rng rng) {
        for (int i = 0; i < 100_000; i++) {
            if (AuctionRules.tick(auction, TICK, PACK, rng) == AuctionRules.Tick.HAMMER) {
                return i + 1;
            }
        }
        throw new AssertionError("the hammer never fell");
    }
}
