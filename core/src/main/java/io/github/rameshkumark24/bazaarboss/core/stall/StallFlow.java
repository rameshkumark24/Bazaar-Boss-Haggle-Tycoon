package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLotView;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;

/**
 * The stall screen's side of the game (PRD F6; Phase 14), as {@code HaggleFlow} is the haggle's: each command goes
 * with the turn it last showed (IN-1), and its step shows once it's saved ({@link ScreenFlow}). Serving a customer
 * opens their haggle over the stall; the haggle's Continue brings the stall back ({@link #backAtStall}). It outlives
 * its screen, so a rebuilt screen shows exactly this (LC-2).
 */
public final class StallFlow extends ScreenFlow<StallDisplay> {

    /** The cards over the stall that the game opens or answers, one at a time. */
    public enum Card {
        /** The welcome-back lot (F6 AC6; Phase 20a). */
        STARTER_LOT,
        /** Low on cash (F11; Phase 20): the three ways out, Periyappa's loan, scrap, or a cheap-seller day. */
        WAYS_OUT,
        /** The loan's terms, read before it's taken. */
        LOAN_TERMS
    }

    private StallStep shown;
    private Card card;
    /** Whether the ways out were already shown since the player went broke: they open by themselves once (F11 AC1). */
    private boolean helpShown;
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
        chooseCard();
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
        screen.showCard(card);
        screen.busy(isBusy(), null);
        screen.saveHealth(game.saveHealth());
    }

    public StallStep shown() {
        return shown;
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

    /** "Starter lot: ₹330": the welcome-back lot again (F6 AC6). */
    public void starterLot() {
        if (canAct() && shown.starterLot() != null) {
            open(Card.STARTER_LOT);
        }
    }

    /** "Take it for ₹330": the lot is in the godown, once saved. */
    public void takeStarterLot(Object tapped) {
        if (canAct() && card == Card.STARTER_LOT) {
            submit(game.comeBack().takeStarterLot(shown.turn()), tapped);
        }
    }

    /** "Periyappa can help": the ways out again (F11 AC5). */
    public void help() {
        if (canAct() && shown.lowCash() != null) {
            open(Card.WAYS_OUT);
        }
    }

    /** The loan's row: its terms, before anything is borrowed (F11 AC2). */
    public void loanTerms() {
        if (canAct() && card == Card.WAYS_OUT) {
            open(Card.LOAN_TERMS);
        }
    }

    /** "Take the loan": the cash arrives at once (F11 AC2). */
    public void takeLoan(Object tapped) {
        if (canAct() && card == Card.LOAN_TERMS) {
            submit(game.player().takeLoan(shown.turn()), tapped);
        }
    }

    /** The scrap row: the godown, where what to scrap is chosen. */
    public void scrapSomething() {
        if (canAct() && card == Card.WAYS_OUT) {
            open(null);
            goToGodown();
        }
    }

    /** The cheap-seller row: the next day to open brings sellers the player can pay (F11 AC3). */
    public void cheapSellerDay() {
        if (canAct() && card == Card.WAYS_OUT) {
            open(null);
            submit(game.player().cheapSellerDay(shown.turn()), null);
        }
    }

    /**
     * A card's safe choice, back's too: the terms go back to the ways out, and those close. "Not now" is saved the
     * first time, so the lot never opens by itself again, and it stays at the stall.
     */
    public void closeCard() {
        if (!canAct() || card == null) {
            return;
        }
        boolean answered = card == Card.STARTER_LOT && shown.starterLot().opensByItself();
        open(card == Card.LOAN_TERMS ? Card.WAYS_OUT : null);
        if (answered) {
            submit(game.comeBack().putOffStarterLot(shown.turn()), null);
        }
    }

    /** The haggle's Continue, once saved: the stall as it now stands, perhaps in its evening. */
    public void backAtStall(StallStep step) {
        show(step);
    }

    private boolean canAct() {
        return !isBusy();
    }

    private void submit(Outcome<StallStep> outcome, Object tapped) {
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
        shown = step;
        chooseCard();
        if (display != null) {
            display.render(step);
            display.showCard(card);
        }
        if (ended) {
            dayEnded.run();
        }
        if (step.haggling()) {
            toHaggle.run();
        }
    }

    /** The welcome-back lot comes first, by itself once a return; then the ways out. */
    private void chooseCard() {
        StarterLotView lot = shown.starterLot();
        if (lot != null && lot.opensByItself() && !shown.haggling()) {
            card = Card.STARTER_LOT;
            return;
        }
        if (card == Card.STARTER_LOT && lot == null) {
            card = null;
        }
        if (card != Card.STARTER_LOT) {
            lowCash();
        }
    }

    /** Going broke opens the ways out, once; being broke no longer closes them (F11 AC1). */
    private void lowCash() {
        if (shown.lowCash() == null) {
            card = null;
            helpShown = false;
        } else if (!helpShown && !shown.haggling()) {
            card = Card.WAYS_OUT;
            helpShown = true;
        } else if (card == Card.LOAN_TERMS && !shown.lowCash().canBorrow()) {
            card = Card.WAYS_OUT;
        }
    }

    private void open(Card next) {
        card = next;
        if (display != null) {
            display.showCard(card);
        }
    }
}
