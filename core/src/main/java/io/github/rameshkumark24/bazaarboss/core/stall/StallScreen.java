package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.ui.Banner;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.GenieTips;
import io.github.rameshkumark24.bazaarboss.core.ui.GoalBar;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.Purse;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieWords;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import java.util.Objects;

/**
 * The stall, home (APP-FLOW row 2; PRD F6; DESIGN, "The stall"): the top bar with the gear, mute and the cash; the goal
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
    /** Sound on or off (F14; Phase 23). It works even while a step saves: a mute is wanted now. */
    private final SoundButton sound;
    private final GoalBar goal;
    private final StallMiddle content;
    /** The morning's and the evening's one marigold button: "Open the stall", "Start Day N+1". */
    private final GameButton primary;
    /** The morning's "Open the stall", beside "Go to the auction" while the auction is still to come (Phase 17). */
    private final GameButton skip;
    private final GameButton close;

    private StallStep step;
    private Banner notice;
    /** The first-time hint, until its "Got it" (F1; Phase 22), and its line; null with none. */
    private Banner hint;
    private String hintShown;
    /** The flow's card that's up, or null: low cash (F11; Phase 20), or the welcome-back lot (Phase 20a). */
    private ModalCard card;

    /** @param onSettings the gear: the app pushes Settings over the stall */
    public StallScreen(Styles styles, StallFlow flow, PlatformServices platform, ModalQueue modals,
            PlayerSettings settings, Runnable onSettings) {
        super(styles);
        this.platform = platform;
        this.flow = flow;
        this.modals = modals;

        gear = gear(onSettings);
        sound = new SoundButton(styles, settings);
        purse = cashBar(gear, sound.button());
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
        skip = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(UiLine.OPEN_STALL));
        skip.onTap(() -> flow.open(skip));
        close = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CLOSE_DAY));
        close.onTap(() -> flow.closeForTheDay(close));
        flow.attach(this);
    }

    /** On a short screen the special and the customers come before the counter (K32). */
    @Override
    protected void fit(boolean tight, boolean narrow) {
        content.fit(tight);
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

    /** Back on top, the haggle or Settings gone: the stall as it stands, and the sound as Settings left it. */
    @Override
    public void shown() {
        card = null;
        sound.show();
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
            if (!Objects.equals(next.hintId(), hintShown)) {
                hintShown = next.hintId();
                hint = hintShown == null ? null : hintBanner(hintShown);
            }
            showBanners();
        }
        showPanel(next);
        applyControls();
        // An item taken off display, on a short screen's scrolled-down page: the next tap there mustn't meet a customer.
        keepScroll();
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
        ModalCard.setBusy(card, busy, tapped);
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
    public void showCard(StallCardFlow.Card which) {
        if (which == null) {
            if (card != null) {
                card = null;
                hideCard();
            }
        } else if (ScreenLayer.onTop(this) && !step.kanakkuOpen()) {
            card = StallCards.of(which, styles, platform, step, flow.cards());
            showCard(card);
        }
    }

    /** Back at the stall, with no card up: "Leave the game?" (F15 AC6; APP-FLOW §1.7). Stay is back's own. */
    public void askLeave() {
        showCard(StallCards.leave(styles, saved(), this::hideCard));
    }

    /** An empty slot: the items it can take, to choose one for it (F6 AC2, HE-7). Close is back's. */
    @Override
    public void emptySlot(int slot) {
        showCard(StallCards.putOnDisplay(styles, platform, step.canPutOn(), itemId -> {
            hideCard();
            flow.putOnDisplay(itemId, slot, null);
        }, this::hideCard));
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
        flow.cards().help();
    }

    /** A tap on the genie (F22): what it says now, and the hints again. */
    @Override
    public void genie() {
        if (!modals.isShowing()) {
            flow.genieAsked();
            showCard(GenieTips.card(styles, GenieWords.stall(step), GenieWords.tips(step), this::hideCard));
        }
    }

    @Override
    public void special() {
        flow.claimSpecial();
    }

    @Override
    public void starterLot() {
        flow.cards().starterLot();
    }

    /** The panel by the day's phase: the morning's line and "Open the stall"; "Close for the day"; the evening. */
    private void showPanel(StallStep at) {
        panel.clearChildren();
        if (at.morning() && at.auctionAvailable()) {
            panel.add(line(Strings.text(UiLine.MORNING_AUCTION), Type.BODY)).growX().left().row();
            primary.setText(Strings.text(UiLine.GO_TO_AUCTION));
            panel.add(new ActionRow(false).button(skip).button(primary)).growX().padTop(Space.S16);
        } else if (at.morning()) {
            panel.add(line(Strings.text(at.auctionDone() ? UiLine.AUCTION_DONE : UiLine.MORNING), Type.BODY))
                    .growX().left().row();
            primary.setText(Strings.text(UiLine.OPEN_STALL));
            panel.add(new ActionRow(false).button(primary)).growX().padTop(Space.S16);
        } else if (at.evening()) {
            // The kanakku has been seen, and the next day waits for the player (F6 AC7; Phase 19).
            panel.add(line(Strings.count(UiLine.DAY_DONE, at.dayNumber()), Type.TITLE)).growX().left().row();
            panel.add(line(Strings.text(UiLine.EVENING), Type.BODY)).growX().left().padTop(Space.S8).row();
            primary.setText(Strings.count(UiLine.START_DAY, at.dayNumber() + 1L));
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
        content.showBanners(saveBanner(), notice != null && notice.hasActions() ? notice : null, hint);
        invalidate();
    }

    private Banner hintBanner(String hintId) {
        Banner banner = new Banner(styles, Banner.Kind.HINT, Strings.text(hintId)).voiced(hintId);
        return banner.action(Strings.text(UiLine.GOT_IT), () -> flow.dismissHint(banner));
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
        content.showGenie(open && hint == null);
    }
}
