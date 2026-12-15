package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;

/** What {@link StallFlow} asks of the screen: draw the stall, go busy, report the save. */
public interface StallDisplay {

    /** The stall as it stands: morning, trading or evening (PRD F6). */
    void render(StallStep step);

    /** Busy while a commit runs: every control ignores taps; {@code tapped} says "Saving…" after 400 ms. */
    void busy(boolean busy, Object tapped);

    /** An error banner while the last commit failed, gone once one succeeds (F15 AC4). */
    void saveHealth(SaveHealth health);
}
