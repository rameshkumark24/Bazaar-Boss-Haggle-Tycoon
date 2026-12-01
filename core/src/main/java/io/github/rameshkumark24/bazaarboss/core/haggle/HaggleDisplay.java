package io.github.rameshkumark24.bazaarboss.core.haggle;

import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;

/** What {@link HaggleFlow} asks of the screen: draw a step, go busy, pause, report the save. */
public interface HaggleDisplay {

    /** The haggle in progress, or the result card it ended in; the slider at {@code chosenOffer}. */
    void render(HaggleStep step, long chosenOffer);

    /** Busy while a commit runs: every control ignores taps; {@code tapped} says "Saving…" after 400 ms. */
    void busy(boolean busy, Object tapped);

    void showPause(boolean paused);

    /** An error banner while the last commit failed, gone once one succeeds (F15 AC4). */
    void saveHealth(SaveHealth health);
}
