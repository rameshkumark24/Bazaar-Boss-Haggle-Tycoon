package io.github.rameshkumark24.bazaarboss.core.stall;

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
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLotView;

/**
 * "Welcome back" (PRD F6 AC6; DR28; Phase 20a): the cheap lot that waits for a player who was away, everything in it
 * and its price. Taking it is a choice: "Not now", back's too, leaves it at the stall for as long as they like.
 */
final class StarterLotCard {

    private StarterLotCard() {
    }

    static ModalCard of(Styles styles, PlatformServices platform, StarterLotView lot, StallCardFlow cards) {
        Table rows = new Table();
        for (StarterLotView.Item item : lot.items()) {
            rows.add(new ListRow(styles, new ItemPicture(styles, platform, ItemPicture.ROW).show(item.artKit()),
                    Strings.text(item.itemLineId()), Strings.condition(item.condition()), null)).growX().row();
        }
        ScrollPane list = new ScrollPane(rows);
        list.setScrollingDisabled(true, false);
        GameButton take = GameButton.labelled(styles, GameButton.Kind.PRIMARY, takeLabel(lot));
        take.setName(LowCashCards.ACTION);
        take.setDisabled(!canTake(lot));
        return new ModalCard(styles, Strings.text(UiLine.WELCOME_BACK_TITLE))
                .line(Strings.text(UiLine.STARTER_LOT_BODY), Type.BODY, Palette.TEXT)
                .content(list)
                .line(Strings.price(UiLine.STARTER_LOT_PRICE, lot.price()), Type.BODY, Palette.TEXT)
                .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.NOT_NOW))
                        .onTap(cards::close))
                .action(take.onTap(() -> cards.takeStarterLot(take)))
                .onBack(cards::close).done();
    }

    static boolean canTake(StarterLotView lot) {
        return lot.affordable() && !lot.godownFull();
    }

    /** "Take it for ₹330", or why it can't be taken yet, as the auction's bids say it (HE-4, HE-8). */
    static String takeLabel(StarterLotView lot) {
        if (lot.godownFull()) {
            return Strings.text(UiLine.GODOWN_FULL);
        }
        return lot.affordable() ? Strings.price(UiLine.STARTER_LOT_TAKE, lot.price())
                : Strings.text(UiLine.NOT_ENOUGH_CASH);
    }
}
