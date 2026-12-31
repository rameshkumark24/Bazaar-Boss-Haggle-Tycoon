package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.RivalDef;
import java.util.List;

/**
 * Which rival speaks at the auction, and which of their lines (PRD F5; Phase 27): the one who acted last. It comes
 * from the auction as it stands, never from chance or from anything kept, so a reopened auction reads the same and
 * the save holds nothing new. A line never says what the lot is worth, what they have or what they'll do next: a
 * rival doesn't bluff (F5), and their estimate waits for the hammer (DR19).
 */
final class RivalWords {

    private RivalWords() {
    }

    /** While it runs: the leader names their bid, or one who has just stopped says so; null when nobody has acted. */
    static AuctionView.Said bidding(Auction auction, ContentPack pack) {
        if (auction.status() != AuctionStatus.BIDDING || Auction.NOBODY.equals(auction.leader())) {
            return null;
        }
        if (!auction.playerLeads()) {
            // By the steps bid so far, so a rival's next bid takes another of their lines.
            long steps = (auction.currentBid() - auction.openingBid()) / pack.tuning().auction().bidStep(0);
            return line(pack.rival(auction.leader()), RivalDef.BIDS, auction.lotSeq() + steps, auction);
        }
        RivalDef stopped = justStopped(auction, pack);
        return stopped == null ? null : line(stopped, RivalDef.STOPS, auction.lotSeq(), auction);
    }

    /** After the hammer: the rival who won, or one of those the player beat; null when nobody bid. */
    static AuctionView.Said sold(Auction auction, ContentPack pack) {
        if (Auction.NOBODY.equals(auction.leader())) {
            return null;
        }
        if (!auction.playerLeads()) {
            return line(pack.rival(auction.leader()), RivalDef.WINS, auction.lotSeq(), auction);
        }
        int rivals = auction.rivals().size();
        RivalDef beaten = pack.rival(auction.rivals().get((int) (auction.lotSeq() % rivals)).rivalDefId());
        return line(beaten, RivalDef.LOSES, auction.lotSeq() / rivals, auction);
    }

    /**
     * The rival who has just stopped, or null: they'd have paid the price before the player's bid, at most the largest
     * step below it. So they don't say it again at every later bid. Prices only rise, so of two the one who'd have
     * paid more stopped later.
     */
    private static RivalDef justStopped(Auction auction, ContentPack pack) {
        AuctionTuning tuning = pack.tuning().auction();
        RivalDef last = null;
        long most = auction.currentBid() - tuning.bidStep(tuning.bidStepCount() - 1) - 1;
        for (RivalState rival : auction.rivals()) {
            RivalDef def = pack.rival(rival.rivalDefId());
            long limit = AuctionRules.limit(rival, def);
            if (rival.out() && limit > most) {
                most = limit;
                last = def;
            }
        }
        return last;
    }

    private static AuctionView.Said line(RivalDef who, String moment, long turn, Auction auction) {
        List<String> lines = who.lines(moment);
        return new AuctionView.Said(who.nameLineId(), lines.get((int) Math.floorMod(turn, (long) lines.size())),
                auction.currentBid());
    }
}
