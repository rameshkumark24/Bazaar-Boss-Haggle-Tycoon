package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.testing.PlainDeal;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The slider shows the deal before it's made (F23 AC1; Phase 30e): what each stop gains or loses, in words and colour. */
class OfferSliderTest {

    private static final BazaarSteps STEPS = BazaarSteps.of(0, 5, 1_000, 10);

    private FakeGl gl;

    @BeforeEach
    void setUp() {
        gl = new FakeGl();
    }

    @AfterEach
    void tearDown() {
        gl.close();
    }

    @Test
    void buying_everyStopUnderTheMarketGains_andEveryOneOverItLoses() {
        turnsExactlyAt(true, 560);
    }

    @Test
    void selling_everyStopOverWhatWasPaidGains_andEveryOneUnderItLoses() {
        turnsExactlyAt(false, 525);
    }

    private static void turnsExactlyAt(boolean buying, long even) {
        OfferRange range = OfferRange.of(400, 700, STEPS);
        PlainDeal deal = new PlainDeal(buying, even);
        for (long price = range.low(); ; price = range.next(price)) {
            OfferSlider slider = slider(TextSize.M, range, price, deal);
            DfLabel words = saying(slider, deal.words(deal.gain(price)));
            Color colour = price == even ? Palette.TEXT : buying == price < even ? Palette.PROFIT : Palette.LOSS;
            assertEquals(colour, words.textColor(), "at " + price);
            assertEquals(price < even, range.fractionOf(price) < slider.turnsAt(), price + " is on its side of the track");
            assertEquals(buying, slider.gainsBelow());
            if (price == range.high()) {
                return;
            }
        }
    }

    /** A price nobody can offer doesn't move the turn: it lies between two stops, where the price is. */
    @Test
    void theTurn_isAtTheVeryPrice_evenBetweenTwoStops() {
        OfferSlider slider = slider(TextSize.M, OfferRange.of(400, 500, STEPS), 450, new PlainDeal(true, 433));
        assertEquals(0.33f, slider.turnsAt(), 1e-4);
    }

    @Test
    void whereEveryStopGains_orNoneDoes_theTurnIsAtTheEnd() {
        OfferRange range = OfferRange.of(400, 500, STEPS);
        assertEquals(1, slider(TextSize.M, range, 450, new PlainDeal(true, 900)).turnsAt());
        assertEquals(0, slider(TextSize.M, range, 450, new PlainDeal(true, 90)).turnsAt());
    }

    /** As the player nudges or drags, the words follow the price. */
    @Test
    void theWordsFollowTheThumb() {
        OfferSlider slider = slider(TextSize.M, OfferRange.of(400, 700, STEPS), 560, new PlainDeal(true, 560));
        saying(slider, "Even");
        tapMore(slider);
        saying(slider, "₹5 lost");
    }

    @Test
    void withNothingToOffer_itSaysNothing() {
        OfferSlider slider = slider(TextSize.M, OfferRange.of(1, 0, STEPS), 0, new PlainDeal(true, 560));
        assertFalse(slider.isEnabled());
        for (DfLabel label : labels(slider)) {
            assertFalse(label.getText().toString().contains("₹"), label.getText().toString());
        }
    }

    /**
     * On a short screen the words stand inside the track's own target and cost no height; they fit there in every size of
     * text, take no touch meant for the track, and stay clear of the line and of the nudges (K14, K35).
     */
    @Test
    void onAShortScreen_theWordsStandInTheTracksTarget_andTakeNoTouch() {
        String longest = "₹8,880 above market";
        for (TextSize size : TextSize.values()) {
            PlainDeal deal = new PlainDeal(true, 8_880) {
                @Override
                public String words(long gain) {
                    return longest;
                }
            };
            OfferSlider slider = slider(size, OfferRange.of(4_440, 9_990, STEPS), 9_000, deal);
            float roomy = slider.getPrefHeight();
            slider.setTight(true);
            slider.setSize(316 - 2 * Space.PANEL, slider.getPrefHeight());
            slider.validate();
            assertTrue(slider.getPrefHeight() < roomy);

            DfLabel words = saying(slider, longest);
            Rectangle track = slider.trackArea(new Rectangle());
            assertTrue(words.getX() >= track.x && words.getRight() <= track.x + track.width, size + ": " + words.getX()
                    + " to " + words.getRight() + " in " + track);
            assertTrue(words.getY() > track.y + OfferSlider.TARGET / 2, "over the line");
            assertEquals(Touchable.disabled, words.getTouchable());
        }
    }

    private static OfferSlider slider(TextSize size, OfferRange range, long value, PlainDeal deal) {
        Styles styles = FakeGl.realStyles(size);
        OfferSlider slider = new OfferSlider(styles);
        slider.setRange(range, value, deal);
        slider.setSize(360, slider.getPrefHeight());
        slider.validate();
        return slider;
    }

    private static void tapMore(OfferSlider slider) {
        GameButton more = null;
        for (Actor child : slider.getChildren()) {
            more = child instanceof GameButton ? (GameButton) child : more;
        }
        for (InputEvent.Type type : new InputEvent.Type[] {InputEvent.Type.touchDown, InputEvent.Type.touchUp}) {
            InputEvent event = new InputEvent();
            event.setType(type);
            event.setTouchFocus(false);
            more.fire(event);
        }
    }

    private static DfLabel saying(Group in, String words) {
        for (DfLabel label : labels(in)) {
            if (label.getText().toString().equals(words)) {
                return label;
            }
        }
        throw new AssertionError("nothing says " + words);
    }

    private static List<DfLabel> labels(Group in) {
        List<DfLabel> labels = new ArrayList<>();
        for (Actor child : in.getChildren()) {
            if (child instanceof DfLabel) {
                labels.add((DfLabel) child);
            } else if (child instanceof Group && !(child instanceof GameButton)) {
                labels.addAll(labels((Group) child));
            }
        }
        return labels;
    }
}
