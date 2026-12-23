package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.List;

/**
 * "Scrap 3 items for ₹120?" (PRD F5 AC6, F9 AC4; DESIGN §7; Phase 18): the one confirmation before anything goes for
 * scrap, from Sort and from the godown. It lists each item with what the dealer gives for it, then the actions:
 * Cancel, which is back's too, and the marigold Scrap.
 */
public final class ScrapCard {

    /** The name of its Scrap button, so the screen can show it busy while the scrap saves. */
    public static final String ACTION = "action";

    private ScrapCard() {
    }

    /** @param total what the dealer gives for them all, as the game reckons it */
    public static ModalCard of(Styles styles, List<OwnedItemView> items, long total, Runnable onScrap,
            Runnable onCancel) {
        int count = items.size();
        String title = Strings.fill(Strings.items(UiLine.SCRAP_ONE_TITLE, UiLine.SCRAP_SOME_TITLE, count), "price",
                IndianNumberFormat.rupees(total));
        Table list = new Table();
        for (OwnedItemView item : items) {
            String name = Strings.text(item.itemLineId());
            DfLabel what = new DfLabel(styles, item.knownFake() ? Strings.fill(Strings.text(UiLine.ITEM_FAKE), "item",
                    name) : name, Type.BODY, Palette.TEXT);
            what.setWrap(true, Align.left);
            list.add(what).growX().left().padBottom(Space.S4);
            list.add(new DfLabel(styles, IndianNumberFormat.rupees(item.scrapValue()), Type.BODY, Palette.TEXT)).top()
                    .right().padLeft(Space.S16).row();
        }
        ScrollPane scroll = new ScrollPane(list);
        scroll.setScrollingDisabled(true, false);
        ModalCard card = new ModalCard(styles, title).content(scroll)
                .line(Strings.text(UiLine.SCRAP_FOR_GOOD), Type.BODY, Palette.TEXT_MUTED);
        card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CANCEL)).onTap(onCancel));
        GameButton scrap = GameButton.labelled(styles, GameButton.Kind.PRIMARY,
                Strings.text(count == 1 ? UiLine.SCRAP_ITEM : UiLine.SCRAP_ITEMS)).onTap(onScrap);
        scrap.setName(ACTION);
        return card.action(scrap).onBack(onCancel).done();
    }
}
