package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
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
import io.github.rameshkumark24.bazaarboss.core.ui.Purse;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;

/**
 * The stall, home (APP-FLOW row 2; PRD F6; DESIGN, "The stall"): the top bar with the gear and the cash; the goal
 * bar; the middle ({@link StallMiddle}): any banner, the awning, the day and reputation, the counter with its
 * display slots, and while trading the customers waiting; then the bottom panel, by the day's phase: "Open the
 * stall", "Close for the day", or "Day N done" with "Start Day N+1"; the frame is {@link ScreenFrame}'s. It renders
 * what {@link StallFlow} hands it and decides nothing. Back asks "Leave the game?" (F15 AC6; BackDispatcher).
 */
public final class StallScreen extends ScreenFrame implements StallDisplay, ScreenRouter.Screen, StallMiddle.Taps {

    private final PlatformServices platform;
    private final StallFlow flow;
    private final ModalQueue modals;

    private final Purse purse;
    private final GameButton gear;
    private final GoalBar goal;
    private final StallMiddle content;
    /** The morning's and the evening's one marigold button: "Open the stall", "Start Day N+1". */
    private final GameButton primary;
    /** The morning's "Open the stall", beside "Go to the auction" while the auction is still to come (Phase 17). */
    private final GameButton skip;
    private final GameButton close;

    private StallStep step;
    private Banner notice;
    /** The flow's card that's up, or null: low cash (F11; Phase 20), or the welcome-back lot (Phase 20a). */
    private ModalCard card;

    /** @param onSettings the gear: the app pushes Settings over the stall */
    public StallScreen(Styles styles, StallFlow flow, PlatformServices platform, ModalQueue modals,
            Runnable onSettings) {
        super(styles);
        this.platform = platform;
        this.flow = flow;
        this.modals = modals;

        gear = GameButton.icon(styles, Icons.SETTINGS, Strings.text(Strings.SETTINGS)).onTap(onSettings);
        purse = new Purse(styles);
        top.add(gear).left();
        top.add().expandX();
        top.add(purse).right();
        goal = new GoalBar(styles);
        underTop(goal);

        content = new StallMiddle(styles, platform, this);
        middle(content);

        primary = GameButton.labelled(styles, GameButton.Kind.PRIMARY, "");
        primary.onTap(() -> {
            if (step.morning() && step.auctionAvailable()) {
                flow.goToAuction(primary);
            } else if (step.morning()) {
                flow.open(primary);
            } else if (step.evening()) {
                flow.startNextDay(primary);
            }
        });
        // Opening the stall skips the auction: the morning offers both, side by side (APP-FLOW §2.2; Phase 17).
        skip = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(Strings.OPEN_STALL));
        skip.onTap(() -> flow.open(skip));
        close = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.CLOSE_DAY));
        close.onTap(() -> flow.closeForTheDay(close));
        flow.attach(this);
    }

    /** Debug builds and the desktop window: a long press on the cash opens the dev menu (LLD §1). */
    public void onCashLongPress(Runnable action) {
        purse.onLongPress(action);
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.STALL;
    }

    /** Back on top, the haggle or Settings gone: the stall as it stands. */
    @Override
    public void shown() {
        card = null;
        flow.attach(this);
    }

    @Override
    public void render(StallStep next) {
        boolean fresh = next != step;
        step = next;
        purse.show(next.cash());
        goal.show(next.goal());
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
        skip.setBusy(busy, skip == tapped);
        close.setBusy(busy, close == tapped);
        gear.setBusy(busy, false);
        content.godownButton().setBusy(busy, false);
        content.helpButton().setBusy(busy, false);
        content.starterLotButton().setBusy(busy, false);
        GameButton action = card == null ? null : (GameButton) card.findActor(LowCashCards.ACTION);
        if (action != null) {
            action.setBusy(busy, action == tapped);
        }
    }

    @Override
    public void saveHealth(SaveHealth health) {
        if (saveHealthChanged(health)) {
            showBanners();
        }
    }

    /**
     * The ways out when broke, or the loan's terms (F11), or the welcome-back lot (F6 AC6). While another screen covers
     * the stall, it waits.
     */
    @Override
    public void showCard(StallFlow.Card which) {
        if (which == null) {
            if (card != null) {
                card = null;
                hideCard();
            }
        } else if (getParent() != null && !step.kanakkuOpen()) {
            card = cardOf(which);
            showCard(card);
        }
    }

    private ModalCard cardOf(StallFlow.Card which) {
        switch (which) {
            case STARTER_LOT:
                return StarterLotCard.of(styles, platform, step.starterLot(), flow);
            case WAYS_OUT:
                return LowCashCards.ways(styles, step.lowCash(), flow);
            default:
                return LowCashCards.terms(styles, step.lowCash(), flow);
        }
    }

    /** Back at the stall, with no card up: "Leave the game?" (F15 AC6; APP-FLOW §1.7). Stay is back's own. */
    public void askLeave() {
        ModalCard leave = new ModalCard(styles, Strings.text(Strings.LEAVE_TITLE))
                .line(Strings.text(saved() ? Strings.LEAVE_BODY : Strings.LEAVE_UNSAVED), Type.BODY,
                        Palette.TEXT);
        leave.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.STAY))
                .onTap(this::hideCard));
        leave.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(Strings.LEAVE_GAME))
                .onTap(() -> Gdx.app.exit()));
        showCard(leave.onBack(this::hideCard).done());
    }

    /** An empty slot: the items it can take, to choose one for it (F6 AC2, HE-7). Close is back's. */
    @Override
    public void emptySlot(int slot) {
        Table items = new Table();
        for (StallStep.Item item : step.canPutOn()) {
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
        ModalCard choose = new ModalCard(styles, Strings.text(Strings.PUT_ON_DISPLAY)).content(list);
        choose.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.CLOSE))
                .onTap(this::hideCard));
        showCard(choose.onBack(this::hideCard).done());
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
    public void godown() {
        flow.goToGodown();
    }

    @Override
    public void help() {
        flow.help();
    }

    @Override
    public void special() {
        flow.claimSpecial();
    }

    @Override
    public void starterLot() {
        flow.starterLot();
    }

    /** The panel by the day's phase: the morning's line and "Open the stall"; "Close for the day"; the evening. */
    private void showPanel(StallStep at) {
        panel.clearChildren();
        if (at.morning() && at.auctionAvailable()) {
            panel.add(line(Strings.text(Strings.MORNING_AUCTION), Type.BODY)).growX().left().row();
            primary.setText(Strings.text(Strings.GO_TO_AUCTION));
            panel.add(new ActionRow(false).button(skip).button(primary)).growX().padTop(Space.S16);
        } else if (at.morning()) {
            panel.add(line(Strings.text(at.auctionDone() ? Strings.AUCTION_DONE : Strings.MORNING), Type.BODY))
                    .growX().left().row();
            primary.setText(Strings.text(Strings.OPEN_STALL));
            panel.add(new ActionRow(false).button(primary)).growX().padTop(Space.S16);
        } else if (at.evening()) {
            // The kanakku has been seen, and the next day waits for the player (F6 AC7; Phase 19).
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
        content.showBanners(saveBanner(), notice != null && notice.hasActions() ? notice : null);
        invalidate();
    }

    private void showCard(ModalCard next) {
        modals.show(next);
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
        skip.setDisabled(!open);
        close.setDisabled(!open || !step.canClose());
        gear.setDisabled(!open);
        content.godownButton().setDisabled(!open);
        content.helpButton().setDisabled(!open);
        content.starterLotButton().setDisabled(!open);
    }
}
