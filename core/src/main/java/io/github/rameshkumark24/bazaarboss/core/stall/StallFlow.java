package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.core.app.TapGuard;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;

/**
 * The stall screen's side of the game (PRD F6; Phase 14), as {@code HaggleFlow} is the haggle's: each command goes
 * with the turn it last showed (IN-1), and its step shows once it's saved (TapGuard). Serving a customer opens
 * their haggle over the stall; the haggle's Continue brings the stall back ({@link #backAtStall}). It outlives its
 * screen, so a rebuilt screen shows exactly this (LC-2).
 */
public final class StallFlow implements TapGuard.Display {

    private final Game game;
    private final TapGuard guard = new TapGuard(this);
    private StallDisplay display;
    private StallStep shown;
    /** Opens the haggle of the customer just served: the app pushes its screen. */
    private Runnable toHaggle = () -> { };
    /** The day ended: the app rotates the backups after its last commit (TRD §4.10; SV-8). */
    private Runnable dayEnded = () -> { };

    public StallFlow(Game game) {
        this.game = game;
        this.shown = game.stall().current();
    }

    /** What serving a customer does once it's saved: their haggle, over the stall. */
    public void onServe(Runnable action) {
        toHaggle = action;
    }

    /** What runs when a day ends, once its last commit is saved. */
    public void onDayEnded(Runnable action) {
        dayEnded = action;
    }

    /** A new screen shows the flow as it stands. */
    public void attach(StallDisplay screen) {
        display = screen;
        screen.render(shown);
        screen.busy(guard.isBusy(), null);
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
            submit(game.stall().startNextDay(shown.turn()), tapped);
        }
    }

    /** The haggle's Continue, once saved: the stall as it now stands, perhaps in its evening. */
    public void backAtStall(StallStep step) {
        show(step);
    }

    /** From the writer, on the render thread. */
    public void committed(long seqUpTo) {
        game.committed(seqUpTo);
        guard.committed(seqUpTo);
        if (display != null) {
            display.saveHealth(game.saveHealth());
        }
    }

    /** From the writer, on the render thread: play goes on, and the banner says why (F15 AC4). */
    public void commitFailed(long seq, SaveProblem problem) {
        game.commitFailed(seq, problem);
        guard.failed(seq);
        if (display != null) {
            display.saveHealth(game.saveHealth());
        }
    }

    public boolean isBusy() {
        return guard.isBusy();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        if (display != null) {
            display.busy(busy, tapped);
        }
    }

    private boolean canAct() {
        return !guard.isBusy();
    }

    private void submit(Outcome<StallStep> outcome, Object tapped) {
        if (outcome.isOk()) {
            StallStep step = outcome.view();
            guard.hold(step.turn(), () -> show(step), tapped);
        } else {
            // The screen showed something no longer true: show what is (IN-1). Nothing was committed.
            show(game.stall().current());
        }
    }

    private void show(StallStep step) {
        boolean ended = step.evening() && !shown.evening();
        shown = step;
        if (display != null) {
            display.render(step);
        }
        if (ended) {
            dayEnded.run();
        }
        if (step.haggling()) {
            toHaggle.run();
        }
    }
}
