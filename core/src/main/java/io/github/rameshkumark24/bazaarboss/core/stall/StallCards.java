package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import java.util.List;

/**
 * The cards over the stall, made for {@link StallScreen} to show: the game's own, by which one
 * {@link StallCardFlow} has up, and the screen's two, "Leave the game?" and what to put in an empty slot.
 */
final class StallCards {

    /** What choosing an item does. */
    interface Choice {
        void item(long itemId);
    }

    private StallCards() {
    }

    /** The ways out when broke, the loan's terms (F11), or the welcome-back lot (F6 AC6). */
    static ModalCard of(StallCardFlow.Card which, Styles styles, PlatformServices platform, StallStep step,
            StallCardFlow cards) {
        switch (which) {
            case STARTER_LOT:
                return StarterLotCard.of(styles, platform, step.starterLot(), cards);
            case WAYS_OUT:
                return LowCashCards.ways(styles, step.lowCash(), cards);
            default:
                return LowCashCards.terms(styles, step.lowCash(), cards);
        }
    }

    /** "Leave the game?" (F15 AC6; APP-FLOW §1.7). Stay is back's own. */
    static ModalCard leave(Styles styles, boolean saved, Runnable stay) {
        return new ModalCard(styles, Strings.text(UiLine.LEAVE_TITLE))
                .line(Strings.text(saved ? UiLine.LEAVE_BODY : UiLine.LEAVE_UNSAVED), Type.BODY, Palette.TEXT)
                .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.STAY)).onTap(stay))
                .action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.LEAVE_GAME))
                        .onTap(() -> Gdx.app.exit()))
                .onBack(stay).done();
    }

    /** An empty slot: the items it can take, to choose one for it (F6 AC2, HE-7). Close is back's. */
    static ModalCard putOnDisplay(Styles styles, PlatformServices platform, List<StallStep.Item> canPutOn,
            Choice choice, Runnable close) {
        Table items = new Table();
        for (StallStep.Item item : canPutOn) {
            long id = item.itemId();
            ItemPicture picture = new ItemPicture(styles, platform, ItemPicture.ROW).show(item.artKit());
            items.add(new ListRow(styles, picture, Strings.text(item.itemLineId()), Strings.condition(item.condition()),
                    () -> choice.item(id))).growX().row();
        }
        ScrollPane list = new ScrollPane(items);
        list.setScrollingDisabled(true, false);
        return new ModalCard(styles, Strings.text(UiLine.PUT_ON_DISPLAY)).content(list)
                .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CLOSE)).onTap(close))
                .onBack(close).done();
    }
}
