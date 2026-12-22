package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;

/** What {@link StallFlow} asks of the screen: draw the stall, and what every flow asks (ScreenFlow). */
public interface StallDisplay extends ScreenFlow.Display {

    /** The stall as it stands: morning, trading or evening (PRD F6). */
    void render(StallStep step);
}
