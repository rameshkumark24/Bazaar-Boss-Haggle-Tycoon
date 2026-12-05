package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import org.junit.jupiter.api.Test;

/** What the cards say must be true when they say it. */
class CardsTest {

    /** F15 AC4: while the last save failed, the Pause card doesn't say the haggle is saved. */
    @Test
    void thePauseCardSaysTheHaggleIsSavedOnlyWhenItIs() {
        assertEquals(Strings.PAUSED_BODY, Cards.pauseBodyId(true));
        assertNotEquals(Strings.PAUSED_BODY, Cards.pauseBodyId(false), "the last save failed");
    }
}
