package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.logic.day.StarterLotView;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;

/**
 * The cards over the stall that the game opens or answers (F11, Phase 20; F6 AC6, Phase 20a), one at a time: which is
 * up, when one opens by itself, and what each tap on it does. {@link StallFlow} keeps the turn, sends the commands and
 * shows their steps; it outlives its screen, and so does the card (LC-2).
 */
public final class StallCardFlow {

    /** The cards over the stall that the game opens or answers, one at a time. */
    public enum Card {
        /** The welcome-back lot (F6 AC6; Phase 20a). */
        STARTER_LOT,
        /** Low on cash (F11; Phase 20): the three ways out, Periyappa's loan, scrap, or a cheap-seller day. */
        WAYS_OUT,
        /** The loan's terms, read before it's taken. */
        LOAN_TERMS
    }

    private final Game game;
    private final StallFlow stall;
    private Card up;
    /** Whether the ways out were already shown since the player went broke: they open by themselves once (F11 AC1). */
    private boolean helpShown;

    StallCardFlow(Game game, StallFlow stall) {
        this.game = game;
        this.stall = stall;
    }

    /** The card that's up, or null for none. */
    Card up() {
        return up;
    }

    /** "Starter lot: ₹330": the welcome-back lot again (F6 AC6). */
    public void starterLot() {
        if (stall.canAct() && stall.shown().starterLot() != null) {
            open(Card.STARTER_LOT);
        }
    }

    /** "Take it for ₹330": the lot is in the godown, once saved. */
    public void takeStarterLot(Object tapped) {
        if (stall.canAct() && up == Card.STARTER_LOT) {
            stall.submit(game.comeBack().takeStarterLot(stall.shown().turn()), tapped);
        }
    }

    /** "Periyappa can help": the ways out again (F11 AC5). */
    public void help() {
        if (stall.canAct() && stall.shown().lowCash() != null) {
            open(Card.WAYS_OUT);
        }
    }

    /** The loan's row: its terms, before anything is borrowed (F11 AC2). */
    public void loanTerms() {
        if (stall.canAct() && up == Card.WAYS_OUT) {
            open(Card.LOAN_TERMS);
        }
    }

    /** "Take the loan": the cash arrives at once (F11 AC2). */
    public void takeLoan(Object tapped) {
        if (stall.canAct() && up == Card.LOAN_TERMS) {
            stall.submit(game.player().takeLoan(stall.shown().turn()), tapped);
        }
    }

    /** The scrap row: the godown, where what to scrap is chosen. */
    public void scrapSomething() {
        if (stall.canAct() && up == Card.WAYS_OUT) {
            open(null);
            stall.goToGodown();
        }
    }

    /** The cheap-seller row: the next day to open brings sellers the player can pay (F11 AC3). */
    public void cheapSellerDay() {
        if (stall.canAct() && up == Card.WAYS_OUT) {
            open(null);
            stall.submit(game.player().cheapSellerDay(stall.shown().turn()), null);
        }
    }

    /**
     * A card's safe choice, back's too: the terms go back to the ways out, and those close. "Not now" is saved the
     * first time, so the lot never opens by itself again, and it stays at the stall.
     */
    public void close() {
        if (!stall.canAct() || up == null) {
            return;
        }
        boolean answered = up == Card.STARTER_LOT && stall.shown().starterLot().opensByItself();
        open(up == Card.LOAN_TERMS ? Card.WAYS_OUT : null);
        if (answered) {
            stall.submit(game.comeBack().putOffStarterLot(stall.shown().turn()), null);
        }
    }

    /** The welcome-back lot comes first, by itself once a return; then the ways out. */
    void choose() {
        StarterLotView lot = stall.shown().starterLot();
        if (lot != null && lot.opensByItself() && !stall.shown().haggling()) {
            up = Card.STARTER_LOT;
            return;
        }
        if (up == Card.STARTER_LOT && lot == null) {
            up = null;
        }
        if (up != Card.STARTER_LOT) {
            lowCash();
        }
    }

    /** Going broke opens the ways out, once; being broke no longer closes them (F11 AC1). */
    private void lowCash() {
        if (stall.shown().lowCash() == null) {
            up = null;
            helpShown = false;
        } else if (!helpShown && !stall.shown().haggling()) {
            up = Card.WAYS_OUT;
            helpShown = true;
        } else if (up == Card.LOAN_TERMS && !stall.shown().lowCash().canBorrow()) {
            up = Card.WAYS_OUT;
        }
    }

    private void open(Card next) {
        up = next;
        stall.showCard();
    }
}
