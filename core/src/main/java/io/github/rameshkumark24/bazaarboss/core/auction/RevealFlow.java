package io.github.rameshkumark24.bazaarboss.core.auction;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;

/**
 * The Reveal's side of the game (PRD F5; APP-FLOW row 6a; Phase 18): the gunny bag empties itself, each item its own
 * commit, and shown only once that's on disk ({@link ScreenFlow}; DV-8). The frame drives the pace: an item falls,
 * the bag waits, the next comes (DESIGN §4). A tap brings the next one now, and back brings them all (F5 AC9, AC10);
 * one that comes while an item is saving is remembered, never lost. Once every item is out, Sort takes over by
 * itself. No decision is made here. It outlives its screen, so a rebuilt one shows exactly this (LC-2).
 */
public final class RevealFlow extends ScreenFlow<RevealDisplay> {

    /** From one item to the next: its fall, then the pause. */
    static final float PACE = Motion.REVEAL_ITEM + Motion.REVEAL_PAUSE;

    /** Null when no bag is being emptied. */
    private RevealStep shown;
    /** Seconds since the screen opened, or since the last item came out. */
    private float since;
    private boolean nextAsked;
    private boolean allAsked;
    private Runnable toSort = () -> { };

    /** A game with a lot still coming out of its bag goes on with it (F5, "when it fails"). */
    public RevealFlow(Game game) {
        super(game);
        begin();
    }

    /** What happens once every item is out and has been looked at: the app shows Sort in this screen's place. */
    public void onAllOut(Runnable action) {
        toSort = action;
    }

    /** Takes up the game's won lot, if one is still in its bag: false when there's none, or it's all out. */
    public boolean begin() {
        RevealStep now = game.reveal().current();
        shown = now == null || now.allOut() ? null : now;
        since = 0;
        nextAsked = false;
        allAsked = false;
        return active();
    }

    /** Whether the Reveal shows. */
    public boolean active() {
        return shown != null;
    }

    public RevealStep shown() {
        return shown;
    }

    /** A new screen shows the flow as it stands. */
    public void attach(RevealDisplay screen) {
        display = screen;
        if (shown != null) {
            screen.render(shown);
        }
        screen.busy(isBusy(), null);
        screen.saveHealth(game.saveHealth());
    }

    /** One frame: the next item once its turn has come, or, with the bag empty, Sort. While an item saves, it waits. */
    public void frame(float seconds) {
        if (shown == null || isBusy()) {
            return;
        }
        since += seconds;
        if (since >= (shown.allOut() ? Motion.REVEAL_LAST : PACE)) {
            goOn();
        }
    }

    /** A tap anywhere (F5 AC9): the next item now, or, with the bag empty, Sort. */
    public void hurry() {
        if (isBusy()) {
            nextAsked = true;
        } else if (shown != null) {
            goOn();
        }
    }

    /** Back (F5 AC10): every item left comes out at once. It means "hurry", never "throw away" (APP-FLOW §1.7). */
    public void back() {
        if (isBusy()) {
            allAsked = true;
        } else if (shown != null && shown.allOut()) {
            goOn();
        } else if (shown != null) {
            submit(game.reveal().all(shown.turn()));
        }
    }

    private void goOn() {
        if (shown.allOut()) {
            shown = null;
            toSort.run();
        } else {
            submit(game.reveal().next(shown.turn()));
        }
    }

    private void submit(Outcome<RevealStep> outcome) {
        if (outcome.isOk()) {
            RevealStep step = outcome.view();
            hold(step.turn(), () -> {
                cue(Cue.ITEM_OUT);
                show(step);
            }, null);
        } else {
            // The screen showed something no longer true: show what is (IN-1). Nothing was committed.
            RevealStep now = game.reveal().current();
            if (now == null) {
                shown = null;
                toSort.run();
            } else {
                show(now);
            }
        }
    }

    private void show(RevealStep step) {
        shown = step;
        since = 0;
        if (display != null) {
            display.render(step);
        }
        boolean all = allAsked;
        boolean next = nextAsked;
        allAsked = false;
        nextAsked = false;
        if (step.allOut()) {
            return;
        }
        if (all) {
            back();
        } else if (next) {
            hurry();
        }
    }
}
