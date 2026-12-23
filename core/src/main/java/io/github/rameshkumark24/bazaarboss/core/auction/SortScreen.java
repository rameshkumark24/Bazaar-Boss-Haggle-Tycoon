package io.github.rameshkumark24.bazaarboss.core.auction;

import com.badlogic.gdx.Gdx;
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
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.Purse;
import io.github.rameshkumark24.bazaarboss.core.ui.ScrapCard;
import io.github.rameshkumark24.bazaarboss.core.ui.Scenery;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Sort (APP-FLOW row 6b; PRD F5 AC6; DESIGN §2.7, "The Reveal and Sort"; Phase 18): the lot on the counter, every
 * item on Keep. A tap marks one for scrap, and says so; Inspect is on each. The panel's one marigold button is "Keep
 * all", then "Scrap 3 items" once something is marked, with Keep all beside it; scrapping asks first, on one card. It
 * renders what {@link SortFlow} hands it and decides nothing.
 */
public final class SortScreen extends ScreenFrame implements SortDisplay, ScreenRouter.Screen {

    private final SortFlow flow;
    private final PlatformServices platform;
    private final ModalQueue modals;
    private final GameButton gear;
    private final Purse purse;
    private final Cell<Actor> errorRow;
    private final Table places = new Table();
    private final Map<Long, LotTile> tiles = new LinkedHashMap<>();
    private final Table actions = new Table();
    /** Keep all, the marigold button while nothing is marked. */
    private final GameButton keepAll;
    /** Keep all beside Scrap, once something is: the safe choice as a text button. */
    private final GameButton keepAllText;
    private final GameButton scrap;
    private RevealStep step;
    private ModalCard card;

    /** @param onSettings the gear: the app pushes Settings over this screen */
    public SortScreen(Styles styles, SortFlow flow, PlatformServices platform, ModalQueue modals,
            Runnable onSettings) {
        super(styles);
        this.flow = flow;
        this.platform = platform;
        this.modals = modals;
        gear = gear(onSettings);
        purse = new Purse(styles);
        top.add(gear).left();
        top.add().expandX();
        top.add(purse).right();

        DfLabel title = new DfLabel(styles, Strings.text(UiLine.SORT_TITLE), Type.TITLE, Palette.TEXT);
        title.setWrap(true, Align.left);
        DfLabel body = new DfLabel(styles, Strings.text(UiLine.SORT_BODY), Type.BODY, Palette.TEXT_MUTED);
        body.setWrap(true, Align.left);
        Scenery.Counter counter = new Scenery.Counter(styles);
        counter.add(places).growX();
        Table middle = new Table();
        middle.top().left();
        errorRow = middle.add((Actor) null).growX();
        middle.row();
        middle.add(title).growX().left().row();
        middle.add(body).growX().left().padTop(Space.S4).row();
        middle.add(counter).growX().padTop(Space.S16).padBottom(Space.S16).row();
        middle(middle);

        keepAll = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.KEEP_ALL));
        keepAll.onTap(() -> flow.keepAll(keepAll));
        keepAllText = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.KEEP_ALL));
        keepAllText.onTap(() -> flow.keepAll(keepAllText));
        scrap = GameButton.labelled(styles, GameButton.Kind.PRIMARY, "").onTap(flow::askScrap);
        panel.add(actions).growX();
        flow.attach(this);
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.SORT;
    }

    /** On top, or back on top with Inspect gone: the lot as it stands, a fake it found out said on its tile. */
    @Override
    public void shown() {
        card = null;
        tiles.clear();
        flow.attach(this);
    }

    /** For its first moment Sort takes no tap (IN-5), so the frames go on until it does. */
    @Override
    public void act(float delta) {
        super.act(delta);
        if (!flow.settled()) {
            flow.frame(delta);
            Gdx.graphics.requestRendering();
        }
    }

    @Override
    public void render(RevealStep now, Set<Long> marked) {
        step = now;
        purse.show(now.cash());
        if (tiles.isEmpty()) {
            places.clearChildren();
            for (OwnedItemView item : now.items()) {
                long id = item.id();
                LotTile tile = new LotTile(styles, platform, item).sorting(item, () -> flow.toggle(id),
                        () -> flow.inspect(id));
                tiles.put(id, tile);
                places.add(tile).growX().pad(Space.S4).row();
            }
        }
        for (Map.Entry<Long, LotTile> tile : tiles.entrySet()) {
            tile.getValue().mark(marked.contains(tile.getKey()));
        }
        actions.clearChildren();
        if (marked.isEmpty()) {
            actions.add(new ActionRow(false).button(keepAll)).growX();
        } else {
            scrap.setText(scrapLabel(now, marked));
            actions.add(new ActionRow(true).button(keepAllText).button(scrap)).growX();
        }
        applyControls();
        invalidateHierarchy();
        invalidate();
    }

    /** "Scrap 3 items"; with every item marked, "Scrap all for ₹120" (APP-FLOW row 6b). */
    static String scrapLabel(RevealStep lot, Set<Long> marked) {
        return marked.size() == lot.lotSize() ? Strings.price(UiLine.SCRAP_ALL, lot.scrapValueOf(marked))
                : Strings.items(UiLine.SCRAP_ONE, UiLine.SCRAP_SOME, marked.size());
    }

    @Override
    public void askScrap(boolean asking) {
        if (asking == (card != null)) {
            return;
        }
        if (asking) {
            card = ScrapCard.of(styles, flow.markedItems(), step.scrapValueOf(flow.markedIds()),
                    () -> flow.scrap(cardButton()), flow::cancelScrap);
            modals.show(card);
        } else {
            card = null;
            modals.hide();
        }
        applyControls();
        Gdx.graphics.requestRendering();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        gear.setBusy(busy, false);
        keepAll.setBusy(busy, keepAll == tapped);
        keepAllText.setBusy(busy, keepAllText == tapped);
        scrap.setBusy(busy, false);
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

    /** The controls rest while the card is up, so one marigold button shows at a time (DESIGN §10, 3). */
    private void applyControls() {
        boolean resting = card != null;
        gear.setDisabled(resting);
        keepAll.setDisabled(resting);
        keepAllText.setDisabled(resting);
        scrap.setDisabled(resting);
        for (LotTile tile : tiles.values()) {
            tile.rest(resting);
        }
    }

    private GameButton cardButton() {
        return card == null ? null : (GameButton) card.findActor(ScrapCard.ACTION);
    }
}
