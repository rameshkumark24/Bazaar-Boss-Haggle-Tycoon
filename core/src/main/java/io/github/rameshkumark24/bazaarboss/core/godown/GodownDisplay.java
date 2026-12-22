package io.github.rameshkumark24.bazaarboss.core.godown;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.GodownStep;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;

/** What the godown screen shows, as {@link GodownFlow} tells it (PRD F9; Phase 18). */
public interface GodownDisplay extends ScreenFlow.Display {

    /**
     * The godown as it stands, through its filter and in its order.
     *
     * @param fromTop the filter or the order changed, so the list starts at its top
     */
    void render(GodownStep step, boolean fromTop);

    /**
     * The card over the list, or none.
     *
     * @param card null closes the one that's open
     * @param item the item the card is about, or null for the filter's and the order's
     */
    void showCard(GodownFlow.Card card, OwnedItemView item);
}
