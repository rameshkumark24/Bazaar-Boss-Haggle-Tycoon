package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the cards say must be true when they say it. */
class CardsTest {

    @BeforeEach
    void english() {
        Content.useVoice(Voice.ENGLISH);
    }

    /** F15 AC4: while the last save failed, the Pause card doesn't say the haggle is saved. */
    @Test
    void thePauseCardSaysTheHaggleIsSavedOnlyWhenItIs() {
        assertEquals(Strings.PAUSED_BODY, Cards.pauseBodyId(true));
        assertNotEquals(Strings.PAUSED_BODY, Cards.pauseBodyId(false), "the last save failed");
    }

    /** F2 AC5; DESIGN §2.3, rule 2: a profit or a loss always says which, with a true minus sign. */
    @Test
    void aSalesProfitOrLossAlwaysCarriesItsWord() {
        assertEquals("+₹80 profit", Cards.profitLine(80));
        assertEquals("+₹0 profit", Cards.profitLine(0));
        assertEquals("−₹365 loss", Cards.profitLine(-365));
        assertEquals("+₹1,25,000 profit", Cards.profitLine(125_000));
    }

    /** F8 AC1: the change and its reason in one line, and no line when reputation didn't move. */
    @Test
    void aReputationChangeSaysByHowMuchAndWhy() {
        assertEquals("+1 reputation: a fair deal.", Cards.reputationLine(1, LineId.REPUTATION_FAIR_DEAL));
        assertEquals("−3 reputation: lowballed a collector.",
                Cards.reputationLine(-3, LineId.REPUTATION_LOWBALLED_COLLECTOR));
        assertNull(Cards.reputationLine(0, null));
    }
}
