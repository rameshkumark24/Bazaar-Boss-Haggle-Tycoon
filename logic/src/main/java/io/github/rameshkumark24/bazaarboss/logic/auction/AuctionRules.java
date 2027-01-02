package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.content.AuctionTuning;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.RivalDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The morning auction's rules (PRD F5, DR15–DR19; LLD §2.4, §6 row 3). The rivals see only the peek: their budget
 * and their estimate of the lot are fixed from it when the auction opens, and they bid from those, their risk and
 * their favourite categories alone (DR16). Bids only rise and can't be taken back; the player can't bid while
 * leading, past their cash, or with the godown at its limit (DR17, HE-4, HE-8). Each tick moves the auction by at
 * most 100 ms, so a stalled frame slows it and never skips to the hammer (HE-5). A paused auction stands still,
 * and starts its countdown again in full when it resumes (F5 AC8, HE-6). Leaving pays nothing (DR18).
 */
public final class AuctionRules {

    /** The most a tick moves the auction (HE-5): {@code core} clamps the frame's time to it. */
    public static final int MAX_STEP_MS = 100;

    /** What a tick changed, so the game knows when to commit. */
    public enum Tick {
        /** Only the clock moved: nothing to save (TRD §4.5). */
        NOTHING,
        /** The peek ended, and bidding opened. */
        BIDDING_OPENED,
        /** A rival bid. */
        RIVAL_BID,
        /** The countdown ran out: the hammer fell. */
        HAMMER
    }

    private AuctionRules() {
    }

    /**
     * The morning's auction on this lot (F5 AC1): the peek starts. Each rival's budget is drawn, and their estimate
     * of the lot made from the peek alone (DR16), then fixed: it's shown after the hammer (DR19). Bidding opens at
     * a share of the lot's worth as the peek shows it, and never above the least either rival could have to spend, so a
     * big lot isn't priced out of the room (Phase 20, K26). That least is the content's, not this morning's draw.
     */
    public static Auction open(long lotSeq, Lot lot, ContentPack pack, Rng rng) {
        return open(lotSeq, false, lot, pack, rng);
    }

    /** The same, for Today's special when it's a lot (DR26): one more auction, by the same rules. */
    public static Auction openSpecial(long lotSeq, Lot lot, ContentPack pack, Rng rng) {
        return open(lotSeq, true, lot, pack, rng);
    }

    private static Auction open(long lotSeq, boolean special, Lot lot, ContentPack pack, Rng rng) {
        AuctionTuning tuning = pack.tuning().auction();
        long step = tuning.bidStep(0);
        // Everyday things aren't worth a dealer's whole morning: they think less of a small sack (Phase 30j).
        int keen = peekWorth(lot, pack, null) < tuning.smallSack().worthBelow() ? tuning.smallSack().rivalsBp()
                : Bp.WHOLE;
        List<RivalState> rivals = new ArrayList<>();
        long leastBudget = Long.MAX_VALUE;
        for (RivalDef def : pick(pack.rivals(), rng)) {
            leastBudget = Math.min(leastBudget, def.budgetMin());
            long range = def.budgetMax() - def.budgetMin();
            Check.arg(range < Integer.MAX_VALUE, def.id() + ": a budget's range fits a draw");
            long budget = Math.max(step, floorTo(def.budgetMin() + rng.nextInt((int) range + 1), step));
            int error = rng.nextInt(2 * tuning.estimateErrorBp() + 1) - tuning.estimateErrorBp();
            long estimate = Math.max(step, floorTo(Money.applyBp(Money.applyBp(peekWorth(lot, pack, def),
                    Bp.WHOLE + error), keen), step));
            rivals.add(new RivalState(def.id(), budget, estimate, false));
        }
        long opening = Math.max(step, floorTo(Math.min(openingShare(lot, pack), leastBudget), step));
        return new Auction(lotSeq, special, lot, rivals, opening, opening, Auction.NOBODY, tuning.peekMs(),
                tuning.countdownMs(), AuctionStatus.PEEK, false);
    }

    /** Where bidding on this lot opens, before it's held to a rival's budget and the bid steps (DR17). */
    static long openingShare(Lot lot, ContentPack pack) {
        return Money.applyBp(peekWorth(lot, pack, null), pack.tuning().auction().openingBp());
    }

    /**
     * What the lot is worth as the peek shows it: the peeked items' worth in their condition, scaled to the lot's
     * size, which everyone can see. To a rival, a peeked item of a category they love is worth more. A fake shows
     * as genuine: the peek is a look, not an Inspect (F4).
     */
    static long peekWorth(Lot lot, ContentPack pack, RivalDef rival) {
        long seen = 0;
        int favouriteBp = pack.tuning().auction().favouriteBp();
        for (OfferedItem item : lot.peeked()) {
            String categoryId = pack.item(item.itemDefId()).categoryId();
            long worth = VisitFactory.worth(pack.item(item.itemDefId()), item.condition(), pack.tuning());
            seen = Money.add(seen, rival != null && rival.loves(categoryId)
                    ? Money.applyBp(worth, Bp.WHOLE + favouriteBp) : worth);
        }
        return Math.multiplyExact(seen, lot.size()) / lot.peekIndices().size();
    }

    /** The least the next bid can be: the opening bid, or the price now and the smallest step. */
    public static long nextBid(Auction auction, AuctionTuning tuning) {
        return Auction.NOBODY.equals(auction.leader()) ? auction.openingBid()
                : Money.add(auction.currentBid(), tuning.bidStep(0));
    }

    /** What bid button {@code i} bids: the first is the least the next bid can be (APP-FLOW §2.2). */
    public static long bidAmount(Auction auction, AuctionTuning tuning, int i) {
        return Money.add(nextBid(auction, tuning), tuning.bidStep(i) - tuning.bidStep(0));
    }

    /**
     * Why the player can't bid this much now, or null. While the auction is paused or not bidding, nothing; while
     * they lead, nothing (HE-4); at the godown's limit, nothing (HE-8); never past their cash, never below the next
     * bid, and only in whole steps (DR17).
     */
    static Rejected refusal(Auction auction, long rupees, long cash, int godownCount, Tuning numbers) {
        AuctionTuning tuning = numbers.auction();
        if (auction.status() != AuctionStatus.BIDDING || auction.paused()) {
            return Rejected.NOT_AVAILABLE;
        }
        if (auction.playerLeads()) {
            return Rejected.LEADING;
        }
        if (numbers.godownFull(godownCount)) {
            return Rejected.GODOWN_FULL;
        }
        if (rupees > cash) {
            return Rejected.OVER_CASH;
        }
        if (rupees < nextBid(auction, tuning)) {
            return Rejected.TOO_LOW;
        }
        if (rupees % tuning.bidStep(0) != 0) {
            return Rejected.OFF_GRID;
        }
        return null;
    }

    /**
     * The player bids (DR17): the price is theirs, final, and the countdown starts again in full (F5 AC2). Each rival
     * who'd still pay more takes its time to answer; one who wouldn't stops.
     */
    public static Rejected placeBid(Auction auction, long rupees, long cash, int godownCount, ContentPack pack,
            Rng rng) {
        AuctionTuning tuning = pack.tuning().auction();
        Rejected refused = refusal(auction, rupees, cash, godownCount, pack.tuning());
        if (refused != null) {
            return refused;
        }
        auction.bid(rupees, Auction.PLAYER);
        auction.countdownLeft(tuning.countdownMs());
        drawWaits(auction, pack, rng);
        return null;
    }

    /**
     * The clock moves {@code elapsedMs}, at most 100 (HE-5). During the peek, its time runs out and bidding opens.
     * During bidding, a rival whose time to answer is up bids the next step, and the countdown starts again;
     * otherwise the countdown runs, and at zero the hammer falls. A rival's bid in the countdown's last step counts,
     * as the player's does, since taps come before the tick (HE-6). Paused, nothing moves (F5 AC8).
     */
    public static Tick tick(Auction auction, int elapsedMs, ContentPack pack, Rng rng) {
        Check.arg(elapsedMs >= 0 && elapsedMs <= MAX_STEP_MS,
                "a tick moves the auction 0–" + MAX_STEP_MS + " ms (HE-5), not " + elapsedMs);
        if (auction.paused() || !auction.status().running()) {
            return Tick.NOTHING;
        }
        AuctionTuning tuning = pack.tuning().auction();
        if (auction.status() == AuctionStatus.PEEK) {
            int left = auction.peekRemainingMs() - elapsedMs;
            if (left > 0) {
                auction.peekLeft(left);
                return Tick.NOTHING;
            }
            openBidding(auction, pack, rng);
            return Tick.BIDDING_OPENED;
        }
        for (RivalState rival : auction.rivals()) {
            if (rival.waitMs() == RivalState.NOT_WAITING) {
                continue;
            }
            int left = rival.waitMs() - elapsedMs;
            if (left > 0) {
                rival.waitFor(left);
                continue;
            }
            auction.bid(nextBid(auction, tuning), rival.rivalDefId());
            auction.countdownLeft(tuning.countdownMs());
            drawWaits(auction, pack, rng);
            return Tick.RIVAL_BID;
        }
        int left = auction.countdownMs() - elapsedMs;
        if (left > 0) {
            auction.countdownLeft(left);
            return Tick.NOTHING;
        }
        auction.countdownLeft(0);
        auction.to(AuctionStatus.SOLD);
        for (RivalState rival : auction.rivals()) {
            rival.waitFor(RivalState.NOT_WAITING);
        }
        return Tick.HAMMER;
    }

    /**
     * "Start bidding" (F5; Phase 30j): the player has seen enough, and the peek ends now. Nothing else differs: the
     * same lot, the same rivals, the same opening bid. Refused once bidding is open, and while paused.
     */
    public static Rejected startBidding(Auction auction, ContentPack pack, Rng rng) {
        if (auction.status() != AuctionStatus.PEEK || auction.paused()) {
            return Rejected.NOT_AVAILABLE;
        }
        openBidding(auction, pack, rng);
        return null;
    }

    private static void openBidding(Auction auction, ContentPack pack, Rng rng) {
        auction.peekLeft(0);
        auction.to(AuctionStatus.BIDDING);
        auction.countdownLeft(pack.tuning().auction().countdownMs());
        drawWaits(auction, pack, rng);
    }

    /** Paused (F5 AC8; LC-6; HE-11): nothing moves, and no rival bids (DR16), until it resumes. */
    public static void pause(Auction auction) {
        Check.state(auction.status().running(), "only a running auction pauses");
        auction.pause(true);
        for (RivalState rival : auction.rivals()) {
            rival.waitFor(RivalState.NOT_WAITING);
        }
    }

    /**
     * Resumed: the peek goes on where it stopped; bidding starts its countdown again in full, so a resumed auction
     * never ends at once (HE-6), and each rival takes their time to answer again.
     */
    public static void resume(Auction auction, ContentPack pack, Rng rng) {
        Check.state(auction.status().running() && auction.paused(), "only a paused auction resumes");
        auction.pause(false);
        if (auction.status() == AuctionStatus.BIDDING) {
            auction.countdownLeft(pack.tuning().auction().countdownMs());
            drawWaits(auction, pack, rng);
        }
    }

    /** The player leaves before the hammer (DR18): they don't win, and nothing is paid. */
    public static Rejected leave(Auction auction) {
        if (!auction.status().running()) {
            return Rejected.NOT_AVAILABLE;
        }
        auction.to(AuctionStatus.LEFT);
        auction.pause(false);
        for (RivalState rival : auction.rivals()) {
            rival.waitFor(RivalState.NOT_WAITING);
        }
        return null;
    }

    /** The most this rival pays: their budget, or their estimate stretched or shrunk by their risk (F5). */
    static long limit(RivalState rival, RivalDef def) {
        return Math.min(rival.budget(), Money.applyBp(rival.estimate(), def.riskBp()));
    }

    /**
     * After the price changes: each rival who doesn't lead and would pay the next bid takes 0.8–2.5 s to answer
     * [A]; one who wouldn't stops for good, since prices only rise.
     */
    private static void drawWaits(Auction auction, ContentPack pack, Rng rng) {
        AuctionTuning tuning = pack.tuning().auction();
        long next = nextBid(auction, tuning);
        for (RivalState rival : auction.rivals()) {
            if (rival.out() || rival.rivalDefId().equals(auction.leader())) {
                rival.waitFor(RivalState.NOT_WAITING);
            } else if (next > limit(rival, pack.rival(rival.rivalDefId()))) {
                rival.stop();
            } else {
                rival.waitFor(tuning.rivalWaitMinMs()
                        + rng.nextInt(tuning.rivalWaitMaxMs() - tuning.rivalWaitMinMs() + 1));
            }
        }
    }

    /** This auction's rivals (PRD §7.6: two), drawn from the pack's, kept in the pack's order. */
    private static List<RivalDef> pick(List<RivalDef> all, Rng rng) {
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            order.add(i);
        }
        List<Integer> chosen = new ArrayList<>();
        for (int k = 0; k < ContentPack.RIVALS_PER_AUCTION; k++) {
            int j = k + rng.nextInt(all.size() - k);
            Collections.swap(order, k, j);
            chosen.add(order.get(k));
        }
        Collections.sort(chosen);
        List<RivalDef> picked = new ArrayList<>();
        for (int index : chosen) {
            picked.add(all.get(index));
        }
        return picked;
    }

    private static long floorTo(long amount, long step) {
        return amount - amount % step;
    }
}
