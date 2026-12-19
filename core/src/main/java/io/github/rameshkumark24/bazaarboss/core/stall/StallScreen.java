package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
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
import io.github.rameshkumark24.bazaarboss.core.ui.GoalBar;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.Panel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * The stall, home (APP-FLOW row 2; PRD F6; DESIGN, "The stall"): the top bar with the gear and the cash; the goal
 * bar; the middle ({@link StallMiddle}): any banner, the awning, the day and reputation, the counter with its
 * display slots, and while trading the customers waiting; then the bottom panel, by the day's phase: "Open the
 * stall", "Close for the day", or "Day N done" with "Start Day N+1". It renders what {@link StallFlow} hands it
 * and decides nothing. Back asks "Leave the game?" (F15 AC6; BackDispatcher).
 */
public final class StallScreen extends WidgetGroup implements StallDisplay, ScreenRouter.Screen, StallMiddle.Taps {

    private final Styles styles;
    private final PlatformServices platform;
    private final StallFlow flow;
    private final ModalQueue modals;

    private final Table top = new Table();
    private final Table purse = new Table();
    private final DfLabel cash;
    private final GameButton gear;
    private final GoalBar goal;
    private final StallMiddle content;
    private final ScrollPane scroll;
    private final Panel panel;
    /** The morning's and the evening's one marigold button: "Open the stall", "Start Day N+1". */
    private final GameButton primary;
    private final GameButton close;

    private StallStep step;
    private SaveHealth health = SaveHealth.OK;
    private SaveProblem errorShown;
    private Banner errorBanner;
    private Banner notice;
    private Insets insets = Insets.NONE;

    /** @param onSettings the gear: the app pushes Settings over the stall */
    public StallScreen(Styles styles, StallFlow flow, PlatformServices platform, ModalQueue modals,
            Runnable onSettings) {
        this.styles = styles;
        this.platform = platform;
        this.flow = flow;
        this.modals = modals;
        setFillParent(true);

        gear = GameButton.icon(styles, Icons.SETTINGS, Strings.text(Strings.SETTINGS)).onTap(onSettings);
        cash = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        purse.add(new DfLabel(styles, String.valueOf(Icons.COIN), Type.ICON, Palette.TEXT_MUTED)).padRight(Space.S8);
        purse.add(cash);
        top.add(gear).left();
        top.add().expandX();
        top.add(purse).right();
        goal = new GoalBar(styles);

        content = new StallMiddle(styles, platform, this);
        scroll = new ScrollPane(content);
        // Never sideways: the content takes the screen's width, and what doesn't fit wraps (DESIGN §6; DV-2).
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        scroll.setupOverscroll(Space.S32, 30, 200);

        primary = GameButton.labelled(styles, GameButton.Kind.PRIMARY, "");
        primary.onTap(() -> {
            if (step.morning()) {
                flow.open(primary);
            } else if (step.evening()) {
                flow.startNextDay(primary);
            }
        });
        close = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.CLOSE_DAY));
        close.onTap(() -> flow.closeForTheDay(close));
        panel = new Panel(styles, true);

        addActor(top);
        addActor(goal);
        addActor(scroll);
        addActor(panel);
        flow.attach(this);
    }

    /** Debug builds and the desktop window: a long press on the cash opens the dev menu (LLD §1). */
    public void onCashLongPress(Runnable action) {
        purse.setTouchable(Touchable.enabled);
        purse.addListener(new ActorGestureListener() {
            @Override
            public boolean longPress(Actor actor, float x, float y) {
                action.run();
                return true;
            }
        });
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.STALL;
    }

    @Override
    public void setInsets(Insets next) {
        if (!next.equals(insets)) {
            insets = next;
            invalidate();
        }
    }

    /** Back on top, the haggle or Settings gone: the stall as it stands. */
    @Override
    public void shown() {
        flow.attach(this);
    }

    @Override
    public void render(StallStep next) {
        boolean fresh = next != step;
        step = next;
        cash.setText(IndianNumberFormat.rupees(next.cash()));
        goal.show(next.goal().progress(), next.goal().target());
        content.show(next);
        if (fresh) {
            // HE-7's notice: an info banner, which leaves by itself after 4 s (DESIGN §2.7, row 10).
            notice = next.noticeLineId() == null ? null
                    : new Banner(styles, Banner.Kind.INFO, Strings.text(next.noticeLineId()));
            showBanners();
        }
        showPanel(next);
        applyControls();
        invalidate();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        primary.setBusy(busy, primary == tapped);
        close.setBusy(busy, close == tapped);
        gear.setBusy(busy, false);
    }

    @Override
    public void saveHealth(SaveHealth next) {
        SaveProblem problem = next.isOk() ? null : next.problem();
        health = next;
        if (problem == errorShown) {
            return;
        }
        errorShown = problem;
        errorBanner = problem == null ? null : new Banner(styles, Banner.Kind.ERROR,
                Strings.text(problem == SaveProblem.STORAGE_FULL ? Strings.STORAGE_FULL : Strings.SAVE_FAILED));
        showBanners();
        if (errorBanner != null) {
            // At the top of the middle, scrolled to, so it's never out of sight (DESIGN §2.7, row 10).
            scroll.setScrollY(0);
            scroll.updateVisualScroll();
        }
    }

    /** Back at the stall, with no card up: "Leave the game?" (F15 AC6; APP-FLOW §1.7). Stay is back's own. */
    public void askLeave() {
        ModalCard card = new ModalCard(styles, Strings.text(Strings.LEAVE_TITLE))
                .line(Strings.text(health.isOk() ? Strings.LEAVE_BODY : Strings.LEAVE_UNSAVED), Type.BODY,
                        Palette.TEXT);
        card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.STAY))
                .onTap(this::hideCard));
        card.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(Strings.LEAVE_GAME))
                .onTap(() -> Gdx.app.exit()));
        showCard(card.onBack(this::hideCard).done());
    }

    /** An empty slot: the items off display, to choose one for it (F6 AC2). Close is back's. */
    @Override
    public void emptySlot(int slot) {
        Table items = new Table();
        for (StallStep.Item item : step.offDisplay()) {
            long id = item.itemId();
            ItemPicture picture = new ItemPicture(styles, platform, ItemPicture.ROW).show(item.artKit());
            items.add(new ListRow(styles, picture, Strings.text(item.itemLineId()), Strings.condition(item.condition()),
                    () -> {
                        hideCard();
                        flow.putOnDisplay(id, slot, null);
                    })).growX().row();
        }
        ScrollPane list = new ScrollPane(items);
        list.setScrollingDisabled(true, false);
        ModalCard card = new ModalCard(styles, Strings.text(Strings.PUT_ON_DISPLAY)).content(list);
        card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.CLOSE))
                .onTap(this::hideCard));
        showCard(card.onBack(this::hideCard).done());
    }

    /** A displayed item comes off at once: it can be put back, so nothing asks first (DESIGN §7). */
    @Override
    public void displayed(StallStep.Item item) {
        flow.takeOffDisplay(item.itemId(), null);
    }

    @Override
    public void waiting(long visitId) {
        flow.serve(visitId, null);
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
        goal.setWidth(inner);
        goal.invalidate();
        goal.validate();
        goal.invalidate();
        float goalHeight = goal.getPrefHeight();
        goal.setBounds(left + Space.SIDE, top.getY() - Space.S8 - goalHeight, inner, goalHeight);
        float scrollTop = goal.getY() - Space.S8;
        // What doesn't fit between the goal bar and the panel scrolls: it reflows, and never clips (DESIGN §6).
        scroll.setBounds(left + Space.SIDE, panelHeight, inner, Math.max(0, scrollTop - panelHeight));
        // Laid out here, inside this group's own validate, so wrapped lines settle in the same frame.
        top.validate();
        goal.validate();
        scroll.validate();
        panel.validate();
    }

    /** The panel by the day's phase: the morning's line and "Open the stall"; "Close for the day"; the evening. */
    private void showPanel(StallStep at) {
        panel.clearChildren();
        if (at.morning()) {
            panel.add(line(Strings.text(Strings.MORNING), Type.BODY)).growX().left().row();
            primary.setText(Strings.text(Strings.OPEN_STALL));
            panel.add(new ActionRow(false).button(primary)).growX().padTop(Space.S16);
        } else if (at.evening()) {
            // "Day N done": a placeholder for the kanakku until Phase 19 (F6 AC7).
            panel.add(line(Strings.count(Strings.DAY_DONE, at.dayNumber()), Type.TITLE)).growX().left().row();
            panel.add(line(Strings.text(Strings.EVENING), Type.BODY)).growX().left().padTop(Space.S8).row();
            primary.setText(Strings.count(Strings.START_DAY, at.dayNumber() + 1L));
            panel.add(new ActionRow(false).button(primary)).growX().padTop(Space.S16);
        } else {
            panel.add(new ActionRow(true).button(close)).growX();
        }
        panel.invalidateHierarchy();
    }

    private DfLabel line(String text, Type type) {
        DfLabel label = new DfLabel(styles, text, type, type == Type.BODY ? Palette.TEXT_MUTED : Palette.TEXT);
        label.setWrap(true, Align.left);
        return label;
    }

    private void showBanners() {
        content.showBanners(errorBanner, notice != null && notice.hasActions() ? notice : null);
        invalidate();
    }

    private void showCard(ModalCard card) {
        modals.show(card);
        applyControls();
        Gdx.graphics.requestRendering();
    }

    private void hideCard() {
        modals.hide();
        applyControls();
        Gdx.graphics.requestRendering();
    }

    /** The controls rest while a card is up, so one marigold button shows at a time (DESIGN §10, 3). */
    private void applyControls() {
        boolean open = step != null && !modals.isShowing();
        primary.setDisabled(!open);
        close.setDisabled(!open || !step.canClose());
        gear.setDisabled(!open);
    }
}
