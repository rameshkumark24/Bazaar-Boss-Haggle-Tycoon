package io.github.rameshkumark24.bazaarboss.core.godown;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.ItemStep;

/** What {@link ItemFlow} tells Inspect of the player's own item: it renders, and decides nothing (LLD §2.3). */
public interface ItemDisplay extends ScreenFlow.Display {

    /** The item, and what each of its clues has shown so far. */
    void render(ItemStep step);
}
