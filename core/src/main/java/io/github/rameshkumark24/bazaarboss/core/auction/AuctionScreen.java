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
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.Purse;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import java.util.ArrayList;
import java.util.List;

/**
 * The morning auction (APP-FLOW row 5; PRD F5; Phase 17): the top bar with Pause and cash; the middle
 * ({@link AuctionMiddle}): the rivals, the lot, the price and the countdown; then the panel with Leave and the bid
 * buttons, the least bid the one marigold button. During the peek that button is "Start bidding". Only a button that
 * works is there (Phase 30j): when the player can't bid, the line above says why, or that they're winning (DR17, HE-4,
 * HE-8). The frame is {@link ScreenFrame}'s. It renders what {@link AuctionFlow} hands it and decides nothing; while
 * it's up and running it asks for every frame, and each frame moves the clock.
 */
public final class AuctionScreen extends ScreenFrame implements AuctionDisplay, ScreenRouter.Screen {

    private final AuctionFlow flow;
    private final ModalQueue modals;
    private final Runnable onSettings;
    private final Purse purse;
    private final GameButton pause;
    private final AuctionMiddle content;
    private final DfLabel panelLine;
    private final GameButton leave;
    private final Table actions = new Table();
    private final Cell<Table> actionsRow;
    private final List<GameButton> bids = new ArrayList<>();
    private AuctionStep step;
    private boolean pauseUp;
    private boolean leaveUp;
    private ModalCard card;

    /** @param onSettings the Pause card's Settings: the app pushes Settings over this screen */
    public AuctionScreen(Styles styles, AuctionFlow flow, PlatformServices platform, ModalQueue modals,
            Runnable onSettings) {
        super(styles);
        this.flow = flow;
        this.modals = modals;
        this.onSettings = onSettings;
        pause = GameButton.icon(styles, Icons.PAUSE, Strings.text(UiLine.PAUSE)).onTap(flow::pause);
        purse = cashBar(pause);
        content = new AuctionMiddle(styles, platform);
        middle(content);
        panelLine = new DfLabel(styles, "", Type.BODY, Palette.TEXT_MUTED);
        panelLine.setWrap(true, Align.left);
        leave = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.LEAVE)).onTap(flow::askLeave);
        panel.add(panelLine).growX().left().row();
        actionsRow = panel.add(actions).growX().padTop(Space.S16);
        flow.attach(this);
    }

    /** On a short screen the lot, its price and the time stay in sight (K25). */
    @Override
    protected void fit(boolean tight, boolean narrow) {
        content.fit(tight);
        actionsRow.padTop(tight ? Space.S8 : Space.S16);
        leave.tight(tight);
        for (GameButton button : bids) {
            button.tight(tight);
        }
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.AUCTION;
    }

    /**
     * On top: pushed, or back from Settings. The router cleared the cards as it changed screens, so none of this
     * screen's is up any more, Pause included; the flow shows its card again (a restart's paused auction, F5 AC8).
     */
    @Override
    public void shown() {
        card = null;
        pauseUp = false;
        leaveUp = false;
        flow.attach(this);
    }

    /** The clock: each frame moves it by the frame's own time, clamped (HE-5), after the frame's taps (HE-6). */
    @Override
    public void act(float delta) {
        super.act(delta);
        flow.frame(Gdx.graphics.getDeltaTime());
        if (flow.running()) {
            Gdx.graphics.requestRendering();
        }
    }

    @Override
    public void render(AuctionStep now) {
        step = now;
        purse.show(now.cash());
        if (now.result() != null) {
            if (card == null) {
                showCard(AuctionCards.result(styles, now.result(), () -> flow.next(ModalCard.actionOf(card))));
            }
            applyControls();
            return;
        }
        AuctionView view = now.auction();
        content.show(view, pauseUp || leaveUp);
        showBids(view);
        boolean leads = view.leader() == AuctionView.Leader.PLAYER;
        panelLine.setText(panelLine(view));
        panelLine.setTextColor(leads ? Palette.PROFIT : Palette.TEXT_MUTED);
        applyControls();
        invalidate();
    }

    @Override
    public void clock(int peekRemainingMs, int countdownMs) {
        content.clock(peekRemainingMs, countdownMs);
    }

    @Override
    public void showPause(boolean paused) {
        if (paused == pauseUp) {
            return;
        }
        pauseUp = paused;
        if (paused) {
            showCard(AuctionCards.pause(styles, flow::resume, onSettings));
        } else {
            hideCard();
        }
        rerender();
    }

    @Override
    public void askLeave(boolean asking) {
        if (asking == leaveUp) {
            return;
        }
        leaveUp = asking;
        if (asking) {
            showCard(AuctionCards.leave(styles, step.auction().special(),
                    () -> flow.leave(ModalCard.actionOf(card)), flow::stay));
        } else {
            hideCard();
        }
        rerender();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        for (GameButton button : bids) {
            button.setBusy(busy, button == tapped);
        }
        leave.setBusy(busy, leave == tapped);
        pause.setBusy(busy, pause == tapped);
        ModalCard.setBusy(card, busy, tapped);
    }

    @Override
    public void saveHealth(SaveHealth health) {
        if (saveHealthChanged(health)) {
            content.showError(saveBanner());
            invalidate();
        }
    }

    /** The bid buttons, smallest last: it's the marigold one, beside Leave (DESIGN §10, 3). */
    private void showBids(AuctionView view) {
        while (bids.size() < view.bids().size()) {
            int index = bids.size();
            GameButton button = GameButton.labelled(styles, index == 0 ? GameButton.Kind.PRIMARY
                    : GameButton.Kind.SECONDARY, "");
            button.onTap(() -> tapped(index, button));
            bids.add(button);
            ActionRow row = new ActionRow(true).button(leave);
            for (int i = bids.size() - 1; i >= 0; i--) {
                row.button(bids.get(i));
            }
            actions.clearChildren();
            actions.add(row).growX();
        }
        for (int i = 0; i < bids.size(); i++) {
            AuctionView.Bid bid = view.bids().get(i);
            GameButton button = bids.get(i);
            button.setText(view.peeking() ? Strings.text(UiLine.START_BIDDING) : Strings.price(UiLine.BID, bid.amount()));
            // Hidden, not gone: nothing else in the row moves while the bidding runs.
            button.setVisible(works(view, i));
        }
    }

    /** Whether button {@code i} does anything now: a grey button explains nothing, so there's none (Phase 30j). */
    private static boolean works(AuctionView view, int i) {
        return view.peeking() ? i == 0 : view.paused() || view.bids().get(i).refusal() == null;
    }

    private void tapped(int index, GameButton button) {
        if (step.auction() != null && step.auction().peeking()) {
            flow.startBidding(button);
        } else {
            flow.bid(index, button);
        }
    }

    /** What the panel says: the peek can end now, the player is winning, or why they can't bid (DR17, HE-4, HE-8). */
    static String panelLine(AuctionView view) {
        if (view.peeking()) {
            return Strings.text(UiLine.BIDDING_OPENS);
        }
        Rejected why = view.bids().get(0).refusal();
        if (why == Rejected.LEADING) {
            return Strings.text(UiLine.HOLD_THE_LEAD);
        }
        if (why == Rejected.OVER_CASH) {
            return Strings.text(UiLine.PAST_YOUR_CASH);
        }
        return why == Rejected.GODOWN_FULL ? Strings.text(UiLine.NO_ROOM_FOR_THE_LOT) : "";
    }

    /** The controls rest while a card is up, so one marigold button shows at a time (DESIGN §10, 3). */
    private void applyControls() {
        AuctionView view = step == null ? null : step.auction();
        boolean open = view != null && card == null;
        content.showGenie(open);
        pause.setDisabled(!open);
        leave.setDisabled(!open);
        for (int i = 0; i < bids.size(); i++) {
            bids.get(i).setDisabled(!open || !works(view, i) || view.paused());
        }
    }

    private void rerender() {
        if (step != null && step.auction() != null) {
            render(step);
        } else {
            applyControls();
        }
    }

    /** This card, if the screen is on top: under Settings it waits, and {@link #shown} brings it back. */
    private void showCard(ModalCard next) {
        if (onTop()) {
            card = next;
            modals.show(next);
        }
        applyControls();
    }

    private void hideCard() {
        if (card != null) {
            card = null;
            if (onTop()) {
                modals.hide();
            }
        }
        applyControls();
    }

    /** Whether the router shows this screen: it takes the ones under the top off the stage. */
    private boolean onTop() {
        return ScreenLayer.onTop(this);
    }
}
