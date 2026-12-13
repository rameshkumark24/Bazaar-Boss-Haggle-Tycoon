package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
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
import io.github.rameshkumark24.bazaarboss.core.ui.BannerColumn;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.MoodFace;
import io.github.rameshkumark24.bazaarboss.core.ui.OfferRange;
import io.github.rameshkumark24.bazaarboss.core.ui.OfferSlider;
import io.github.rameshkumark24.bazaarboss.core.ui.Panel;
import io.github.rameshkumark24.bazaarboss.core.ui.PatienceMeter;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.SpeechLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * The haggle (APP-FLOW row 3; PRD F2), in the waitlist sketch's order: the top bar with Pause and cash; the
 * customer's face, mood word, reason and patience; what they say; the item with its price tag; the offers so
 * far; then the bottom panel with the quick chips and "Last price?", the slider, and Walk away, Accept and
 * Offer, the one marigold button. The middle scrolls when it doesn't fit (XL text on a small phone), and the controls stay
 * inside the safe insets. It renders what {@link HaggleFlow} hands it and decides nothing. Its cards go through
 * the app's {@link ModalQueue}, and what back does is BackDispatcher's (APP-FLOW §1.7).
 */
public final class HaggleScreen extends WidgetGroup implements HaggleDisplay, ScreenRouter.Screen {

    private final Styles styles;
    private final HaggleFlow flow;
    private final PlatformServices platform;
    private final BazaarSteps steps;

    private final Table top = new Table();
    private final Table purse = new Table();
    private final DfLabel cash;
    private final GameButton pause;
    private final Table banners = new BannerColumn();
    private Banner errorBanner;
    private SaveProblem errorShown;

    private final Table content = new Table();
    private final ScrollPane scroll;
    private final MoodFace face;
    private final DfLabel who;
    private final DfLabel mood;
    private final DfLabel reason;
    /** The reason's row: empty, and no height, before the first offer. */
    private final Cell<DfLabel> reasonRow;
    private final PatienceMeter patience;
    private final SpeechLine speech;
    private final DfLabel item;
    private final PriceTag tag;
    private final OfferHistory history;

    private final Panel panel;
    /** The quick chips and "Last price?": a row that wraps when it doesn't fit (XL text on a small phone). */
    private final HorizontalGroup chips = new HorizontalGroup();
    private final List<GameButton> chipButtons = new ArrayList<>();
    private final GameButton lastPrice;
    private final OfferSlider slider;
    private final GameButton walk;
    private final GameButton accept;
    private final GameButton offer;

    private final ModalQueue modals;
    private final Runnable onSettings;
    private ModalCard pauseCard;
    private GameButton resultButton;
    private HaggleView view;
    /** Whether a haggle has been drawn: a result shown first, after a restart, has none behind it. */
    private boolean haggleDrawn;
    /** The visit whose haggle is drawn: a new customer's starts at the top of the middle, with their face. */
    private long visitDrawn = Long.MIN_VALUE;
    private Insets insets = Insets.NONE;
    private final Rectangle excluded = new Rectangle();

    /** @param onSettings the Pause card's Settings: the app pushes Settings over this screen */
    public HaggleScreen(Styles styles, HaggleFlow flow, PlatformServices platform, BazaarSteps steps,
            ModalQueue modals, Runnable onSettings) {
        this.styles = styles;
        this.modals = modals;
        this.onSettings = onSettings;
        this.flow = flow;
        this.platform = platform;
        this.steps = steps;
        setFillParent(true);

        pause = GameButton.icon(styles, Icons.PAUSE, Strings.text(Strings.PAUSE)).onTap(flow::pause);
        cash = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        purse.add(new DfLabel(styles, String.valueOf(Icons.COIN), Type.ICON, Palette.TEXT_MUTED)).padRight(Space.S8);
        purse.add(cash);
        top.add(pause).left();
        top.add().expandX();
        top.add(purse).right();

        face = new MoodFace(styles, platform);
        who = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        mood = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        reason = new DfLabel(styles, "", Type.BODY, Palette.TEXT_MUTED);
        reason.setWrap(true, Align.left);
        patience = new PatienceMeter(styles);
        Table about = new Table();
        about.add(who).left().row();
        about.add(mood).left().row();
        reasonRow = about.add(reason).growX().left();
        about.row();
        about.add(patience).growX().left().padTop(Space.S8);
        Table customer = new Table();
        customer.add(face).size(MoodFace.SIZE).top().padRight(Space.S12);
        customer.add(about).growX().top();

        speech = new SpeechLine(styles);
        item = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        tag = new PriceTag(styles);
        Table goods = new Table();
        goods.add(item).left().expandX();
        goods.add(tag).right().padRight(Space.S8);
        history = new OfferHistory(styles, flow);

        content.top().left();
        content.add(customer).growX().row();
        content.add(speech).growX().padTop(Space.BETWEEN).row();
        content.add(goods).growX().padTop(Space.BETWEEN).row();
        content.add(history).growX().padTop(Space.BETWEEN).padBottom(Space.S16).row();
        scroll = new ScrollPane(content);
        // Never sideways: the content takes the screen's width, so a row too wide wraps instead of widening
        // everything, and a speech line wraps at the screen's edge (DESIGN §6; DV-2).
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        scroll.setupOverscroll(Space.S32, 30, 200);

        slider = new OfferSlider(styles).onChange(value -> {
            flow.choose(value);
            showOfferLabel();
        });
        walk = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.WALK_AWAY));
        accept = GameButton.labelled(styles, GameButton.Kind.SECONDARY, "");
        offer = GameButton.labelled(styles, GameButton.Kind.PRIMARY, "");
        lastPrice = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(Strings.LAST_PRICE));
        lastPrice.onTap(() -> flow.lastPrice(lastPrice));
        chips.wrap().space(Space.GAP).wrapSpace(Space.GAP).rowLeft().left();
        walk.onTap(() -> flow.walkAway(walk));
        accept.onTap(() -> flow.accept(accept));
        offer.onTap(() -> flow.offer(offer));
        panel = new Panel(styles, true);
        panel.add(chips).growX().left().row();
        panel.add(slider).growX().padTop(Space.S16).row();
        panel.add(new ActionRow(true).button(walk).button(accept).button(offer)).growX().padTop(Space.S16);

        addActor(top);
        addActor(banners);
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

    /** The bars and cutout, in screen pixels (DV-3; TD-35). */
    public void setInsets(Insets next) {
        if (!next.equals(insets)) {
            insets = next;
            invalidate();
        }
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
        pauseCard = null;
        resultButton = null;
        flow.attach(this);
    }

    /** An info banner that leaves on its own: "Couldn't read your save…" after a new game replaced it. */
    public void inform(String textId) {
        banners.add(new Banner(styles, Banner.Kind.INFO, Strings.text(textId))).growX().padBottom(Space.S8).row();
        invalidate();
    }

    @Override
    public void render(HaggleStep step, long chosenOffer) {
        cash.setText(IndianNumberFormat.rupees(step.cash()));
        view = step.haggle();
        if (view != null) {
            closeResult();
            showHaggle(view, chosenOffer);
        } else if (step.deal() != null) {
            openResult(Cards.deal(styles, step.deal(), () -> flow.next(resultButton)));
        } else {
            openResult(Cards.lesson(styles, step.walkedAway().lessonLineId(), step.walkedAway().reputationDelta(),
                    step.walkedAway().reputationReasonId(), () -> flow.next(resultButton)));
        }
        // Behind a result card is the haggle it ended; after a restart there is none, so nothing is drawn.
        scroll.setVisible(haggleDrawn);
        panel.setVisible(haggleDrawn);
        applyControls();
        invalidate();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        for (GameButton button : controls()) {
            button.setBusy(busy, button == tapped);
        }
        if (resultButton != null) {
            resultButton.setBusy(busy, resultButton == tapped);
        }
        slider.setBusy(busy);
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
        if (errorBanner != null) {
            errorBanner.remove();
            errorBanner = null;
        }
        errorShown = problem;
        if (problem != null) {
            String words = Strings.text(problem == SaveProblem.STORAGE_FULL ? Strings.STORAGE_FULL : Strings.SAVE_FAILED);
            errorBanner = new Banner(styles, Banner.Kind.ERROR, words);
            banners.add(errorBanner).growX().padBottom(Space.S8).row();
        }
        if (pauseCard != null) {
            // Its line says whether the haggle is saved, and a commit still running when Pause opened can fail.
            pauseCard = Cards.pause(styles, view, problem == null, flow::resume, onSettings);
            modals.show(pauseCard);
        }
        invalidate();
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
        banners.setWidth(inner);
        banners.invalidate();
        banners.validate();
        banners.invalidate();
        float bannerHeight = banners.getChildren().size == 0 ? 0 : banners.getPrefHeight();
        banners.setBounds(left + Space.SIDE, top.getY() - Space.S8 - bannerHeight, inner, bannerHeight);
        float scrollTop = banners.getChildren().size == 0 ? top.getY() - Space.S8 : banners.getY();
        // What doesn't fit between the top and the panel scrolls: it reflows, and never clips (DESIGN §6).
        scroll.setBounds(left + Space.SIDE, panelHeight, inner, Math.max(0, scrollTop - panelHeight));
        // Laid out here, inside this group's own validate, so wrapped lines settle in the same frame.
        top.validate();
        banners.validate();
        scroll.validate();
        panel.validate();
        // DV-2: once the lines have settled, a middle that can't hold every round keeps the last two under
        // "Earlier offers". Until they have, the game draws another frame (RenderOnDemand.needsAnotherFrame).
        if (!needsLayout() && history.canCollapse() && content.getPrefHeight() > scroll.getHeight()) {
            history.collapse();
        }
        excludeSliderFromBackGesture();
    }

    private void showHaggle(HaggleView haggle, long chosenOffer) {
        haggleDrawn = true;
        if (haggle.visitId() != visitDrawn) {
            visitDrawn = haggle.visitId();
            scroll.setScrollY(0);
            scroll.updateVisualScroll();
        }
        face.show(haggle.lookSeed(), haggle.customerIsWoman(), haggle.moodWordId());
        who.setText(Strings.text(haggle.customerLineId()));
        mood.setText(Strings.text(haggle.aboutCustomer(haggle.moodWordId())));
        HaggleView.Line said = null;
        HaggleView.Line offered = null;
        for (HaggleView.Line line : haggle.offers()) {
            if (line.byPlayer()) {
                offered = line;
            } else {
                said = line;
            }
        }
        // One line explains the mood: how your last offer landed (F2 AC1). None before your first.
        if (offered == null) {
            reasonRow.clearActor();
        } else {
            reason.setText(Strings.price(haggle.aboutCustomer(offered.reasonId()), offered.price()));
            reasonRow.setActor(reason);
        }
        patience.show(haggle.patience(), haggle.patienceMax());
        speech.say(said == null ? "" : Strings.price(haggle.aboutCustomer(said.reasonId()), said.price()));
        item.setText(Strings.text(haggle.itemLineId()));
        // Their price, both ways: "He asks" from a seller, "She offers" from a buyer.
        tag.setCaption(Strings.text(haggle.aboutCustomer(haggle.buying() ? Strings.ASKS : Strings.OFFERS)));
        tag.setAmount(haggle.priceOnTable());
        history.show(haggle);
        chips.clearChildren();
        chipButtons.clear();
        for (HaggleView.Quick quick : haggle.quick()) {
            GameButton chip = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.quick(quick.percent()));
            chip.onTap(() -> flow.quick(quick, chip));
            chip.setDisabled(!quick.enabled());
            chips.addActor(chip);
            chipButtons.add(chip);
        }
        // Once used, it rests for the rest of this haggle (F2 AC6; DESIGN §2.7, 2).
        chips.addActor(lastPrice);
        slider.setRange(OfferRange.of(haggle.offerMin(), haggle.offerMax(), steps), chosenOffer);
        if (slider.isEnabled() && slider.value() != chosenOffer) {
            flow.choose(slider.value());
        }
        accept.setText(Strings.price(Strings.ACCEPT, haggle.priceOnTable()));
        showOfferLabel();
    }

    private void showOfferLabel() {
        offer.setText(offerLabel(slider.isEnabled(), slider.value()));
    }

    /** The Offer button's label: the slider's price, or none when no offer is within reach (F2 AC3). */
    static String offerLabel(boolean canOffer, long price) {
        return canOffer ? Strings.price(Strings.OFFER, price) : Strings.text(Strings.OFFER_PLAIN);
    }

    private void openResult(ModalCard card) {
        pauseCard = null;
        resultButton = (GameButton) card.findActor(Cards.ACTION);
        modals.show(card);
    }

    private void closeResult() {
        if (resultButton != null) {
            resultButton = null;
            modals.hide();
        }
    }

    /** The controls rest while a card is up, so one marigold button shows at a time (DESIGN §10, 3). */
    private void applyControls() {
        boolean open = view != null && !modals.isShowing();
        pause.setDisabled(!open);
        walk.setDisabled(!open);
        accept.setDisabled(!open || !view.acceptAvailable());
        offer.setDisabled(!open || !view.offerAvailable() || !slider.isEnabled());
        for (int i = 0; i < chipButtons.size(); i++) {
            chipButtons.get(i).setDisabled(!open || !view.quick().get(i).enabled());
        }
        lastPrice.setDisabled(!open || !view.lastPriceAvailable());
    }

    private List<GameButton> controls() {
        List<GameButton> all = new ArrayList<>(chipButtons);
        all.add(lastPrice);
        all.add(pause);
        all.add(walk);
        all.add(accept);
        all.add(offer);
        return all;
    }

    /** The slider's track, in screen pixels from the top left: kept from the back gesture on Android 10+. */
    private void excludeSliderFromBackGesture() {
        Stage stage = getStage();
        if (stage == null) {
            return;
        }
        Rectangle area = slider.trackArea(new Rectangle());
        Vector2 topLeft = stage.stageToScreenCoordinates(new Vector2(area.x, area.y + area.height));
        Vector2 bottomRight = stage.stageToScreenCoordinates(new Vector2(area.x + area.width, area.y));
        Rectangle pixels = new Rectangle(topLeft.x, topLeft.y, bottomRight.x - topLeft.x, bottomRight.y - topLeft.y);
        if (!pixels.equals(excluded)) {
            excluded.set(pixels);
            platform.excludeFromBackGesture(pixels);
        }
    }
}
