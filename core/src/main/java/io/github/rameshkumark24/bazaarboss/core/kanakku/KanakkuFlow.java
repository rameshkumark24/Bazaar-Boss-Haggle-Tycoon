package io.github.rameshkumark24.bazaarboss.core.kanakku;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.logic.game.DayStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import java.util.function.Consumer;

/**
 * The day end's side of the game (PRD F10, F7; APP-FLOW row 8; Phase 19): the kanakku of the day just done, the
 * upgrade when the goal is reached, and its card, once. Each command goes with the turn last shown (IN-1), and its
 * step shows once it's saved ({@link ScreenFlow}). The game owes the tier-up card, so a restart shows it again
 * until it's dismissed (LC-3). It outlives its screen, so a rebuilt one shows exactly this (LC-2).
 */
public final class KanakkuFlow extends ScreenFlow<KanakkuDisplay> {
    /** Null while no day's end shows. */
    private DayStep shown;
    private Consumer<StallStep> toStall = step -> { };

    /** A game left on its kanakku comes back to it (APP-FLOW §1.3). */
    public KanakkuFlow(Game game) {
        super(game);
        begin();
    }

    /** What Continue does once it's saved: the stall's evening. */
    public void onBackAtStall(Consumer<StallStep> action) {
        toStall = action;
    }

    /** Takes up the day that just ended: false when there's none to show. */
    public boolean begin() {
        shown = game.kanakkuOpen() ? game.day().current() : null;
        return active();
    }

    /** Whether the kanakku shows. */
    public boolean active() {
        return shown != null;
    }

    public DayStep shown() {
        return shown;
    }

    /** A new screen, or this one back on top: the day as it stands, the tier-up card too if it's still owed. */
    public void attach(KanakkuDisplay screen) {
        display = screen;
        if (shown != null) {
            screen.render(shown);
            screen.showTierUp(shown.tierUp());
        }
        screen.busy(isBusy(), null);
        screen.saveHealth(game.saveHealth());
    }

    /** Upgrade (F7 AC3): the stall becomes a shop, for no cash, and its card says so. */
    public void upgrade(Object tapped) {
        if (canAct() && shown.canUpgrade()) {
            submit(game.day().upgrade(shown.turn()), tapped);
        }
    }

    /** The tier-up card's Continue: back to the kanakku. */
    public void dismissTierUp(Object tapped) {
        if (canAct() && shown.tierUp() != null) {
            submit(game.day().dismissTierUp(shown.turn()), tapped);
        }
    }

    /**
     * Continue, and back (APP-FLOW §1.7): on to the stall's evening. An upgrade not taken isn't lost: the bar stays
     * full, and the next day's end offers it again.
     */
    public void next(Object tapped) {
        if (!canAct() || shown.tierUp() != null) {
            return;
        }
        Outcome<StallStep> outcome = game.day().close(shown.turn());
        if (outcome.isOk()) {
            StallStep step = outcome.view();
            hold(step.turn(), () -> {
                shown = null;
                toStall.accept(step);
            }, tapped);
        } else {
            refresh();
        }
    }

    private boolean canAct() {
        return shown != null && !isBusy();
    }

    private void submit(Outcome<DayStep> outcome, Object tapped) {
        if (outcome.isOk()) {
            DayStep step = outcome.view();
            hold(step.turn(), () -> show(step), tapped);
        } else {
            refresh();
        }
    }

    /** The screen showed something no longer true: show what is (IN-1). Nothing was committed. */
    private void refresh() {
        if (game.kanakkuOpen()) {
            show(game.day().current());
        }
    }

    private void show(DayStep step) {
        boolean tierUp = step.tierUp() != null && shown.tierUp() == null;
        shown = step;
        if (display != null) {
            display.render(step);
            display.showTierUp(step.tierUp());
        }
        if (tierUp) {
            cue(Cue.TIER_UP);
        }
    }
}
