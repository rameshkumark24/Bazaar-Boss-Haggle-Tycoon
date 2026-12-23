package io.github.rameshkumark24.bazaarboss.core.godown;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ListMiddle;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.Purse;
import io.github.rameshkumark24.bazaarboss.core.ui.SackPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.Scenery;
import io.github.rameshkumark24.bazaarboss.core.ui.ScrapCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.GodownStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.stock.GodownView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.Collections;

/**
 * The godown (APP-FLOW row 7; PRD F9; Phase 18): everything the player holds, a row each, under the awning and the
 * counts. The panel's two buttons say which items show and in what order, and change them; a row opens what can be
 * done with its item. Two empty states: never had any, or nothing left; and hidden by the filter (EF-2). The rows are
 * built when the list changes, never per frame (LLD §6 row 6). It renders what {@link GodownFlow} hands it.
 */
public final class GodownScreen extends ScreenFrame implements GodownDisplay, ScreenRouter.Screen {

    private final GodownFlow flow;
    private final PlatformServices platform;
    private final ModalQueue modals;
    private final GameButton up;
    private final GameButton gear;
    private final Purse purse;
    private final Cell<Actor> errorRow;
    private final Table counts = new Table();
    private final Table list = new Table();
    private final GameButton filter;
    private final GameButton order;
    /** An empty state's one button: back to the stall, or clear the filter. */
    private GameButton way;
    private GodownStep step;
    private ModalCard card;

    /** @param onSettings the gear: the app pushes Settings over this screen */
    public GodownScreen(Styles styles, GodownFlow flow, PlatformServices platform, ModalQueue modals,
            Runnable onSettings) {
        super(styles);
        this.flow = flow;
        this.platform = platform;
        this.modals = modals;
        up = GameButton.icon(styles, Icons.BACK, Strings.text(UiLine.BACK)).onTap(flow::close);
        gear = gear(onSettings);
        purse = new Purse(styles);
        // The title is under the awning, as the stall's: beside the gear it pushed the cash off a narrow phone (XL).
        top.add(up).left();
        top.add().expandX();
        top.add(gear).right();
        top.add(purse).right();

        Table middle = new ListMiddle(list);
        middle.top().left();
        errorRow = middle.add((Actor) null).growX();
        middle.row();
        middle.add(new Scenery.Awning(styles)).growX().row();
        middle.add(line(Strings.text(UiLine.GODOWN), Type.TITLE, Palette.TEXT)).growX().padTop(Space.S16).row();
        middle.add(counts).growX().padTop(Space.S4).row();
        middle.add(list).growX().padTop(Space.S16).padBottom(Space.S16).row();
        middle(middle);

        filter = GameButton.labelled(styles, GameButton.Kind.SECONDARY, "");
        filter.onTap(() -> flow.ask(GodownFlow.Card.FILTER));
        order = GameButton.labelled(styles, GameButton.Kind.SECONDARY, "");
        order.onTap(() -> flow.ask(GodownFlow.Card.ORDER));
        panel.add(new ActionRow(true).button(filter).button(order)).growX();
        flow.attach(this);
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.GODOWN;
    }

    /** On top, or back on top with Inspect gone: the list as it stands, where it was. */
    @Override
    public void shown() {
        card = null;
        flow.attach(this);
    }

    @Override
    public void render(GodownStep now, boolean fromTop) {
        step = now;
        GodownView godown = now.godown();
        purse.show(now.cash());
        showCounts(godown);
        list.clearChildren();
        way = null;
        if (godown.empty()) {
            // "Empty" wins over "filtered" (EF-2): the way to fill it, and nothing to filter.
            showEmpty(new SackPicture(styles, platform).show(0, 1), Strings.text(UiLine.GODOWN_EMPTY),
                    Strings.text(UiLine.GODOWN_EMPTY_BODY), UiLine.BACK_TO_STALL, flow::close);
        } else if (godown.filteredToNothing()) {
            showEmpty(null, Strings.text(UiLine.NO_MATCH),
                    Strings.items(UiLine.NO_MATCH_ONE, UiLine.NO_MATCH_SOME, godown.held()), UiLine.CLEAR_FILTER,
                    () -> flow.filterBy(null));
        } else {
            for (OwnedItemView item : godown.items()) {
                list.add(row(item)).growX().row();
            }
        }
        panel.setVisible(!godown.empty());
        filter.setText(GodownCards.filterName(godown));
        order.setText(GodownCards.orderName(godown.order()));
        applyControls();
        if (fromTop) {
            scrollToTop();
        } else {
            keepScroll();
        }
        invalidateHierarchy();
        invalidate();
    }

    @Override
    public void showCard(GodownFlow.Card which, OwnedItemView item) {
        if (which == null) {
            if (card != null) {
                card = null;
                modals.hide();
            }
        } else if (getParent() != null) {
            // While another screen covers this one the card waits, and shown() brings it back.
            card = card(which, item);
            modals.show(card);
        }
        applyControls();
        Gdx.graphics.requestRendering();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        up.setBusy(busy, false);
        gear.setBusy(busy, false);
        filter.setBusy(busy, false);
        order.setBusy(busy, false);
        GameButton action = cardButton();
        if (action != null) {
            action.setBusy(busy, action == tapped);
        }
    }

    @Override
    public void saveHealth(SaveHealth health) {
        if (saveHealthChanged(health)) {
            showSaveBanner(errorRow);
        }
    }

    /** "12 of 60 items", "Found 9 of 40 items", and, with no room left, what that stops (HE-8). */
    private void showCounts(GodownView godown) {
        counts.clearChildren();
        counts.add(line(Strings.held(godown.held(), godown.limit(), godown.full()), Type.LABEL, Palette.TEXT)).growX()
                .left().row();
        counts.add(line(Strings.found(godown.found(), godown.foundOf()), Type.CAPTION, Palette.TEXT_MUTED)).growX()
                .left().padTop(Space.S4).row();
        if (godown.full()) {
            counts.add(line(Strings.text(UiLine.MAKE_ROOM), Type.BODY, Palette.TEXT)).growX().left()
                    .padTop(Space.S8).row();
        }
    }

    /** An item: its drawing, name and condition, what sets it apart, and what it cost. */
    private ListRow row(OwnedItemView item) {
        ItemPicture picture = new ItemPicture(styles, platform, ItemPicture.ROW).show(item.artKit());
        ListRow row = new ListRow(styles, picture, Strings.text(item.itemLineId()), Strings.condition(item.condition()),
                () -> flow.choose(item)).end(Strings.price(UiLine.PAID, item.paid()));
        if (item.knownFake()) {
            row.note(Strings.price(UiLine.FAKE, item.scrapValue()));
        }
        if (item.reserved()) {
            row.note(Strings.text(UiLine.SLOT_SPOKEN_FOR));
        } else if (item.onDisplay()) {
            row.note(Strings.text(UiLine.DISPLAY));
        }
        return row;
    }

    /** DESIGN §2.7's empty state (component 12): what goes here, how it gets here, and one secondary button. */
    private void showEmpty(Actor object, String title, String body, String buttonId, Runnable onTap) {
        if (object != null) {
            list.add(object).left().padBottom(Space.S16).row();
        }
        list.add(line(title, Type.TITLE, Palette.TEXT)).growX().left().row();
        list.add(line(body, Type.BODY, Palette.TEXT_MUTED)).growX().left().padTop(Space.S8).row();
        way = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(buttonId)).onTap(onTap);
        list.add(way).left().padTop(Space.S16).row();
    }

    private ModalCard card(GodownFlow.Card which, OwnedItemView item) {
        switch (which) {
            case FILTER:
                return GodownCards.filter(styles, step.godown(), flow);
            case ORDER:
                return GodownCards.order(styles, step.godown(), flow);
            case SCRAP:
                return ScrapCard.of(styles, Collections.singletonList(item), item.scrapValue(),
                        () -> flow.scrap(cardButton()), flow::closeCard);
            case ITEM:
            default:
                return GodownCards.item(styles, item, step.freeSlot() >= 0, flow);
        }
    }

    /** The controls rest while a card is up (DESIGN §10, 3). */
    private void applyControls() {
        boolean resting = card != null;
        up.setDisabled(resting);
        gear.setDisabled(resting);
        filter.setDisabled(resting);
        order.setDisabled(resting);
        if (way != null) {
            way.setDisabled(resting);
        }
    }

    private GameButton cardButton() {
        return card == null ? null : (GameButton) card.findActor(ScrapCard.ACTION);
    }

    private DfLabel line(String text, Type type, Color color) {
        DfLabel label = new DfLabel(styles, text, type, color);
        label.setWrap(true, Align.left);
        return label;
    }
}
