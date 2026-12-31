package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.RivalDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * After the hammer (PRD F5 AC4; TRD §5.2): who won and at what price, or that nobody bid, and every rival's estimate
 * of the lot, whoever won (DR19). A won lot went into the godown (Phase 17, until the Reveal of Phase 18).
 */
public final class AuctionResult {

    private final AuctionView.Leader winner;
    private final String winnerNameLineId;
    private final AuctionView.Said said;
    private final long price;
    private final int lotSize;
    private final List<Estimate> estimates;

    private AuctionResult(AuctionView.Leader winner, String winnerNameLineId, AuctionView.Said said, long price, int lotSize,
            List<Estimate> estimates) {
        this.winner = winner;
        this.winnerNameLineId = winnerNameLineId;
        this.said = said;
        this.price = price;
        this.lotSize = lotSize;
        this.estimates = Collections.unmodifiableList(new ArrayList<>(estimates));
    }

    public static AuctionResult of(Auction auction, ContentPack pack) {
        Check.arg(auction.status() == AuctionStatus.SOLD, "a result comes after the hammer");
        List<Estimate> estimates = new ArrayList<>();
        for (RivalState rival : auction.rivals()) {
            RivalDef def = pack.rival(rival.rivalDefId());
            estimates.add(new Estimate(def.id(), def.nameLineId(), rival.estimate()));
        }
        if (Auction.NOBODY.equals(auction.leader())) {
            return new AuctionResult(AuctionView.Leader.NOBODY, null, null, 0, auction.lot().size(), estimates);
        }
        AuctionView.Said said = RivalWords.sold(auction, pack);
        if (auction.playerLeads()) {
            return new AuctionResult(AuctionView.Leader.PLAYER, null, said, auction.currentBid(),
                    auction.lot().size(), estimates);
        }
        return new AuctionResult(AuctionView.Leader.RIVAL, pack.rival(auction.leader()).nameLineId(), said,
                auction.currentBid(), auction.lot().size(), estimates);
    }

    /** {@link AuctionView.Leader#NOBODY} when nobody bid: the lot went unsold. */
    public AuctionView.Leader winner() {
        return winner;
    }

    public boolean playerWon() {
        return winner == AuctionView.Leader.PLAYER;
    }

    /** The winning rival's name line; null otherwise. */
    public String winnerNameLineId() {
        return winnerNameLineId;
    }

    /** What a rival says about it: the winner, or one the player beat; null when nobody bid (Phase 27). */
    public AuctionView.Said said() {
        return said;
    }

    /** What the lot went for; 0 when nobody bid. */
    public long price() {
        return price;
    }

    /** How many items the lot held: a won lot's went into the godown. */
    public int lotSize() {
        return lotSize;
    }

    /** Each rival's estimate of the lot, in their order (DR19). */
    public List<Estimate> estimates() {
        return estimates;
    }

    /** One rival's estimate. */
    public static final class Estimate {
        private final String rivalDefId;
        private final String nameLineId;
        private final long estimate;

        Estimate(String rivalDefId, String nameLineId, long estimate) {
            this.rivalDefId = rivalDefId;
            this.nameLineId = nameLineId;
            this.estimate = estimate;
        }

        public String rivalDefId() {
            return rivalDefId;
        }

        public String nameLineId() {
            return nameLineId;
        }

        public long estimate() {
            return estimate;
        }
    }
}
