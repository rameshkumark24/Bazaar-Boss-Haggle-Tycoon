package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/**
 * A card of rows to choose from (DESIGN §2.7, 9): the godown's filter, order and item (Phase 18), and Settings' voice
 * and text size (Phase 22).
 */
public final class RowsCard {

    private RowsCard() {
    }

    /** These rows under what the card has, scrolling when they don't fit (XL text), then Close, which is back's too. */
    public static ModalCard of(Styles styles, ModalCard card, Table rows, Runnable close) {
        ScrollPane list = new ScrollPane(rows);
        list.setScrollingDisabled(true, false);
        return card.content(list).action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CLOSE))
                .onTap(close)).onBack(close).done();
    }
}
