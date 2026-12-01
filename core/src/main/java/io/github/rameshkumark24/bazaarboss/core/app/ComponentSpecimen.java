package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.Banner;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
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
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * The slice's components in their states, at the phone's text size and density: the proof for Phase 6's
 * checkpoint 6b. Its numbers are sample values, not game state. Offer goes busy (and says "Saving…" after
 * 400 ms), then shows the deal card; Walk away shows the pause card. Checkpoint 6c replaces it with the
 * haggle screen.
 */
final class ComponentSpecimen extends WidgetGroup {

    private static final long CASH = 2_500;
    private static final long TABLE = 545;
    private static final BazaarSteps STEPS = BazaarSteps.of(0, 1, 100, 5, 1_000, 10, 10_000, 50);

    private final Styles styles;
    private final Table content = new Table();
    private final ScrollPane scroll;
    private final Table top;
    private final Panel panel;
    private final ModalLayer modal;
    private final GameButton walk;
    private final GameButton accept;
    private final GameButton offer;
    private final GameButton minus10;
    private final GameButton minus25;
    private final OfferSlider slider;
    private Insets insets = Insets.NONE;

    ComponentSpecimen(Styles styles) {
        this.styles = styles;
        setFillParent(true);

        GameButton pause = GameButton.icon(styles, Icons.PAUSE, Strings.text(Strings.PAUSE));
        Table cash = new Table();
        cash.add(new DfLabel(styles, String.valueOf(Icons.COIN), Type.ICON, Palette.TEXT_MUTED)).padRight(Space.S8);
        cash.add(new DfLabel(styles, IndianNumberFormat.rupees(CASH), Type.LABEL, Palette.TEXT));
        Table top = new Table();
        top.add(pause).left();
        top.add().expandX();
        top.add(cash).right();

        MoodFace face = new MoodFace(styles);
        face.setMood(LineId.MOOD_ANNOYED);
        PatienceMeter patience = new PatienceMeter(styles);
        patience.show(3, 4);
        Table about = new Table();
        about.add(text(Strings.text(LineId.CUSTOMER_WALK_IN_SELLER), Type.CAPTION, Palette.TEXT_MUTED)).left().row();
        about.add(text(Strings.text(LineId.MOOD_ANNOYED), Type.LABEL, Palette.TEXT)).left().row();
        DfLabel reason = text(Strings.text(LineId.REASON_CREEP), Type.BODY, Palette.TEXT_MUTED);
        reason.setWrap(true, Align.left);
        about.add(reason).growX().left().row();
        about.add(patience).left().padTop(Space.S8);
        Table customer = new Table();
        customer.add(face).size(MoodFace.SIZE).top().padRight(Space.S12);
        customer.add(about).growX().top();

        SpeechLine speech = new SpeechLine(styles);
        speech.say(Strings.price(LineId.REASON_COUNTER, TABLE));
        PriceTag tag = new PriceTag(styles, Strings.text(Strings.HE_ASKS));
        tag.setAmount(TABLE);
        Banner banner = new Banner(styles, Banner.Kind.ERROR, Strings.text(Strings.STORAGE_FULL));

        this.top = top;
        content.top().left();
        content.add(banner).growX().row();
        content.add(customer).growX().padTop(Space.BETWEEN).row();
        content.add(speech).growX().padTop(Space.BETWEEN).row();
        content.add(tag).left().padTop(Space.BETWEEN).padLeft(Space.S8).row();

        minus10 = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.quick(-10));
        minus25 = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.quick(-25));
        minus25.setDisabled(true);
        slider = new OfferSlider(styles);
        slider.setRange(OfferRange.of(1, STEPS.previous(TABLE), STEPS), 455);
        walk = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.WALK_AWAY));
        accept = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.price(Strings.ACCEPT, TABLE));
        offer = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.price(Strings.OFFER, slider.value()));
        slider.onChange(value -> offer.setText(Strings.price(Strings.OFFER, value)));
        minus10.onTap(() -> slider.setRange(OfferRange.of(1, STEPS.previous(TABLE), STEPS), STEPS.ceil(TABLE * 9 / 10)));

        panel = new Panel(styles, true);
        Table chips = new Table();
        chips.add(minus10).padRight(Space.GAP);
        chips.add(minus25);
        panel.add(chips).left().row();
        panel.add(slider).growX().padTop(Space.S16).row();
        ActionRow actions = new ActionRow(true).button(walk).button(accept).button(offer);
        panel.add(actions).growX().padTop(Space.S16);

        scroll = new ScrollPane(content);
        scroll.setOverscroll(false, true);
        scroll.setupOverscroll(Space.S32, 30, 200);
        modal = new ModalLayer(styles);
        offer.onTap(this::offer);
        walk.onTap(this::pause);
        addActor(top);
        addActor(scroll);
        addActor(panel);
        addActor(modal);
    }

    /** The bars and cutout, in screen pixels: the content stays inside them (DV-3). */
    void setInsets(Insets next) {
        if (!next.equals(insets)) {
            insets = next;
            invalidate();
        }
    }

    @Override
    public void layout() {
        float d = styles.density;
        float left = insets.left / d;
        float right = insets.right / d;
        float top = insets.top / d;
        float bottom = insets.bottom / d;
        float width = getWidth();
        panel.padBottom(bottom + Space.PANEL);
        panel.padLeft(left + Space.PANEL).padRight(right + Space.PANEL);
        panel.setWidth(width);
        panel.invalidate();
        float panelHeight = panel.getPrefHeight();
        panel.setBounds(0, 0, width, panelHeight);
        float inner = width - left - right - 2 * Space.SIDE;
        float topHeight = this.top.getPrefHeight();
        this.top.setBounds(left + Space.SIDE, getHeight() - top - topHeight, inner, topHeight);
        // What doesn't fit between the top bar and the panel scrolls: it reflows, never clips (DESIGN §6).
        scroll.setBounds(left + Space.SIDE, panelHeight, inner, getHeight() - top - topHeight - Space.S8 - panelHeight);
        // Laid out here, inside this group's own validate, so wrapped lines settle in the same frame.
        panel.validate();
        this.top.validate();
        scroll.validate();
        modal.setSafeArea(left, bottom, right, top);
        modal.setBounds(0, 0, width, getHeight());
    }

    private void offer() {
        setBusy(true);
        addAction(Actions.sequence(Actions.delay(1.2f), Actions.run(() -> {
            setBusy(false);
            setControlsDisabled(true);
            ModalCard card = new ModalCard(styles, Strings.text(Strings.DEAL_DONE));
            card.line(Strings.fill(Strings.price(Strings.YOU_PAID, slider.value()), "item",
                    Strings.text(LineId.ITEM_BRASS_LAMP)), Type.BODY, Palette.TEXT);
            card.line(Strings.price(LineId.VERDICT_BUY_HE, 420), Type.BODY, Palette.TEXT_MUTED);
            card.line(Strings.text(Strings.GAME_MONEY), Type.CAPTION, Palette.TEXT_MUTED);
            Runnable close = () -> modal.hide(() -> setControlsDisabled(false));
            card.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(Strings.CONTINUE))
                    .onTap(close)).onBack(close).done();
            modal.show(card);
        })));
    }

    private void pause() {
        setControlsDisabled(true);
        ModalCard card = new ModalCard(styles, Strings.text(Strings.PAUSED));
        card.line(Strings.text(Strings.PAUSED_BODY), Type.BODY, Palette.TEXT);
        Runnable resume = () -> modal.hide(() -> setControlsDisabled(false));
        card.action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(Strings.RESUME)).onTap(resume))
                .onBack(resume).done();
        modal.show(card);
    }

    /** While a modal is up the screen's own controls rest, so one marigold button shows at a time. */
    private void setControlsDisabled(boolean disabled) {
        offer.setDisabled(disabled);
        accept.setDisabled(disabled);
        walk.setDisabled(disabled);
        minus10.setDisabled(disabled);
    }

    private void setBusy(boolean busy) {
        offer.setBusy(busy, true);
        accept.setBusy(busy, false);
        walk.setBusy(busy, false);
        minus10.setBusy(busy, false);
        slider.setBusy(busy);
    }

    private DfLabel text(CharSequence words, Type type, Color color) {
        return new DfLabel(styles, words, type, color);
    }
}
