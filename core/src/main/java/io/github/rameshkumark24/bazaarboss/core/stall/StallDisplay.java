package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;

/** What {@link StallFlow} asks of the screen: draw the stall, and what every flow asks (ScreenFlow). */
public interface StallDisplay extends ScreenFlow.Display {

    /** The stall as it stands: morning, trading or evening (PRD F6). */
    void render(StallStep step);

    /** The card over the stall: low cash (F11), or the welcome-back lot (F6 AC6); or null for none. */
    void showCard(StallCardFlow.Card card);
}
