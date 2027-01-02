package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.core.audio.Moments;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.TurnRef;

/**
 * What every screen's flow does with a save (LLD §5: the haggle's, the stall's and the auction's each wrote it out,
 * until Phase 17a). A command's step is held until its commit is on disk ({@link TapGuard}); the screen is busy
 * meanwhile; and each answer from the writer lets the tap guard go, then shows the save's health. The flow outlives
 * its screen: a rebuilt one takes {@link #display}'s place (LC-2). What a flow sends, shows and opens is its own, and
 * so is which moments it makes heard and felt ({@link #cue}; Phase 23).
 *
 * @param <D> what the flow asks of its screen
 */
public abstract class ScreenFlow<D extends ScreenFlow.Display> implements SaveResults.Flow {

    /** What every screen with a flow shows about a save. */
    public interface Display extends TapGuard.Display {

        /** An error banner while the last commit failed, gone once one succeeds (F15 AC4). */
        void saveHealth(SaveHealth health);
    }

    protected final Game game;
    /** The screen showing this flow; null until the first one attaches. */
    protected D display;
    private final TapGuard guard = new TapGuard(this::showBusy);
    private Moments moments = Moments.UNHEARD;

    protected ScreenFlow(Game game) {
        this.game = game;
    }

    /** Who hears this flow's moments: connected once the flows are made, so what a launch comes back to is silent. */
    final void heardBy(Moments listener) {
        moments = listener;
    }

    /** This happened, and its step shows now. */
    protected final void cue(Cue cue) {
        moments.happened(cue);
    }

    /** The player's finger moved a slider, to a price this good for them: 0 the worst on it, 1 the best. */
    protected final void slid(float good) {
        moments.slid(good);
    }

    /** Whether a step is saving: taps wait, and so does back. */
    public final boolean isBusy() {
        return guard.isBusy();
    }

    /** From the writer, through {@link SaveResults}, once the game knows. */
    @Override
    public final void saved(long seqUpTo) {
        guard.committed(seqUpTo);
        showSaveHealth();
    }

    /** From the writer, through {@link SaveResults}, once the game knows: play goes on, and the banner says why. */
    @Override
    public final void saveFailed(long seq) {
        guard.failed(seq);
        showSaveHealth();
    }

    /** A command went through as this turn: {@code then} shows its step once that's on disk (TapGuard). */
    protected final void hold(TurnRef turn, Runnable then, Object tapped) {
        guard.hold(turn, then, tapped);
    }

    private void showBusy(boolean busy, Object tapped) {
        if (display != null) {
            display.busy(busy, tapped);
        }
    }

    private void showSaveHealth() {
        if (display != null) {
            display.saveHealth(game.saveHealth());
        }
    }
}
