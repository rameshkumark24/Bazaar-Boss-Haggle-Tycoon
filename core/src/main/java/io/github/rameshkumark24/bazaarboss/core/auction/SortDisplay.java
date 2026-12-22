package io.github.rameshkumark24.bazaarboss.core.auction;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import java.util.Set;

/** What {@link SortFlow} tells the Sort screen: it renders, and decides nothing (LLD §2.3). */
public interface SortDisplay extends ScreenFlow.Display {

    /** The lot's items, and which of them are marked for scrap. */
    void render(RevealStep step, Set<Long> marked);

    /** The scrap card, up or gone: what goes, and the total (F5 AC6). */
    void askScrap(boolean asking);
}
