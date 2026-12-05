package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The Offer button names the price on the slider, and never a price nobody can offer (F2 AC3). */
class OfferLabelTest {

    @BeforeEach
    void english() {
        Content.useVoice(Voice.ENGLISH);
    }

    @Test
    void theButtonNamesThePriceOnTheSlider() {
        assertEquals("Offer ₹455", HaggleScreen.offerLabel(true, 455));
    }

    /** Cash spent to ₹0, say: the slider has no stop, and the disabled button names no price. */
    @Test
    void withNoOfferWithinReach_theButtonNamesNoPrice() {
        assertEquals("Offer", HaggleScreen.offerLabel(false, 0));
    }
}
