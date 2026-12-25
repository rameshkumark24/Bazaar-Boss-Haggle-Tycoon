package io.github.rameshkumark24.bazaarboss.core.haggle;

import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;

/**
 * A result still owed when the game starts again (LC-3), over the stall (K21; Phase 23). The save keeps the result, not
 * the haggle it ended, so the card comes up over the place its Continue leads to, never over an empty haggle. When
 * Continue brings another customer instead, a new game's second seller (EF-1), that haggle gets its own screen.
 */
public final class OwedResultCard implements HaggleDisplay {

    private final HaggleFlow flow;
    private final ResultCard result;
    private final Runnable toHaggle;

    /** @param toHaggle opens the haggle's screen over the stall */
    public OwedResultCard(Styles styles, HaggleFlow flow, ModalQueue modals, Sharing sharing, Runnable toHaggle) {
        this.flow = flow;
        this.toHaggle = toHaggle;
        result = new ResultCard(styles, flow, modals, sharing);
    }

    /** The card, over whatever is on screen: it answers the flow from now on. */
    public void show() {
        flow.attach(this);
    }

    @Override
    public void render(HaggleStep step, long chosenOffer) {
        if (step.haggle() == null) {
            result.show(step);
        } else {
            toHaggle.run();
        }
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        result.busy(busy, tapped);
    }

    /** A result is never paused. */
    @Override
    public void showPause(boolean paused) {
    }

    /** The stall under it has the banner. */
    @Override
    public void saveHealth(SaveHealth health) {
    }
}
