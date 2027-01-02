package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.GenieCorner;
import io.github.rameshkumark24.bazaarboss.core.ui.OfferRange;
import io.github.rameshkumark24.bazaarboss.core.ui.OfferSlider;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieWords;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import java.util.ArrayList;
import java.util.List;

/**
 * What fills the haggle's bottom panel (PRD F2; DESIGN §2.7, 1-3): the quick chips and "Last price?", the offer
 * slider, and Walk away, Accept and Offer, the one marigold button. Every tap goes to {@link HaggleFlow}. Split from
 * {@link HaggleScreen} in Phase 23a, when the panel got its tight layout.
 */
final class HagglePanel {

    private final Styles styles;
    private final HaggleFlow flow;
    private final BazaarSteps steps;
    /** The quick chips and "Last price?": a row that wraps when it doesn't fit (XL text on a small phone). */
    private final HorizontalGroup chips = new HorizontalGroup();
    private final List<GameButton> chipButtons = new ArrayList<>();
    private final GameButton lastPrice;
    private final OfferSlider slider;
    private final GameButton walk;
    private final GameButton accept;
    private final GameButton offer;
    private final Cell<OfferSlider> sliderRow;
    private final Cell<ActionRow> actionsRow;
    /** Deepu, beside the offer, saying what it makes of it (F22; Phase 30d); null while it's turned off. */
    private final GenieCorner genie;
    private HaggleView view;

    /**
     * @param panel the screen's bottom panel, which this fills
     * @param onGenie a tap on the genie: its tips
     */
    HagglePanel(Styles styles, HaggleFlow flow, BazaarSteps steps, Table panel, Runnable onGenie) {
        this.styles = styles;
        this.flow = flow;
        this.steps = steps;
        genie = styles.genie == null ? null : new GenieCorner(styles, onGenie);
        slider = new OfferSlider(styles, genie).onChange(value -> {
            flow.slide(value);
            showOfferLabel();
            genieSays();
        });
        walk = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.WALK_AWAY));
        accept = GameButton.labelled(styles, GameButton.Kind.SECONDARY, "");
        offer = GameButton.labelled(styles, GameButton.Kind.PRIMARY, "");
        lastPrice = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(UiLine.LAST_PRICE));
        lastPrice.onTap(() -> flow.lastPrice(lastPrice));
        chips.wrap().space(Space.GAP).wrapSpace(Space.GAP).rowLeft().left();
        walk.onTap(() -> flow.walkAway(walk));
        accept.onTap(() -> flow.accept(accept));
        offer.onTap(() -> flow.offer(offer));
        panel.add(chips).growX().left().row();
        sliderRow = panel.add(slider).growX().padTop(Space.S16);
        panel.row();
        actionsRow = panel.add(new ActionRow(true).button(walk).button(accept).button(offer)).growX().padTop(Space.S16);
    }

    /** On a short screen the same controls in less height, their targets still 48 dp (K14, K35). */
    void fit(boolean tight) {
        slider.setTight(tight);
        sliderRow.padTop(tight ? Space.S8 : Space.S16);
        actionsRow.padTop(tight ? Space.S8 : Space.S16);
        for (GameButton button : buttons()) {
            button.tight(tight);
        }
    }

    void show(HaggleView haggle, long chosenOffer) {
        view = haggle;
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
        slider.setRange(OfferRange.of(haggle.offerMin(), haggle.offerMax(), steps), chosenOffer, new Turn(haggle));
        if (slider.isEnabled() && slider.value() != chosenOffer) {
            flow.choose(slider.value());
        }
        accept.setText(Strings.price(UiLine.ACCEPT, haggle.priceOnTable()));
        accept.note(acceptWords(haggle), Cards.colour(haggle.gain(haggle.priceOnTable())));
        showOfferLabel();
        genieSays();
    }

    /** What the genie makes of the haggle and the price on the slider, as it moves (F22). */
    GenieSays says() {
        return GenieWords.haggle(view, slider.isEnabled() ? slider.value() : 0);
    }

    private void genieSays() {
        if (genie != null && view != null) {
            genie.show(says());
        }
    }

    /** One genie at a time: this one waits while a hint or a card has it. Behind a card nothing moves for that. */
    void showGenie(boolean hint, boolean card) {
        if (genie != null) {
            genie.setVisible(!hint && !card);
            slider.setSpokenBeside(!hint);
        }
    }

    /** What can be tapped: nothing while a card is up or no haggle is open. */
    void rest(boolean open) {
        walk.setDisabled(!open);
        accept.setDisabled(!open || !view.acceptAvailable());
        offer.setDisabled(!open || !view.offerAvailable() || !slider.isEnabled());
        for (int i = 0; i < chipButtons.size(); i++) {
            chipButtons.get(i).setDisabled(!open || !view.quick().get(i).enabled());
        }
        lastPrice.setDisabled(!open || !view.lastPriceAvailable());
    }

    void setBusy(boolean busy) {
        slider.setBusy(busy);
    }

    List<GameButton> buttons() {
        List<GameButton> all = new ArrayList<>(chipButtons);
        all.add(lastPrice);
        all.add(walk);
        all.add(accept);
        all.add(offer);
        return all;
    }

    /** The slider's track, in stage coordinates: the area kept from the back gesture (IN-4). */
    Rectangle trackArea(Rectangle out) {
        return slider.trackArea(out);
    }

    /** How each price on the slider turns out, in words as short as the slider (F23 AC1; Phase 30e). */
    static final class Turn implements OfferSlider.Deal {

        private final HaggleView haggle;

        Turn(HaggleView haggle) {
            this.haggle = haggle;
        }

        @Override
        public long evenPrice() {
            return haggle.evenPrice();
        }

        @Override
        public long gain(long offer) {
            return haggle.gain(offer);
        }

        @Override
        public String words(long gain) {
            if (!haggle.buying()) {
                return gain == 0 ? Strings.text(UiLine.NO_PROFIT_NO_LOSS) : Cards.profitLine(gain);
            }
            if (!haggle.knownFake()) {
                return Cards.marketLine(true, gain);
            }
            return gain == 0 ? Strings.text(UiLine.OFFER_AT_SCRAP)
                    : Strings.price(gain > 0 ? UiLine.OFFER_BELOW_SCRAP : UiLine.OFFER_ABOVE_SCRAP, Math.abs(gain));
        }
    }

    /**
     * What taking the customer's price gains or loses, as the slider says it of an offer, in the few words a button has
     * room for (F23 AC11; Phase 30i). It's what the result will say: the same rule works out both. A found-out fake is
     * always too much here: no seller goes down to its scrap value (HE-2).
     */
    static String acceptWords(HaggleView haggle) {
        long gain = haggle.gain(haggle.priceOnTable());
        if (!haggle.buying()) {
            return gain == 0 ? Strings.text(UiLine.ACCEPT_NO_PROFIT) : Cards.profitLine(gain);
        }
        if (gain == 0) {
            return Strings.text(UiLine.ACCEPT_AT_MARKET);
        }
        return Strings.price(gain > 0 ? UiLine.ACCEPT_SAVED : UiLine.ACCEPT_TOO_MUCH, Math.abs(gain));
    }

    private void showOfferLabel() {
        offer.setText(view != null && view.godownFull() ? Strings.text(UiLine.GODOWN_FULL)
                : offerLabel(slider.isEnabled(), slider.value()));
    }

    /** The Offer button's label: the slider's price, or none when no offer is within reach (F2 AC3). */
    static String offerLabel(boolean canOffer, long price) {
        return canOffer ? Strings.price(UiLine.OFFER, price) : Strings.text(UiLine.OFFER_PLAIN);
    }
}
