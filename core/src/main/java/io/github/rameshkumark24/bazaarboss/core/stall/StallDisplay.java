package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;

/** What {@link StallFlow} asks of the screen: draw the stall, and what every flow asks (ScreenFlow). */
public interface StallDisplay extends ScreenFlow.Display {

    /** The stall as it stands: morning, trading or evening (PRD F6). */
    void render(StallStep step);

    /** The card over the stall when cash is low (F11; Phase 20), or null for none. */
    void showCard(StallFlow.Card card);
}
