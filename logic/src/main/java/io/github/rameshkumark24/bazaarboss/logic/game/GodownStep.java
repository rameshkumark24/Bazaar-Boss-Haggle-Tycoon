package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;

/**
 * What the godown screen shows now (PRD F9; LLD §3.1; Phase 18): its list, the turn it answers, which the screen
 * sends with its next command (IN-1), and the player's cash for the top bar.
 */
public final class GodownStep {

    private final TurnRef turn;
    private final long cash;
    private final GodownView godown;
    private final int freeSlot;

    /** @param freeSlot the first empty display slot, or -1 */
    GodownStep(TurnRef turn, long cash, GodownView godown, int freeSlot) {
        this.turn = turn;
        this.cash = cash;
        this.godown = godown;
        this.freeSlot = freeSlot;
    }

    public TurnRef turn() {
        return turn;
    }

    public long cash() {
        return cash;
    }

    public GodownView godown() {
        return godown;
    }

    /** Where "Put on display" puts an item: the first empty slot, or -1 with the display full (F9 AC4). */
    public int freeSlot() {
        return freeSlot;
    }
}
