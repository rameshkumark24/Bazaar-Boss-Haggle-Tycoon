package io.github.rameshkumark24.bazaarboss.core.auction;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionCommands;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import java.util.function.Consumer;

/**
 * The auction screen's side of the game (PRD F5; Phase 17), as {@code HaggleFlow} is the haggle's: it sends each tap
 * with the turn it last showed (IN-1), holds a change until it's saved ({@link ScreenFlow}), and drives the clock
 * from the frame, each frame's time clamped to 100 ms (HE-5). libGDX hands a frame's taps to the stage before it
 * acts, so a bid in the hammer's frame comes first and counts (HE-6). Pause, the game losing focus or going to the
 * background pauses the auction itself, so nobody bids meanwhile (F5 AC8, LC-6, DR16). Which card is up is the UI's,
 * kept here so a rebuilt screen shows it again (LC-2). It outlives its screen.
 */
public final class AuctionFlow extends ScreenFlow<AuctionDisplay> {

    /**
     * With nobody leading, a bid waits until bidding has been open this long (Phase 30j): "Start bidding" and "Bid"
     * are in the same place, so a second tap, or one meant for the peek as it ended, would otherwise be a bid, and
     * bids are final (DR17). It costs the player nothing: a rival takes longer than that to speak.
     */
    static final int SETTLE_MS = 600;

    private AuctionStep shown;
    /** The Pause card is up. */
    private boolean pauseOpen;
    /** "Leave the auction?" is up. */
    private boolean leaveOpen;
    private Consumer<StallStep> backAtStall = step -> { };

    /** A game in the auction, or owed its result, shows it: a running one comes back paused (F5 AC8). */
    public AuctionFlow(Game game) {
        super(game);
        if (game.inAuction()) {
            shown = game.auction().current();
            pauseOpen = pausedInGame();
        }
    }

    /** Where Leave and Continue take the player: the app shows the stall with this step and takes the auction away. */
    public void onBackAtStall(Consumer<StallStep> action) {
        backAtStall = action;
    }

    /** Whether the auction screen shows: the auction running, or its result. */
    public boolean active() {
        return shown != null;
    }

    public AuctionStep shown() {
        return shown;
    }

    /** The stall opened the auction, once saved: it shows from its peek, paused if focus went meanwhile (LC-6). */
    public void begin() {
        pauseOpen = pausedInGame();
        leaveOpen = false;
        showLatest();
    }

    /** A new screen shows the flow as it stands, its card too. */
    public void attach(AuctionDisplay screen) {
        display = screen;
        if (shown != null) {
            screen.render(shown);
        }
        screen.busy(isBusy(), null);
        screen.showPause(pauseOpen);
        screen.askLeave(leaveOpen);
        screen.saveHealth(game.saveHealth());
    }

    /** Whether the clock runs now: the auction is up and running, nothing pauses it, and no card is over it. */
    public boolean running() {
        AuctionView auction = shown == null ? null : shown.auction();
        return auction != null && !auction.paused() && !pauseOpen && !leaveOpen;
    }

    /**
     * One frame of the clock: the frame's time, at most 100 ms (HE-5), so a stalled frame slows the auction and never
     * skips to the hammer. While a change is saving, the clock waits for it.
     */
    public void frame(float deltaSeconds) {
        if (!running() || isBusy()) {
            return;
        }
        AuctionCommands.Ticked ticked = game.auction().advance(shown.turn(), clampMs(deltaSeconds));
        if (ticked == AuctionCommands.Ticked.REFUSED) {
            refresh();
        } else if (ticked == AuctionCommands.Ticked.CLOCK) {
            // Only the clock moved: nothing was saved or made, so it shows at once.
            if (display != null) {
                display.clock(game.auction().peekRemainingMs(), game.auction().countdownMs());
            }
        } else {
            hold(game.turn(), this::showLatest, null);
        }
    }

    /** A frame's time in whole milliseconds, 0 to the tick's most. */
    static int clampMs(float deltaSeconds) {
        return Math.max(0, Math.min(AuctionCommands.MAX_TICK_MS, Math.round(deltaSeconds * 1_000)));
    }

    /** Bid button {@code index} (DR17): its amount, unless it says why it can't ("You lead", "Not enough cash"). */
    public void bid(int index, Object tapped) {
        if (isBusy() || !running()) {
            return;
        }
        AuctionView auction = shown.auction();
        boolean settling = auction.leader() == AuctionView.Leader.NOBODY
                && auction.countdownFullMs() - game.auction().countdownMs() < SETTLE_MS;
        AuctionView.Bid bid = auction.bids().get(index);
        if (bid.refusal() == null && !settling) {
            submit(game.auction().bid(shown.turn(), bid.amount()), tapped);
        }
    }

    /** "Start bidding" (F5; Phase 30j): the player has seen enough, and the peek ends now. */
    public void startBidding(Object tapped) {
        if (!isBusy() && running() && shown.auction().peeking()) {
            submit(game.auction().startBidding(shown.turn()), tapped);
        }
    }

    /**
     * Pause: its button, back's Pause, or the game losing focus or going to the background (F5 AC8; LC-6). The auction
     * itself pauses, and is saved paused. It answers the game, not a tap, so it takes the game's turn. One still
     * opening, its commit on the way, pauses too, and {@link #begin} brings it up paused.
     */
    public void pause() {
        if (shown == null) {
            pauseGame();
            return;
        }
        if (shown.auction() == null) {
            return;
        }
        pauseOpen = true;
        leaveOpen = false;
        pauseGame();
        if (display != null) {
            display.askLeave(false);
            display.showPause(true);
        }
    }

    /** Resume on the Pause card: the peek goes on, bidding starts its countdown again in full (HE-6). */
    public void resume() {
        pauseOpen = false;
        if (display != null) {
            display.showPause(false);
        }
        resumeGame();
    }

    /** Back on the auction (APP-FLOW §1.7): on its result, Continue; while it runs, "Leave the auction?". */
    public void back() {
        if (shown == null || isBusy()) {
            return;
        }
        if (shown.result() != null) {
            next(null);
        } else {
            askLeave();
        }
    }

    /** "Leave the auction?" (DR18): the auction pauses under it, so nothing changes while the player decides. */
    public void askLeave() {
        if (shown == null || shown.auction() == null || isBusy()) {
            return;
        }
        leaveOpen = true;
        pauseOpen = false;
        pauseGame();
        if (display != null) {
            display.showPause(false);
            display.askLeave(true);
        }
    }

    /** Stay: back to the auction, which resumes. */
    public void stay() {
        leaveOpen = false;
        if (display != null) {
            display.askLeave(false);
        }
        resumeGame();
    }

    /** Leave auction (DR18): no lot, nothing paid; back to the stall's morning. */
    public void leave(Object tapped) {
        if (isBusy() || shown == null || shown.auction() == null) {
            return;
        }
        leaveOpen = false;
        toStallOnceSaved(game.auction().leave(game.turn()), tapped);
    }

    /** Continue on the result (LC-3): back to the stall's morning, the auction done for today. */
    public void next(Object tapped) {
        if (isBusy() || shown == null || shown.result() == null) {
            return;
        }
        toStallOnceSaved(game.auction().continueToStall(game.turn()), tapped);
    }

    /** Whether the game's auction is running and paused: how it comes back after a restart, and comes up. */
    private boolean pausedInGame() {
        AuctionView auction = game.auction().current().auction();
        return auction != null && auction.paused();
    }

    private void pauseGame() {
        if (game.inAuction() && game.auction().current().auction() != null
                && !game.auction().current().auction().paused()) {
            submit(game.auction().pause(game.turn()), null);
        }
    }

    private void resumeGame() {
        if (game.inAuction() && game.auction().current().auction() != null
                && game.auction().current().auction().paused()) {
            submit(game.auction().resume(game.turn()), null);
        }
    }

    private void submit(Outcome<AuctionStep> outcome, Object tapped) {
        if (outcome.isOk()) {
            hold(outcome.view().turn(), this::showLatest, tapped);
        } else {
            refresh();
        }
    }

    private void toStallOnceSaved(Outcome<StallStep> outcome, Object tapped) {
        if (outcome.isOk()) {
            StallStep step = outcome.view();
            hold(step.turn(), () -> toStall(step), tapped);
        } else {
            refresh();
        }
    }

    /**
     * Once a change is saved, the auction as the game has it now: later changes, such as a pause that came while a
     * bid was saving, show too, never an older step after a newer one.
     */
    private void showLatest() {
        if (game.inAuction()) {
            show(game.auction().current());
        }
    }

    /** The screen showed something no longer true: show what is (IN-1). Nothing was committed. */
    private void refresh() {
        if (game.inAuction()) {
            show(game.auction().current());
        } else if (shown != null) {
            toStall(game.stall().current());
        }
    }

    private void show(AuctionStep step) {
        Cue cue = cueOf(shown, step);
        shown = step;
        // A result outranks Pause, as in the haggle: the hammer's commit landed while paused (K27), and it shows.
        if (pauseOpen && step.result() != null) {
            pauseOpen = false;
            if (display != null) {
                display.showPause(false);
            }
        }
        if (display != null) {
            display.render(step);
        }
        if (cue != null) {
            cue(cue);
        }
    }

    /** What's heard as this step takes the last one's place: the hammer, a bid, or nothing. */
    private static Cue cueOf(AuctionStep before, AuctionStep now) {
        if (before == null || before.auction() == null) {
            return null;
        }
        if (now.result() != null) {
            return now.result().playerWon() ? Cue.LOT_WON : Cue.LOT_GONE;
        }
        boolean first = before.auction().leader() == AuctionView.Leader.NOBODY
                && now.auction().leader() != AuctionView.Leader.NOBODY;
        if (!first && now.auction().price() <= before.auction().price()) {
            return null;
        }
        return now.auction().leader() == AuctionView.Leader.PLAYER ? Cue.BID : Cue.RIVAL_BID;
    }

    private void toStall(StallStep step) {
        shown = null;
        pauseOpen = false;
        leaveOpen = false;
        backAtStall.accept(step);
    }
}
