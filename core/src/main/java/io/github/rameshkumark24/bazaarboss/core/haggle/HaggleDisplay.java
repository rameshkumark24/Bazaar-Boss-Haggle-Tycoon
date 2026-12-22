package io.github.rameshkumark24.bazaarboss.core.haggle;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;

/** What {@link HaggleFlow} asks of the screen: draw a step, pause, and what every flow asks (ScreenFlow). */
public interface HaggleDisplay extends ScreenFlow.Display {

    /** The haggle in progress, or the result card it ended in; the slider at {@code chosenOffer}. */
    void render(HaggleStep step, long chosenOffer);

    void showPause(boolean paused);
}
