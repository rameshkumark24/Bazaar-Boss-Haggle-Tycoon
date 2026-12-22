package io.github.rameshkumark24.bazaarboss.core.auction;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;

/** What {@link RevealFlow} tells the Reveal screen: it renders, and decides nothing (LLD §2.3). */
public interface RevealDisplay extends ScreenFlow.Display {

    /** The items out so far: any the screen hasn't shown yet fall out of the bag now. */
    void render(RevealStep step);
}
