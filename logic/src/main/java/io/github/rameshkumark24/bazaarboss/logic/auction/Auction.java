package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A morning's auction (PRD F5; TRD §4.5): its lot, fixed before the peek (DR15); the two rivals; where bidding
 * opened, the price now and who leads; the peek's and the countdown's time left; where it stands; and whether it's
 * paused. It's committed at each change but the clock's: at every bid, as bids are final (DR17), and at the peek's
 * end, the hammer, a pause and a resume. Only {@link AuctionRules} changes it.
 */
public final class Auction {

    /** Who leads before anyone bids. */
    public static final String NOBODY = "none";
    /** The player, leading. A rival leads by their content id, which is never one of these two. */
    public static final String PLAYER = "player";

    private final long lotSeq;
    private final boolean special;
    private final Lot lot;
    private final List<RivalState> rivals;
    private final long openingBid;
    private long currentBid;
    private String leader;
    private int peekRemainingMs;
    private int countdownMs;
    private AuctionStatus status;
    private boolean paused;

    /**
     * @param lotSeq the lot's id, from the save's counter
     * @param special whether the lot is Today's special (DR26), an auction beside the morning's own
     * @param openingBid where bidding opens: the first bid is at least this
     * @param currentBid the last bid; the opening bid while nobody has bid
     */
    public Auction(long lotSeq, boolean special, Lot lot, List<RivalState> rivals, long openingBid,
            long currentBid, String leader, int peekRemainingMs, int countdownMs,
            AuctionStatus status, boolean paused) {
        Check.arg(lotSeq >= 1, "ids come from the save's counter, from 1");
        Check.arg(lot != null && status != null && leader != null, "an auction has a lot, a status and a leader");
        Check.arg(!rivals.isEmpty(), "an auction has its rivals");
        Check.arg(openingBid >= 1 && currentBid >= openingBid, "bidding opens at ₹1 or more, and only rises");
        Check.arg(!NOBODY.equals(leader) || currentBid == openingBid, "nobody leads only before the first bid");
        Check.arg(peekRemainingMs >= 0 && countdownMs >= 0, "time left is never negative");
        this.lotSeq = lotSeq;
        this.special = special;
        this.lot = lot;
        this.rivals = Collections.unmodifiableList(new ArrayList<>(rivals));
        this.openingBid = openingBid;
        this.currentBid = currentBid;
        this.leader = leader;
        this.peekRemainingMs = peekRemainingMs;
        this.countdownMs = countdownMs;
        this.status = status;
        this.paused = paused;
    }

    public long lotSeq() {
        return lotSeq;
    }

    /** Whether the lot is Today's special: leaving it says so first (HE-13). */
    public boolean special() {
        return special;
    }

    public Lot lot() {
        return lot;
    }

    public List<RivalState> rivals() {
        return rivals;
    }

    public RivalState rival(String rivalDefId) {
        for (RivalState rival : rivals) {
            if (rival.rivalDefId().equals(rivalDefId)) {
                return rival;
            }
        }
        return null;
    }

    public long openingBid() {
        return openingBid;
    }

    public long currentBid() {
        return currentBid;
    }

    /** {@link #NOBODY}, {@link #PLAYER} or a rival's content id. */
    public String leader() {
        return leader;
    }

    public boolean playerLeads() {
        return PLAYER.equals(leader);
    }

    public int peekRemainingMs() {
        return peekRemainingMs;
    }

    public int countdownMs() {
        return countdownMs;
    }

    public AuctionStatus status() {
        return status;
    }

    public boolean paused() {
        return paused;
    }

    void bid(long price, String by) {
        currentBid = price;
        leader = by;
    }

    void peekLeft(int ms) {
        peekRemainingMs = ms;
    }

    void countdownLeft(int ms) {
        countdownMs = ms;
    }

    void to(AuctionStatus next) {
        status = next;
    }

    void pause(boolean pausedNow) {
        paused = pausedNow;
    }
}
