package io.github.rameshkumark24.bazaarboss.core.haggle;

import io.github.rameshkumark24.bazaarboss.core.app.TapGuard;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;

/**
 * The haggle screen's side of the game: it sends each command with the turn it last showed (IN-1), holds the
 * result until it's saved (TapGuard), and keeps what's only the UI's (LLD §2.1): the offer chosen on the
 * slider and whether Pause is up. It outlives its screen, so a rebuilt screen shows exactly this (LC-2).
 */
public final class HaggleFlow implements TapGuard.Display {

    /** The bigger quick offer's size, in percent: where the slider starts before your first price. */
    private static final int BIGGER_QUICK = 25;

    private final Game game;
    private final TapGuard guard = new TapGuard(this);
    private HaggleDisplay display;
    private HaggleStep shown;
    /** The last haggle shown: a rebuilt screen draws it behind the result it ended in. */
    private HaggleStep lastHaggle;
    private long chosen;
    private boolean paused;
    /** The visit whose "Earlier offers" the player opened (DV-2): kept here, since the screen is built again. */
    private long historyOpened = Long.MIN_VALUE;

    public HaggleFlow(Game game) {
        this.game = game;
        throughTheStall(game);
        this.shown = game.haggle().current();
        this.chosen = startingOffer(shown);
        if (shown.haggle() != null) {
            lastHaggle = shown;
        }
    }

    /** A new screen shows the flow as it stands. */
    public void attach(HaggleDisplay screen) {
        this.display = screen;
        if (shown.haggle() == null && lastHaggle != null) {
            screen.render(lastHaggle, startingOffer(lastHaggle));
        }
        screen.render(shown, chosen);
        screen.busy(guard.isBusy(), null);
        screen.showPause(paused);
        screen.saveHealth(game.saveHealth());
    }

    public HaggleStep shown() {
        return shown;
    }

    /** Whether the player opened this visit's earlier offers. */
    boolean historyOpened(long visitId) {
        return historyOpened == visitId;
    }

    /** The player opened this visit's earlier offers: they stay open for the rest of its haggle. */
    void openHistory(long visitId) {
        historyOpened = visitId;
    }

    public boolean isPaused() {
        return paused;
    }

    /** The slider moved: nothing is offered until Offer. */
    public void choose(long offer) {
        chosen = offer;
    }

    public void offer(Object tapped) {
        if (canAct()) {
            submit(game.haggle().offer(shown.turn(), chosen), tapped);
        }
    }

    /** A quick chip makes its offer at once (F2 AC10). */
    public void quick(HaggleView.Quick chip, Object tapped) {
        if (canAct()) {
            submit(game.haggle().quick(shown.turn(), chip), tapped);
        }
    }

    /** "Last price?": the customer names a firm price, once a haggle (F2 AC6; DR13). */
    public void lastPrice(Object tapped) {
        if (canAct()) {
            submit(game.haggle().askLastPrice(shown.turn()), tapped);
        }
    }

    public void accept(Object tapped) {
        if (canAct()) {
            submit(game.haggle().accept(shown.turn()), tapped);
        }
    }

    public void walkAway(Object tapped) {
        if (canAct()) {
            submit(game.haggle().walkAway(shown.turn()), tapped);
        }
    }

    /** "Got it" on the first-time hint showing: it never shows again (F1). On a result, Continue does it. */
    public void dismissHint(Object tapped) {
        if (canAct() && shown.hintId() != null) {
            submit(game.records().dismissHint(shown.turn(), shown.hintId()), tapped);
        }
    }

    /**
     * Continue, from a deal result or a Lesson: back at the stall, and on to the next customer, a seller or a
     * buyer (decision E).
     */
    public void next(Object tapped) {
        if (canAct()) {
            if (!game.haggle().continueToNext(shown.turn()).isOk()) {
                show(game.haggle().current());
                return;
            }
            throughTheStall(game);
            submit(Outcome.ok(game.haggle().current()), tapped);
        }
    }

    /**
     * Until the stall has its screen (Phase 14, item 5, which removes this), the flow passes through it as a
     * player would: the first in line is served, and after the day's last customer the next day starts and the
     * stall opens. A launch that finds the game at the stall does the same.
     */
    static void throughTheStall(Game game) {
        for (int step = 0; step < 20 && game.atStall(); step++) {
            StallStep stall = game.stall().current();
            if (stall.evening()) {
                game.stall().startNextDay(stall.turn());
            } else if (stall.morning()) {
                game.stall().openStall(stall.turn());
            } else {
                game.stall().serve(stall.turn(), stall.waiting().get(0).visitId());
            }
        }
    }

    /** Pause, during a haggle: from its button, back, or the window losing focus. */
    public void pause() {
        if (!paused && shown.haggle() != null) {
            paused = true;
            display.showPause(true);
        }
    }

    public void resume() {
        if (paused) {
            paused = false;
            display.showPause(false);
        }
    }

    /**
     * The haggle's row of APP-FLOW §1.7, which BackDispatcher runs when no card is up: back pauses, and never
     * walks away (F15 AC6). While a commit runs, back waits like any tap. Pause's own back (Resume) and a
     * result's (Continue) are their cards' safe choices.
     */
    public void backFromHaggle() {
        if (!guard.isBusy()) {
            pause();
        }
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

    @Override
    public void busy(boolean busy, Object tapped) {
        if (display != null) {
            display.busy(busy, tapped);
        }
    }

    @Override
    public void show(HaggleStep step) {
        shown = step;
        chosen = startingOffer(step);
        if (step.haggle() != null) {
            lastHaggle = step;
        }
        // A result outranks Pause: a commit that landed while paused shows its card, never two cards.
        if (paused && step.haggle() == null) {
            paused = false;
            if (display != null) {
                display.showPause(false);
            }
        }
        if (display != null) {
            display.render(step, chosen);
        }
    }

    private boolean canAct() {
        return !guard.isBusy() && !paused;
    }

    private void submit(Outcome<HaggleStep> outcome, Object tapped) {
        if (outcome.isOk()) {
            guard.hold(outcome.view(), tapped);
        } else {
            // The screen showed something no longer true: show what is (IN-1). Nothing was committed.
            show(game.haggle().current());
        }
    }

    /**
     * Where the slider starts: at your last price, since it only moves toward the deal; before your first, at
     * the bigger quick offer, −25% buying and +25% selling, held inside what you may offer: short of cash,
     * that's all you can pay, never ₹1. A customer with patience for one offer (the rushed buyer) starts it at
     * the stop nearest their price, one bazaar step from it, so Offer straight away never loses them; going
     * further is the player's risk (DESIGN §2.7, 3; Phase 12a). The view's range is on the bazaar grid, and so
     * is every chip, so the start is too (K8).
     */
    static long startingOffer(HaggleStep step) {
        HaggleView view = step.haggle();
        if (view == null || !view.offerAvailable()) {
            return 0;
        }
        long last = 0;
        for (HaggleView.Line line : view.offers()) {
            if (line.byPlayer()) {
                last = line.price();
            }
        }
        if (last > 0) {
            return last;
        }
        if (view.patience() <= 1) {
            return view.buying() ? view.offerMax() : view.offerMin();
        }
        int bigger = view.buying() ? -BIGGER_QUICK : BIGGER_QUICK;
        for (HaggleView.Quick chip : view.quick()) {
            if (chip.percent() == bigger) {
                return Math.max(view.offerMin(), Math.min(view.offerMax(), chip.price()));
            }
        }
        return view.offerMin();
    }
}
