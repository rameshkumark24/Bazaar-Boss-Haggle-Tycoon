package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionResult;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.auction.Lot;
import io.github.rameshkumark24.bazaarboss.logic.auction.LotFactory;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.List;

/**
 * The morning auction's commands (PRD F5; TRD §5.2; Phase 17): open it, bid, let the clock run, pause and resume it,
 * leave it, and dismiss its result. Each takes the turn the screen last saw: an older one returns
 * {@link Rejected#STALE_TURN} and changes nothing (IN-1). Each that changes anything makes one commit, but a tick
 * that only moves the clock commits nothing (TRD §4.5): a restart resumes the auction paused, its countdown again
 * in full (F5 AC8, HE-6).
 */
public final class AuctionCommands {

    /** The most a tick moves the auction (HE-5): {@code core} clamps each frame's time to it. */
    public static final int MAX_TICK_MS = AuctionRules.MAX_STEP_MS;

    /** What a frame's {@link #advance} did: only the clock moved, something changed and was committed, or neither. */
    public enum Ticked {
        CLOCK,
        CHANGED,
        REFUSED
    }

    private final Game game;

    AuctionCommands(Game game) {
        this.game = game;
    }

    /** What the auction screen shows now: the auction running, or its result still owed; null at the stall. */
    public AuctionStep current() {
        return game.inAuction() ? step() : null;
    }

    /** "Go to the auction" (F5 AC1): the morning's lot is made, and its peek starts. One a morning (§7.6). */
    public Outcome<AuctionStep> open(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        GameState state = game.state();
        if (!game.atStall() || state.day().phase() != DayPhase.MORNING || state.day().auction() != null) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        long lotSeq = state.takeId();
        Lot lot = LotFactory.make(game.pack(), state.rng());
        state.day().startAuction(AuctionRules.open(lotSeq, lot, game.pack(), state.rng()));
        game.commit();
        return Outcome.ok(step());
    }

    /** The player bids this much (DR17): one of the bid buttons' amounts. */
    public Outcome<AuctionStep> bid(TurnRef turn, long rupees) {
        Rejected refused = refuse(turn);
        if (refused == null) {
            refused = AuctionRules.placeBid(running(), rupees, game.state().player().cash(), godownCount(),
                    game.pack(), game.state().rng());
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        game.commit();
        return Outcome.ok(step());
    }

    /**
     * The clock moves {@code elapsedMs}, at most 100 (HE-5). The peek's end, a rival's bid and the hammer are each
     * committed; a tick that only moves the clock isn't. At the hammer, a lot the player won is paid for once and
     * goes into the godown (F5 AC5), and the result is owed until it's dismissed (LC-3).
     */
    public Outcome<AuctionStep> tick(TurnRef turn, int elapsedMs) {
        Rejected refused = refuse(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        advance(turn, elapsedMs);
        return Outcome.ok(step());
    }

    /**
     * {@link #tick} for the frame (LLD §6 row 3): it makes no view, so a frame that only moves the clock makes
     * nothing. The screen reads the time left through {@link #peekRemainingMs} and {@link #countdownMs}, and asks for
     * the step only after a change.
     */
    public Ticked advance(TurnRef turn, int elapsedMs) {
        if (refuse(turn) != null) {
            return Ticked.REFUSED;
        }
        Auction auction = running();
        AuctionRules.Tick tick = AuctionRules.tick(auction, elapsedMs, game.pack(), game.state().rng());
        if (tick == AuctionRules.Tick.NOTHING) {
            return Ticked.CLOCK;
        }
        if (tick == AuctionRules.Tick.HAMMER) {
            settle(auction);
        }
        game.commit();
        return Ticked.CHANGED;
    }

    /** The peek's time left, as the clock stands this frame; 0 with no auction running. A query: it makes nothing. */
    public int peekRemainingMs() {
        Auction auction = game.state().day().auction();
        return auction == null ? 0 : auction.peekRemainingMs();
    }

    /** The countdown's time left, as the clock stands this frame; 0 with no auction running. */
    public int countdownMs() {
        Auction auction = game.state().day().auction();
        return auction == null ? 0 : auction.countdownMs();
    }

    /**
     * Paused (F5 AC8; LC-6): the game went to the background or lost focus, or the player opened Pause. Nothing
     * moves and no rival bids until it resumes. Saved, so a restart finds it paused.
     */
    public Outcome<AuctionStep> pause(TurnRef turn) {
        Rejected refused = refuse(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        Auction auction = running();
        if (!auction.paused()) {
            AuctionRules.pause(auction);
            game.commit();
        }
        return Outcome.ok(step());
    }

    /** Resume: the peek goes on where it stopped; bidding starts its countdown again in full (HE-6). */
    public Outcome<AuctionStep> resume(TurnRef turn) {
        Rejected refused = refuse(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        Auction auction = running();
        if (!auction.paused()) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        AuctionRules.resume(auction, game.pack(), game.state().rng());
        game.commit();
        return Outcome.ok(step());
    }

    /** "Leave the auction?", answered Leave (DR18): no lot, nothing paid; back to the stall's morning. */
    public Outcome<StallStep> leave(TurnRef turn) {
        Rejected refused = refuse(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        refused = AuctionRules.leave(running());
        Check.state(refused == null, "a running auction can be left");
        game.commit();
        return Outcome.ok(game.stall().current());
    }

    /** Continue on the result (LC-3): it's dismissed, and the stall's morning shows, the auction done for today. */
    public Outcome<StallStep> continueToStall(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Outcome.rejected(Rejected.STALE_TURN);
        }
        if (!game.auctionResultOwed()) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        game.state().dismissOwed();
        game.commit();
        return Outcome.ok(game.stall().current());
    }

    /** What the auction screen shows: the result owed, or the auction running. */
    AuctionStep step() {
        GameState state = game.state();
        Auction auction = state.day().auction();
        Check.state(auction != null, "the auction screen shows the morning's auction");
        long cash = state.player().cash();
        if (game.auctionResultOwed()) {
            return new AuctionStep(game.turn(), cash, null, AuctionResult.of(auction, game.pack()));
        }
        return new AuctionStep(game.turn(), cash, AuctionView.of(auction, game.pack(), cash, godownCount()), null);
    }

    /** Why a command on the running auction can't go now, or null. */
    private Rejected refuse(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Rejected.STALE_TURN;
        }
        Auction auction = game.state().day().auction();
        return auction == null || !auction.status().running() ? Rejected.NOT_AVAILABLE : null;
    }

    private Auction running() {
        return game.state().day().auction();
    }

    private int godownCount() {
        return game.state().godown().items().size();
    }

    /**
     * The hammer fell (F5 AC4, AC5). A lot the player won is paid for once, and each item goes into the godown, on
     * display where a slot is free (F6 AC8), found if it's new (F4), and costing its share of the price by its worth,
     * so a later sale's profit is fair. The result is owed until it's dismissed (LC-3). A lot the player didn't win
     * leaves the cash as it was (F5 AC7).
     */
    private void settle(Auction auction) {
        Check.state(auction.status() == AuctionStatus.SOLD, "the hammer has fallen");
        GameState state = game.state();
        if (auction.playerLeads()) {
            long price = auction.currentBid();
            Check.state(game.wallet().payForPurchase(price).isOk(), "the bid was checked against cash (DR2)");
            List<OfferedItem> items = auction.lot().items();
            long[] worths = new long[items.size()];
            long total = 0;
            for (int i = 0; i < items.size(); i++) {
                OfferedItem item = items.get(i);
                worths[i] = VisitFactory.worth(game.pack().item(item.itemDefId()), item.condition(),
                        game.pack().tuning());
                total = Math.addExact(total, worths[i]);
            }
            Display display = new Display(state.godown(), game.pack().tuning().stall().displaySlots());
            int day = state.player().dayNumber();
            long left = price;
            for (int i = 0; i < items.size(); i++) {
                long cost = i == items.size() - 1 ? left : Math.multiplyExact(price, worths[i]) / total;
                left -= cost;
                OwnedItem owned = OwnedItem.bought(state.takeId(), items.get(i), cost, day);
                state.godown().add(owned);
                display.autoDisplay(owned.id());
                state.records().discover(owned.itemDefId());
            }
        }
        state.owe(OwedResult.auction(auction.lotSeq()));
    }
}
