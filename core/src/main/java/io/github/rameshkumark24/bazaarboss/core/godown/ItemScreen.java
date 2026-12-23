package io.github.rameshkumark24.bazaarboss.core.godown;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ClueList;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.GoodsRow;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.ItemStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;

/**
 * Inspect of one of the player's own items (APP-FLOW row 4; PRD F4, F9 AC4; Phase 18), laid out as the haggle's
 * Inspect is: the item with its condition, what it cost, and a found-out fake's line; the price tag, with what it's
 * worth, its scrap value once it's a known fake; then its clues. The panel says a look is free, and its one marigold
 * button is "Look closer", or the way back once every clue is found. It renders what {@link ItemFlow} hands it.
 */
public final class ItemScreen extends ScreenFrame implements ItemDisplay, ScreenRouter.Screen {

    private final ItemFlow flow;
    private final GameButton up;
    private final Cell<Actor> errorRow;
    private final ItemPicture picture;
    private final DfLabel name;
    private final DfLabel condition;
    private final DfLabel paid;
    /** A found-out fake's scrap value, in the loss colour and in words; no height for one that isn't known to be. */
    private final DfLabel fake;
    private final Cell<DfLabel> fakeRow;
    private final GoodsRow item;
    private final ClueList clues;
    private final DfLabel cost;
    private final GameButton look;
    private boolean moreToFind;

    public ItemScreen(Styles styles, ItemFlow flow, PlatformServices platform) {
        super(styles);
        this.flow = flow;
        up = GameButton.icon(styles, Icons.BACK, Strings.text(UiLine.BACK)).onTap(flow::close);
        top.add(up).left();
        top.add(new DfLabel(styles, Strings.text(UiLine.INSPECT), Type.TITLE, Palette.TEXT)).left()
                .padLeft(Space.S8).expandX();

        picture = new ItemPicture(styles, platform, ItemPicture.LARGE);
        name = wrapped(Type.LABEL, Palette.TEXT);
        condition = wrapped(Type.CAPTION, Palette.TEXT_MUTED);
        paid = wrapped(Type.CAPTION, Palette.TEXT_MUTED);
        fake = wrapped(Type.BODY, Palette.LOSS);
        Table named = new Table();
        named.add(name).growX().left().row();
        named.add(condition).growX().left().padTop(Space.S4).row();
        named.add(paid).growX().left().padTop(Space.S4).row();
        fakeRow = named.add(fake).growX().left();
        item = new GoodsRow(picture, named, new PriceTag(styles), null, name, condition, paid, fake);
        clues = new ClueList(styles);
        Table middle = new Table();
        middle.top().left();
        errorRow = middle.add((Actor) null).growX();
        middle.row();
        middle.add(item).growX().row();
        middle.add(clues).growX().padTop(Space.BETWEEN).padBottom(Space.S16).row();
        middle(middle);

        cost = wrapped(Type.BODY, Palette.TEXT);
        look = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.LOOK_CLOSER));
        look.onTap(() -> {
            if (moreToFind) {
                flow.look(look);
            } else {
                flow.close();
            }
        });
        panel.add(cost).growX().left().row();
        panel.add(new ActionRow(false).button(look)).growX().padTop(Space.S16);
        flow.attach(this);
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.ITEM;
    }

    @Override
    public void shown() {
        flow.attach(this);
    }

    @Override
    public void render(ItemStep step) {
        InspectView inspect = step.inspect();
        moreToFind = inspect.moreToFind();
        picture.show(inspect.artKit());
        name.setText(Strings.text(inspect.itemLineId()));
        condition.setText(Strings.condition(inspect.condition()));
        paid.setText(Strings.price(UiLine.PAID_FOR_IT, step.item().paid()));
        // Nothing says fake until a found clue gives it away (F4); then its worth is its scrap value.
        if (inspect.knownFake()) {
            fake.setText(Strings.price(UiLine.FAKE, step.item().scrapValue()));
            fakeRow.setActor(fake).padTop(Space.S8);
        } else {
            fake.setText("");
            fakeRow.clearActor();
            fakeRow.padTop(0);
        }
        item.showPrice(Strings.text(inspect.knownFake() ? UiLine.SCRAP_VALUE : UiLine.MARKET_PRICE),
                step.marketPrice());
        clues.show(inspect);
        cost.setText(Strings.text(moreToFind ? UiLine.LOOK_FREE : UiLine.ALL_CHECKED));
        look.setText(Strings.text(moreToFind ? UiLine.LOOK_CLOSER : flow.backLineId()));
        invalidate();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        look.setBusy(busy, look == tapped);
        up.setBusy(busy, false);
    }

    @Override
    public void saveHealth(SaveHealth health) {
        if (saveHealthChanged(health)) {
            showSaveBanner(errorRow);
        }
    }

    private DfLabel wrapped(Type type, Color color) {
        DfLabel label = new DfLabel(styles, "", type, color);
        label.setWrap(true, Align.left);
        return label;
    }
}
