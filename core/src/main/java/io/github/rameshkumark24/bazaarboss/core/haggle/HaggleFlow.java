package io.github.rameshkumark24.bazaarboss.core.haggle;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import java.util.function.Consumer;

/**
 * The haggle screen's side of the game: it sends each command with the turn it last showed (IN-1), holds the
 * result until it's saved ({@link ScreenFlow}), and keeps what's only the UI's (LLD §2.1): the offer chosen on the
 * slider and whether Pause is up. It outlives its screen, so a rebuilt screen shows exactly this (LC-2). The
 * stall serves a customer ({@link #begin}), and Continue on their result goes back to it (Phase 14): between
 * customers it shows nothing. Inspect (Phase 15) is a second display over the haggle, sharing this flow: whether
 * it's open is the UI's, kept here so a rebuilt stack opens it again, and the look that takes the customer's
 * last point of patience closes it, so the haggle shows its Lesson (HE-12).
 */
public final class HaggleFlow extends ScreenFlow<HaggleDisplay> {

    /** The bigger quick offer's size, in percent: where the slider starts before your first price. */
    private static final int BIGGER_QUICK = 25;

    /** The haggle or result showing; null at the stall, between customers. */
    private HaggleStep shown;
    /** The last haggle shown: a rebuilt screen draws it behind the result it ended in. */
    private HaggleStep lastHaggle;
    private long chosen;
    private boolean paused;
    /** The visit whose "Earlier offers" the player opened (DV-2): kept here, since the screen is built again. */
    private long historyOpened = Long.MIN_VALUE;
    /** Where Continue goes: the stall, with the step it ended on (Phase 14). */
    private Consumer<StallStep> toStall = step -> { };
    /** Whether Inspect is open over the haggle (Phase 15). */
    private boolean inspecting;
    private Runnable toInspect = () -> { };
    private Runnable fromInspect = () -> { };

    /** A game in a haggle, or owed a result, shows it; one at the stall waits for {@link #begin}. */
    public HaggleFlow(Game game) {
        super(game);
        if (game.haggling()) {
            show(game.haggle().current());
        }
    }

    /** Where Continue takes the player: the app shows the stall with this step and takes the haggle away. */
    public void onBackAtStall(Consumer<StallStep> action) {
        toStall = action;
    }

    /**
     * How Inspect opens and closes: the app pushes its screen over the haggle, and pops it, so the haggle shows
     * again (Phase 15).
     */
    public void onInspect(Runnable open, Runnable close) {
        toInspect = open;
        fromInspect = close;
    }

    /** Whether Inspect is open over the haggle: a rebuilt stack opens it again. */
    public boolean inspecting() {
        return inspecting;
    }

    /** Whether a haggle, or the result it ended in, is showing: false at the stall. */
    public boolean active() {
        return shown != null;
    }

    /** Whether a result is owed with no haggle to show behind it: the game was killed at it (LC-3; K21). */
    public boolean owedResultOnly() {
        return shown != null && shown.haggle() == null && lastHaggle == null;
    }

    /** The stall served a customer: their haggle shows from its first round, with nothing left of the last. */
    public void begin() {
        paused = false;
        inspecting = false;
        lastHaggle = null;
        historyOpened = Long.MIN_VALUE;
        show(game.haggle().current());
    }

    /** A new screen shows the flow as it stands. */
    public void attach(HaggleDisplay screen) {
        this.display = screen;
        if (shown == null) {
            return;
        }
        if (shown.haggle() == null && lastHaggle != null) {
            screen.render(lastHaggle, startingOffer(lastHaggle));
        }
        screen.render(shown, chosen);
        screen.busy(isBusy(), null);
        screen.showPause(paused);
        screen.saveHealth(game.saveHealth());
    }

    /** The app took away what showed the haggle: nothing shows this flow until the next customer's screen attaches. */
    public void detach() {
        display = null;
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
            submit(game.haggle().offer(shown.turn(), chosen), tapped, Cue.OFFER);
        }
    }

    /** A quick chip makes its offer at once (F2 AC10). */
    public void quick(HaggleView.Quick chip, Object tapped) {
        if (canAct()) {
            submit(game.haggle().quick(shown.turn(), chip), tapped, Cue.OFFER);
        }
    }

    /** "Last price?": the customer names a firm price, once a haggle (F2 AC6; DR13). */
    public void lastPrice(Object tapped) {
        if (canAct()) {
            submit(game.haggle().askLastPrice(shown.turn()), tapped, Cue.OFFER);
        }
    }

    public void accept(Object tapped) {
        if (canAct()) {
            submit(game.haggle().accept(shown.turn()), tapped, null);
        }
    }

    public void walkAway(Object tapped) {
        if (canAct()) {
            submit(game.haggle().walkAway(shown.turn()), tapped, null);
        }
    }

    /** The haggle's Inspect: free, so nothing is saved; only "Look closer" costs patience (Q4; Phase 15). */
    public void openInspect(Object tapped) {
        if (canAct() && shown.haggle() != null && !inspecting) {
            inspecting = true;
            toInspect.run();
        }
    }

    /**
     * "Look closer": the next clue, for a point of the customer's patience (Q4). The look that takes the last
     * point ends the haggle, and Inspect closes once that's saved (HE-12).
     */
    public void inspect(Object tapped) {
        if (canAct() && inspecting) {
            submit(game.haggle().inspect(shown.turn()), tapped, null);
        }
    }

    /**
     * Back to the haggle: Inspect's back arrow, back, or "Back to the haggle" (APP-FLOW §1.7). While a look is
     * saving, it waits, like any tap.
     */
    public void closeInspect() {
        if (inspecting && !isBusy() && !paused) {
            inspecting = false;
            fromInspect.run();
        }
    }

    /** "Got it" on the first-time hint showing: it never shows again (F1). On a result, Continue does it. */
    public void dismissHint(Object tapped) {
        if (canAct() && shown.hintId() != null) {
            submit(game.records().dismissHint(shown.turn(), shown.hintId()), tapped, null);
        }
    }

    /**
     * Continue, from a deal result or a Lesson: back to the stall, where the player chooses whom to serve next,
     * once it's saved (F6 AC3; Phase 14). After the day's last customer, the stall is in its evening. After a new
     * game's first seller left without a deal, the second one's haggle shows here instead (EF-1; Phase 22).
     */
    public void next(Object tapped) {
        if (canAct()) {
            Outcome<StallStep> outcome = game.haggle().continueToNext(shown.turn());
            if (outcome.isOk()) {
                StallStep stall = outcome.view();
                hold(stall.turn(), () -> {
                    if (stall.haggling()) {
                        begin();
                    } else {
                        leave(stall);
                    }
                }, tapped);
            } else {
                refresh();
            }
        }
    }

    /** Pause, during a haggle: from its button, back, or the window losing focus. */
    public void pause() {
        if (!paused && shown != null && shown.haggle() != null) {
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
        if (!isBusy()) {
            pause();
        }
    }

    private void show(HaggleStep step) {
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
        if (inspecting && step.haggle() == null) {
            // HE-12: the look took the customer's last point of patience. Inspect goes, and the haggle under it
            // comes back (ScreenRouter.pop), shows the Lesson, and takes the display.
            inspecting = false;
            fromInspect.run();
            return;
        }
        if (display != null) {
            display.render(step, chosen);
        }
    }

    private boolean canAct() {
        return shown != null && !isBusy() && !paused;
    }

    /** @param goingOn what's heard if the haggle goes on, or null; its end always is, once */
    private void submit(Outcome<HaggleStep> outcome, Object tapped, Cue goingOn) {
        if (outcome.isOk()) {
            HaggleStep step = outcome.view();
            Cue cue = step.deal() != null ? Cue.DEAL : step.walkedAway() != null ? Cue.LEFT : goingOn;
            hold(step.turn(), () -> {
                show(step);
                if (cue != null) {
                    cue(cue);
                }
            }, tapped);
        } else {
            refresh();
        }
    }

    /** The screen showed something no longer true: show what is (IN-1). Nothing was committed. */
    private void refresh() {
        if (game.haggling()) {
            show(game.haggle().current());
        } else {
            leave(game.stall().current());
        }
    }

    /** Back to the stall: nothing of this customer stays, and the app shows the stall with its step. */
    private void leave(StallStep stall) {
        shown = null;
        lastHaggle = null;
        paused = false;
        historyOpened = Long.MIN_VALUE;
        if (inspecting) {
            inspecting = false;
            fromInspect.run();
        }
        toStall.accept(stall);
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
