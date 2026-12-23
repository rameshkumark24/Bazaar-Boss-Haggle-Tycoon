package io.github.rameshkumark24.bazaarboss.core.godown;

import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;

/**
 * The godown's cards (PRD F9 AC1, AC4; Phase 18): which items to list, in what order, and what to do with one. Each
 * is a list of rows, the choice already made with a border, and Close, which is back's too. The scrap card is
 * {@code ScrapCard}, Sort's own.
 */
final class GodownCards {

    private GodownCards() {
    }

    /** "Show": all items, then every category with how many are held in it. */
    static ModalCard filter(Styles styles, GodownView godown, GodownFlow flow) {
        Table rows = new Table();
        rows.add(new ListRow(styles, Strings.text(UiLine.ALL_ITEMS), items(godown.held()), () -> flow.filterBy(null))
                .selected(godown.filter() == null)).growX().row();
        for (GodownView.Category category : godown.categories()) {
            rows.add(new ListRow(styles, Strings.text(category.nameLineId()), items(category.held()),
                    () -> flow.filterBy(category.id())).selected(category == godown.filter())).growX().row();
        }
        return card(styles, new ModalCard(styles, Strings.text(UiLine.FILTER_TITLE)), rows, flow);
    }

    /** "Sort by": newest, most paid, or best condition first. */
    static ModalCard order(Styles styles, GodownView godown, GodownFlow flow) {
        Table rows = new Table();
        for (GodownView.Order order : GodownView.Order.values()) {
            rows.add(new ListRow(styles, orderName(order), null, () -> flow.orderBy(order))
                    .selected(order == godown.order())).growX().row();
        }
        return card(styles, new ModalCard(styles, Strings.text(UiLine.ORDER_TITLE)), rows, flow);
    }

    /**
     * One item: Inspect, on or off display, and scrap. One a waiting buyer asked for can only be looked at (HE-7),
     * and with no empty slot, "Put on display" says so and rests.
     */
    static ModalCard item(Styles styles, OwnedItemView item, boolean slotFree, GodownFlow flow) {
        ModalCard card = new ModalCard(styles, Strings.text(item.itemLineId()))
                .line(Strings.condition(item.condition()), Type.CAPTION, Palette.TEXT_MUTED);
        if (item.knownFake()) {
            card.line(Strings.price(UiLine.FAKE, item.scrapValue()), Type.BODY, Palette.LOSS);
        }
        if (item.reserved()) {
            card.line(Strings.text(UiLine.WANTED), Type.BODY, Palette.TEXT);
        }
        Table rows = new Table();
        rows.add(new ListRow(styles, Strings.text(UiLine.INSPECT), Strings.text(UiLine.LOOK_FREE), flow::inspect))
                .growX().row();
        if (!item.reserved()) {
            if (item.onDisplay()) {
                rows.add(new ListRow(styles, Strings.text(UiLine.TAKE_OFF_DISPLAY),
                        Strings.text(UiLine.STAYS_IN_GODOWN), flow::moveDisplay)).growX().row();
            } else if (slotFree) {
                rows.add(new ListRow(styles, Strings.text(UiLine.PUT_ON_DISPLAY), Strings.text(UiLine.BUYERS_ASK),
                        flow::moveDisplay)).growX().row();
            } else {
                rows.add(new ListRow(styles, Strings.text(UiLine.PUT_ON_DISPLAY), Strings.text(UiLine.DISPLAY_FULL),
                        null).resting()).growX().row();
            }
            rows.add(new ListRow(styles, Strings.price(UiLine.SCRAP_FOR, item.scrapValue()),
                    Strings.text(UiLine.SCRAP_FOR_GOOD), flow::askScrap)).growX().row();
        }
        return card(styles, card, rows, flow);
    }

    /** The order in words: a row's, and the panel button's. */
    static String orderName(GodownView.Order order) {
        switch (order) {
            case PAID:
                return Strings.text(UiLine.ORDER_PAID);
            case CONDITION:
                return Strings.text(UiLine.ORDER_CONDITION);
            case NEWEST:
            default:
                return Strings.text(UiLine.ORDER_NEWEST);
        }
    }

    /** The filter in words: the category showing, or all of them. */
    static String filterName(GodownView godown) {
        return Strings.text(godown.filter() == null ? UiLine.ALL_ITEMS : godown.filter().nameLineId());
    }

    private static String items(int count) {
        return Strings.items(UiLine.ITEMS_ONE, UiLine.ITEMS_SOME, count);
    }

    /** These rows under what the card has, scrolling when they don't fit (XL text), then Close. */
    private static ModalCard card(Styles styles, ModalCard card, Table rows, GodownFlow flow) {
        ScrollPane list = new ScrollPane(rows);
        list.setScrollingDisabled(true, false);
        return card.content(list).action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CLOSE))
                .onTap(flow::closeCard)).onBack(flow::closeCard).done();
    }
}
