package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.Banner;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.GenieTips;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.Purse;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieWords;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import java.util.List;
import java.util.Objects;

/**
 * The haggle (APP-FLOW row 3; PRD F2): the top bar with Pause and cash (the goal bar is the stall's since Phase
 * 14); the middle ({@link HaggleMiddle}): any error banner and first-time hint, the customer, the item's drawing
 * with its name, worth and price tag and Inspect (Phase 15), what they say, and the offers so far; then the bottom
 * panel ({@link HagglePanel}): the quick chips and "Last price?", the slider, and Walk away, Accept and Offer, the one
 * marigold button. The middle scrolls when it doesn't fit (XL text on a small phone), and the controls stay inside the
 * safe insets: the frame is {@link ScreenFrame}'s. It renders what {@link HaggleFlow} hands it and decides nothing.
 * Its cards go through the app's {@link ModalQueue}, and what back does is BackDispatcher's (APP-FLOW §1.7).
 */
public final class HaggleScreen extends ScreenFrame implements HaggleDisplay, ScreenRouter.Screen {

    private final HaggleFlow flow;
    private final PlatformServices platform;

    private final Purse purse;
    private final GameButton pause;
    /** The first-time hint showing during a haggle, by its line; on a result, its card holds the hint instead. */
    private String hintShown;

    private final HaggleMiddle content;

    private final HagglePanel controls;

    private final ModalQueue modals;
    private final PauseCard pauseCard;
    private final ResultCard result;
    private HaggleView view;
    /** The visit whose haggle is drawn: a new customer's starts at the top of the middle, with their face. */
    private long visitDrawn = Long.MIN_VALUE;
    private final Rectangle excluded = new Rectangle();
    /** How many offers are drawn, and whether the last is still to be brought into sight, once it has laid out. */
    private int offersDrawn;
    private boolean justSaid;
    /** Where the last thing they said started the middle: {@link HaggleMiddle#startFor}. */
    private float startedAt;

    /**
     * @param sharing what the deal result's Share deal goes through (F12)
     * @param onSettings the Pause card's Settings: the app pushes Settings over this screen
     */
    public HaggleScreen(Styles styles, HaggleFlow flow, PlatformServices platform, BazaarSteps steps,
            ModalQueue modals, Sharing sharing, Runnable onSettings) {
        super(styles);
        this.modals = modals;
        this.flow = flow;
        this.platform = platform;
        pauseCard = new PauseCard(styles, flow, modals, onSettings);
        result = new ResultCard(styles, flow, modals, sharing);

        pause = GameButton.icon(styles, Icons.PAUSE, Strings.text(UiLine.PAUSE)).onTap(flow::pause);
        purse = cashBar(pause);

        content = new HaggleMiddle(styles, flow, platform);
        middle(content);

        controls = new HagglePanel(styles, flow, steps, panel, this::showTips);
        flow.attach(this);
    }

    /** On a short screen the same things take less height, so the face and what they say stay in sight (K14, K35). */
    @Override
    protected void fit(boolean tight, boolean narrow) {
        content.fit(tight, tight && narrow);
        controls.fit(tight);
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
        return ScreenRouter.Kind.HAGGLE;
    }

    /** Back on top, Settings gone: the haggle as it stands, its card (Pause or a result) shown again. */
    @Override
    public void shown() {
        pauseCard.gone();
        result.gone();
        flow.attach(this);
    }

    @Override
    public void render(HaggleStep step, long chosenOffer) {
        purse.show(step.cash());
        view = step.haggle();
        showHint(view != null ? step.hintId() : null);
        if (view != null) {
            result.close();
            showHaggle(view, chosenOffer);
        } else {
            openResult(step);
        }
        applyControls();
        invalidate();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        for (GameButton button : buttons()) {
            button.setBusy(busy, button == tapped);
        }
        result.busy(busy, tapped);
        controls.setBusy(busy);
    }

    @Override
    public void showPause(boolean paused) {
        pauseCard.show(paused, view, saved());
        applyControls();
    }

    @Override
    public void saveHealth(SaveHealth health) {
        if (saveHealthChanged(health)) {
            content.showError(saveBanner());
            pauseCard.saveChanged(view, saved());
            invalidate();
        }
    }

    @Override
    protected void laidOut() {
        // DV-2: once the lines have settled, a middle that can't hold every round keeps the last two under
        // "Earlier offers". Until they have, the game draws another frame (RenderOnDemand.needsAnotherFrame).
        if (!needsLayout() && content.history().canCollapse() && content.getPrefHeight() > scroll.getHeight()) {
            content.history().collapse();
        }
        if (!needsLayout() && justSaid) {
            justSaid = false;
            // Their first line leaves the middle at its top: who they are is still to be read.
            float start = offersDrawn > 1 ? content.startFor(scroll.getHeight()) : 0;
            // A middle the player has scrolled down, to the goods or the history, stays where they put it.
            if (scroll.getScrollY() <= Math.max(start, startedAt)) {
                scroll.setScrollY(start);
                scroll.updateVisualScroll();
                startedAt = start;
            }
        }
        excludeSliderFromBackGesture();
    }

    /**
     * The hint as a banner at the top of the middle, so it scrolls with it, until its "Got it" (DESIGN §2.7, row
     * 10; F1).
     */
    private void showHint(String hintId) {
        if (Objects.equals(hintId, hintShown)) {
            return;
        }
        hintShown = hintId;
        Banner hint = null;
        if (hintId != null) {
            hint = new Banner(styles, Banner.Kind.HINT, Strings.text(hintId)).voiced(hintId);
            Banner tapped = hint;
            hint.action(Strings.text(UiLine.GOT_IT), () -> flow.dismissHint(tapped));
        }
        content.showHint(hint, LineId.HINT_BUYING.equals(hintId) || LineId.HINT_SELLING.equals(hintId)
                || LineId.HINT_INSPECT.equals(hintId));
        // The hint kept the middle at its top: with it gone, what they said may be under the panel.
        justSaid |= hint == null;
        invalidate();
    }

    private void showHaggle(HaggleView haggle, long chosenOffer) {
        if (haggle.visitId() != visitDrawn) {
            visitDrawn = haggle.visitId();
            offersDrawn = 0;
            startedAt = 0;
            scrollToTop();
        }
        justSaid |= haggle.offers().size() != offersDrawn;
        offersDrawn = haggle.offers().size();
        content.show(haggle);
        controls.show(haggle, chosenOffer);
    }

    /**
     * The result's card, once the screen is on top: one that lands while Settings covers it waits, and {@link #shown}
     * brings it back (K28).
     */
    private void openResult(HaggleStep step) {
        pauseCard.gone();
        if (ScreenLayer.onTop(this)) {
            result.show(step);
        }
    }

    /** The controls rest while a card is up, so one marigold button shows at a time (DESIGN §10, 3). */
    private void applyControls() {
        boolean open = view != null && !modals.isShowing();
        pause.setDisabled(!open);
        controls.rest(open);
        controls.showGenie(hintShown != null, !open);
        // Opening Inspect is free, so it stays open to the player with every clue found: they can read them again.
        content.inspectButton().setDisabled(!open);
    }

    /** A tap on the genie (F22): what it says now, and the hints again. Nothing in the haggle moves meanwhile. */
    private void showTips() {
        if (view != null && !modals.isShowing()) {
            flow.genieAsked();
            modals.show(GenieTips.card(styles, controls.says(), GenieWords.tips(view), () -> {
                modals.hide();
                applyControls();
            }));
            applyControls();
        }
    }

    private List<GameButton> buttons() {
        List<GameButton> all = controls.buttons();
        all.add(content.inspectButton());
        all.add(pause);
        return all;
    }

    /** The slider's track, in screen pixels from the top left: kept from the back gesture on Android 10+. */
    private void excludeSliderFromBackGesture() {
        Stage stage = getStage();
        if (stage == null) {
            return;
        }
        Rectangle area = controls.trackArea(new Rectangle());
        Vector2 topLeft = stage.stageToScreenCoordinates(new Vector2(area.x, area.y + area.height));
        Vector2 bottomRight = stage.stageToScreenCoordinates(new Vector2(area.x + area.width, area.y));
        Rectangle pixels = new Rectangle(topLeft.x, topLeft.y, bottomRight.x - topLeft.x, bottomRight.y - topLeft.y);
        if (!pixels.equals(excluded)) {
            excluded.set(pixels);
            platform.excludeFromBackGesture(pixels);
        }
    }
}
