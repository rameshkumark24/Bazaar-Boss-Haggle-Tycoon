package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;

/**
 * The stall screen's side of the game (PRD F6; Phase 14), as {@code HaggleFlow} is the haggle's: each command goes
 * with the turn it last showed (IN-1), and its step shows once it's saved ({@link ScreenFlow}). Serving a customer
 * opens their haggle over the stall; the haggle's Continue brings the stall back ({@link #backAtStall}). It outlives
 * its screen, so a rebuilt screen shows exactly this (LC-2).
 */
public final class StallFlow extends ScreenFlow<StallDisplay> {

    private final StallCardFlow cards;
    private StallStep shown;
    /** Opens the haggle of the customer just served: the app pushes its screen. */
    private Runnable toHaggle = () -> { };
    /** The day ended: the app rotates the backups after its last commit (TRD §4.10; SV-8). */
    private Runnable dayEnded = () -> { };
    /** Opens the day's kanakku, when the stall itself ended the day (Phase 19). */
    private Runnable toKanakku = () -> { };
    /** Opens the morning's auction, once its opening is saved: the app pushes its screen (Phase 17). */
    private Runnable toAuction = () -> { };
    /** Opens the godown: nothing to save, so at once (Phase 18). */
    private Runnable toGodown = () -> { };
    /** Asks the phone what day it is, as each in-game day starts (LC-7; Phase 20a). */
    private Runnable noteDay = () -> { };
    /** The date was looked at while a step was saving: that step's stall is made again. */
    private boolean dayNoted;

    public StallFlow(Game game) {
        super(game);
        this.shown = game.stall().current();
        this.cards = new StallCardFlow(game, this);
        cards.choose();
    }

    /** What serving a customer does once it's saved: their haggle, over the stall. */
    public void onServe(Runnable action) {
        toHaggle = action;
    }

    /** What going to the auction does once it's saved: the auction, over the stall (Phase 17). */
    public void onAuction(Runnable action) {
        toAuction = action;
    }

    /** What going to the godown does (Phase 18). */
    public void onGodown(Runnable action) {
        toGodown = action;
    }

    /**
     * What the stall's own day end opens, once saved: the kanakku (F6 AC7; Phase 19). A day a haggle's Continue ended
     * comes through {@link #backAtStall}, and the app opens the kanakku once that screen has gone.
     */
    public void onKanakku(Runnable action) {
        toKanakku = action;
    }

    /** What looks at the phone's date as a new in-game day starts: midnight may have passed in play. */
    public void onNewDay(Runnable action) {
        noteDay = action;
    }

    /** What runs when a day ends, once its last commit is saved. */
    public void onDayEnded(Runnable action) {
        dayEnded = action;
    }

    /** A new screen shows the flow as it stands. */
    public void attach(StallDisplay screen) {
        display = screen;
        screen.render(shown);
        screen.showCard(cards.up());
        screen.busy(isBusy(), null);
        screen.saveHealth(game.saveHealth());
    }

    public StallStep shown() {
        return shown;
    }

    /** The cards over the stall that the game opens or answers: low cash, the loan and the welcome-back lot. */
    public StallCardFlow cards() {
        return cards;
    }

    /** "Open the stall": trading begins, and the first customers arrive (F6 AC3; DR40). */
    public void open(Object tapped) {
        if (canAct()) {
            submit(game.stall().openStall(shown.turn()), tapped);
        }
    }

    /** "Go to the auction" (F5 AC1): the morning's lot is made, and its peek opens over the stall once saved. */
    public void goToAuction(Object tapped) {
        if (canAct()) {
            toTheHammer(game.auction().open(shown.turn()), tapped);
        }
    }

    /**
     * Today's special (F6 AC4; DR26; Phase 20a): the visitor's haggle, or the lot's auction, opens over the stall once
     * it's saved as claimed, so a kill can't bring it twice.
     */
    public void claimSpecial() {
        if (!canAct() || !shown.special().canClaim()) {
            return;
        }
        if (shown.special().lot()) {
            toTheHammer(game.comeBack().openLot(shown.turn()), null);
        } else {
            submit(game.comeBack().meetVisitor(shown.turn()), null);
        }
    }

    private void toTheHammer(Outcome<AuctionStep> outcome, Object tapped) {
        if (outcome.isOk()) {
            hold(outcome.view().turn(), toAuction, tapped);
        } else {
            show(game.stall().current());
        }
    }

    /** The godown's row (F9): the list, over the stall. While a step is saving, it waits. */
    public void goToGodown() {
        if (canAct()) {
            toGodown.run();
        }
    }

    /** The player chooses whom to serve: their haggle opens (F6 AC3). One whose item has gone leaves (HE-7). */
    public void serve(long visitId, Object tapped) {
        if (canAct()) {
            submit(game.stall().serve(shown.turn(), visitId), tapped);
        }
    }

    /** An item off display into this empty slot (F6 AC2). */
    public void putOnDisplay(long itemId, int slot, Object tapped) {
        if (canAct()) {
            submit(game.stall().putOnDisplay(shown.turn(), itemId, slot), tapped);
        }
    }

    /** A displayed item back off display (F6 AC2): it can be put back, so nothing asks first (DESIGN §7). */
    public void takeOffDisplay(long itemId, Object tapped) {
        if (canAct()) {
            submit(game.stall().takeOffDisplay(shown.turn(), itemId), tapped);
        }
    }

    /** "Got it" on the stall's first-time hint: it never shows again (F1; Phase 22). */
    public void dismissHint(Object tapped) {
        if (canAct() && shown.hintId() != null) {
            submit(game.records().dismissStallHint(shown.turn(), shown.hintId()), tapped);
        }
    }

    /** "Close for the day": anyone waiting leaves quietly, and the day ends (DR40). */
    public void closeForTheDay(Object tapped) {
        if (canAct()) {
            submit(game.stall().closeForTheDay(shown.turn()), tapped);
        }
    }

    /** "Start Day N+1": a new morning (F6 AC7). */
    public void startNextDay(Object tapped) {
        if (canAct()) {
            noteDay.run();
            submit(game.stall().startNextDay(shown.turn()), tapped);
        }
    }

    /**
     * The phone's date was looked at again, as the game came back on screen (LC-7): a new special, a welcome-back lot,
     * or "back tomorrow" shows at once. Under a haggle nothing changes: its Continue brings the stall as it is by then.
     */
    public void dayNoted() {
        if (isBusy()) {
            dayNoted = true;
        } else if (!shown.haggling()) {
            show(game.stall().current());
        }
    }

    /** The haggle's Continue, once saved: the stall as it now stands, perhaps in its evening. */
    public void backAtStall(StallStep step) {
        show(step);
    }

    boolean canAct() {
        return !isBusy();
    }

    /** A command the stall sent: its step shows once it's saved. */
    void submit(Outcome<StallStep> outcome, Object tapped) {
        if (outcome.isOk()) {
            StallStep step = outcome.view();
            hold(step.turn(), () -> {
                show(step);
                if (step.kanakkuOpen()) {
                    toKanakku.run();
                }
            }, tapped);
        } else {
            // The screen showed something no longer true: show what is (IN-1). Nothing was committed.
            show(game.stall().current());
        }
    }

    private void show(StallStep step) {
        if (dayNoted) {
            dayNoted = false;
            step = game.stall().current();
        }
        boolean ended = step.evening() && !shown.evening();
        Cue heard = ended ? Cue.DAY_END : heard(shown, step);
        shown = step;
        cards.choose();
        if (display != null) {
            display.render(step);
            display.showCard(cards.up());
        }
        if (heard != null) {
            cue(heard);
        }
        if (ended) {
            dayEnded.run();
        }
        if (step.haggling()) {
            toHaggle.run();
        }
    }

    /** What's new at the stall that a sound marks: it opened for the day, or a sale filled more of the goal's bar. */
    private static Cue heard(StallStep before, StallStep now) {
        if (before.morning() && !now.morning() && !now.evening()) {
            return Cue.DAY_START;
        }
        GoalView was = before.goal();
        GoalView is = now.goal();
        boolean fills = is.kind() == was.kind() && is.target() == was.target() && is.progress() > was.progress();
        return fills ? Cue.GOAL : null;
    }

    /** The player asked the genie for his tips (F22). */
    public void genieAsked() {
        cue(Cue.GENIE);
    }

    /** The card up has changed, and nothing else: {@link StallCardFlow}. */
    void showCard() {
        if (display != null) {
            display.showCard(cards.up());
        }
    }
}
