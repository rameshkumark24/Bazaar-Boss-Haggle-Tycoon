package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.ui.Banner;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.Panel;
import io.github.rameshkumark24.bazaarboss.core.ui.PatienceMeter;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;

/**
 * Inspect (APP-FLOW row 4; PRD F4; Phase 15): the haggle's item, close up, over the haggle. The top bar: the back
 * arrow and "Inspect", as Settings has. The middle scrolls: any error banner; the item's drawing beside its name and
 * condition, a found-out fake's scrap value, and the price on the table ({@link GoodsRow}); then its clues in the item's order, each in words once found and
 * "Not checked yet" until then. The bottom panel: the customer's patience, what a look costs, and "Look closer",
 * the one marigold button, or "Back to the haggle" once every clue is found (DESIGN §2.7, "Items and Inspect").
 * It renders the haggle's step, as the haggle does, and decides nothing: {@link HaggleFlow} sends each look, and
 * closes Inspect when one takes the customer's last point of patience (HE-12).
 */
public final class InspectScreen extends WidgetGroup implements HaggleDisplay, ScreenRouter.Screen {

    private final Styles styles;
    private final HaggleFlow flow;
    private final ModalQueue modals;
    private final Runnable onSettings;

    private final Table top = new Table();
    private final GameButton up;
    private final Table middle = new Table();
    private final ScrollPane scroll;
    private final Cell<Actor> errorRow;
    private final ItemPicture picture;
    private final DfLabel name;
    private final DfLabel condition;
    /** A found-out fake's scrap value, in the loss colour and in words; no height for a genuine one. */
    private final DfLabel fake;
    private final Cell<DfLabel> fakeRow;
    private final GoodsRow item;
    private final Table clues = new Table();

    private final Panel panel;
    private final PatienceMeter patience;
    private final DfLabel cost;
    /** "Look closer", or "Back to the haggle" once every clue is found. */
    private final GameButton look;

    private HaggleView view;
    private SaveProblem errorShown;
    private ModalCard pauseCard;
    private Insets insets = Insets.NONE;

    /** @param onSettings the Pause card's Settings: the app pushes Settings over this screen */
    public InspectScreen(Styles styles, HaggleFlow flow, PlatformServices platform, ModalQueue modals,
            Runnable onSettings) {
        this.styles = styles;
        this.flow = flow;
        this.modals = modals;
        this.onSettings = onSettings;
        setFillParent(true);

        up = GameButton.icon(styles, Icons.BACK, Strings.text(Strings.BACK)).onTap(flow::closeInspect);
        top.add(up).left();
        top.add(new DfLabel(styles, Strings.text(Strings.INSPECT), Type.TITLE, Palette.TEXT)).left()
                .padLeft(Space.S8).expandX();

        picture = new ItemPicture(styles, platform, ItemPicture.LARGE);
        name = wrapped(new DfLabel(styles, "", Type.LABEL, Palette.TEXT));
        condition = wrapped(new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED));
        fake = wrapped(new DfLabel(styles, "", Type.BODY, Palette.LOSS));
        Table named = new Table();
        named.add(name).growX().left().row();
        named.add(condition).growX().left().padTop(Space.S4).row();
        fakeRow = named.add(fake).growX().left();
        // The price on the table shows here too, as on the haggle: what the look is for (DESIGN §0, §10 Q15).
        item = new GoodsRow(picture, named, new PriceTag(styles), null, name, condition, fake);

        middle.top().left();
        errorRow = middle.add((Actor) null).growX();
        middle.row();
        middle.add(item).growX().row();
        middle.add(new DfLabel(styles, Strings.text(Strings.CLUES), Type.LABEL, Palette.TEXT)).left()
                .padTop(Space.BETWEEN).row();
        middle.add(clues).growX().padTop(Space.S12).padBottom(Space.S16).row();
        scroll = new ScrollPane(middle);
        // Never sideways: a line too long wraps at the screen's edge (DESIGN §6).
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        scroll.setupOverscroll(Space.S32, 30, 200);

        patience = new PatienceMeter(styles);
        cost = wrapped(new DfLabel(styles, "", Type.BODY, Palette.TEXT));
        look = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(Strings.LOOK_CLOSER));
        look.onTap(this::lookOrBack);
        panel = new Panel(styles, true);
        panel.add(patience).growX().left().row();
        panel.add(cost).growX().left().padTop(Space.S8).row();
        panel.add(new ActionRow(false).button(look)).growX().padTop(Space.S16);

        addActor(top);
        addActor(scroll);
        addActor(panel);
    }

    private static DfLabel wrapped(DfLabel label) {
        label.setWrap(true, Align.left);
        return label;
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.INSPECT;
    }

    /** On top, or back on top with Settings gone: the item as it stands, and Pause again if it's paused. */
    @Override
    public void shown() {
        pauseCard = null;
        flow.attach(this);
    }

    @Override
    public void setInsets(Insets next) {
        if (!next.equals(insets)) {
            insets = next;
            invalidate();
        }
    }

    @Override
    public void render(HaggleStep step, long chosenOffer) {
        // A result never shows here: the flow closes Inspect first, and the haggle shows it (HE-12).
        if (step.haggle() == null) {
            return;
        }
        view = step.haggle();
        InspectView inspect = view.inspect();
        picture.show(inspect.artKit());
        name.setText(Strings.text(inspect.itemLineId()));
        condition.setText(Strings.condition(inspect.condition()));
        // Nothing says fake until a found clue gives it away (F4); then its worth is its scrap value.
        if (inspect.knownFake()) {
            fake.setText(Strings.price(Strings.FAKE, view.marketPrice()));
            fakeRow.setActor(fake).padTop(Space.S8);
        } else {
            fake.setText("");
            fakeRow.clearActor();
            fakeRow.padTop(0);
        }
        item.showPrice(view);
        showClues(inspect);
        patience.show(view.patience(), view.patienceMax());
        cost.setText(Strings.text(costLineId(view)));
        look.setText(Strings.text(inspect.moreToFind() ? Strings.LOOK_CLOSER : Strings.BACK_TO_HAGGLE));
        applyControls();
        invalidate();
    }

    /**
     * What the panel says a look costs (Q4): a point of the customer's patience; when it's their last, that they'll
     * leave (HE-12); with nothing left to find, that every clue is checked.
     */
    static String costLineId(HaggleView haggle) {
        InspectView inspect = haggle.inspect();
        if (!inspect.moreToFind()) {
            return Strings.ALL_CHECKED;
        }
        boolean last = haggle.patience() <= inspect.patienceCost();
        return haggle.aboutCustomer(last ? Strings.LOOK_LAST : Strings.LOOK_COSTS);
    }

    /** One row a clue, in the item's order: its kind, then what it showed, or "Not checked yet" (F4 AC1). */
    private void showClues(InspectView inspect) {
        clues.clearChildren();
        boolean first = true;
        for (InspectView.Row clue : inspect.rows()) {
            Table row = new Table();
            row.add(new DfLabel(styles, Strings.clueKind(clue.kindId()), Type.CAPTION, Palette.TEXT_MUTED)).left()
                    .row();
            String said = Strings.text(clue.found() ? clue.lineId() : Strings.NOT_CHECKED);
            row.add(wrapped(new DfLabel(styles, said, Type.BODY, clue.found() ? Palette.TEXT : Palette.TEXT_MUTED)))
                    .growX().left().padTop(Space.S4).row();
            if (clue.givesAway()) {
                // The words carry it, never the colour alone (DESIGN §2.3).
                Table away = new Table();
                away.add(new DfLabel(styles, String.valueOf(Icons.ERROR), Type.ICON, Palette.LOSS)).top()
                        .padRight(Space.GAP);
                away.add(wrapped(new DfLabel(styles, Strings.text(Strings.GIVES_AWAY), Type.BODY, Palette.LOSS)))
                        .growX().left();
                row.add(away).growX().left().padTop(Space.S4);
            }
            clues.add(row).growX().left().padTop(first ? 0 : Space.S16).row();
            first = false;
        }
    }

    private void lookOrBack() {
        if (view != null && view.inspect().moreToFind()) {
            flow.inspect(look);
        } else {
            flow.closeInspect();
        }
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        look.setBusy(busy, look == tapped);
        up.setBusy(busy, false);
    }

    @Override
    public void showPause(boolean paused) {
        if (paused && pauseCard == null && view != null) {
            pauseCard = Cards.pause(styles, view, errorShown == null, flow::resume, onSettings);
            modals.show(pauseCard);
        } else if (!paused && pauseCard != null) {
            pauseCard = null;
            modals.hide();
        }
        applyControls();
    }

    @Override
    public void saveHealth(SaveHealth health) {
        SaveProblem problem = health.isOk() ? null : health.problem();
        if (problem == errorShown) {
            return;
        }
        errorShown = problem;
        if (problem == null) {
            errorRow.clearActor();
            errorRow.padBottom(0);
        } else {
            String words = Strings.text(problem == SaveProblem.STORAGE_FULL ? Strings.STORAGE_FULL : Strings.SAVE_FAILED);
            errorRow.setActor(new Banner(styles, Banner.Kind.ERROR, words));
            errorRow.padBottom(Space.BETWEEN);
            // At the top of the middle, scrolled to, so it's never out of sight.
            scroll.setScrollY(0);
            scroll.updateVisualScroll();
        }
        if (pauseCard != null) {
            // Its line says whether the haggle is saved, and a commit still running when Pause opened can fail.
            pauseCard = Cards.pause(styles, view, problem == null, flow::resume, onSettings);
            modals.show(pauseCard);
        }
        invalidateHierarchy();
    }

    /** The controls rest while a card is up, so one marigold button shows at a time (DESIGN §10, 3). */
    private void applyControls() {
        boolean open = view != null && !modals.isShowing();
        up.setDisabled(!open);
        look.setDisabled(!open);
    }

    @Override
    public void layout() {
        float d = styles.density;
        float left = insets.left / d;
        float right = insets.right / d;
        float topInset = insets.top / d;
        float bottom = insets.bottom / d;
        float width = getWidth();
        float inner = width - left - right - 2 * Space.SIDE;
        panel.padLeft(left + Space.PANEL).padRight(right + Space.PANEL).padBottom(bottom + Space.PANEL);
        panel.setWidth(width);
        panel.invalidate();
        panel.validate();
        panel.invalidate();
        float panelHeight = panel.getPrefHeight();
        panel.setBounds(0, 0, width, panelHeight);
        float topHeight = top.getPrefHeight();
        top.setBounds(left + Space.SIDE, getHeight() - topInset - topHeight, inner, topHeight);
        // What doesn't fit between the top and the panel scrolls: it reflows, and never clips (DESIGN §6).
        scroll.setBounds(left + Space.SIDE, panelHeight, inner, Math.max(0, top.getY() - Space.S8 - panelHeight));
        top.validate();
        scroll.validate();
        panel.validate();
    }
}
