package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.NextCustomerView;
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

    /**
     * Phase 12a: a deal against the market price says which side of it in words, so colour never carries it
     * alone (DESIGN §2.3). Below market is good buying; above market is good selling.
     */
    @Test
    void aDealAgainstTheMarketSaysWhichSideInWords() {
        assertEquals("₹140 below market", Cards.marketLine(true, 140), "bought for ₹140 less than it's worth");
        assertEquals("₹90 above market", Cards.marketLine(true, -90), "paid ₹90 more than it's worth");
        assertEquals("₹90 above market", Cards.marketLine(false, 90), "sold for ₹90 more than it's worth");
        assertEquals("₹1,250 below market", Cards.marketLine(false, -1250), "sold for less than it's worth");
        assertEquals("At the market price", Cards.marketLine(true, 0));
        assertEquals("At the market price", Cards.marketLine(false, 0));
    }

    /** F2 AC13: the result names who's waiting, and which way their deal goes, from their side. */
    @Test
    void whoComesNextSaysWhichWayTheirDealGoes() {
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> { }, 42L, 1);
        NextCustomerView next = game.haggle().accept(game.turn()).view().next();
        String name = Strings.text(next.customerLineId());
        assertEquals("Next: " + name + (next.selling() ? ", selling" : ", buying"), Cards.nextLine(next));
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
