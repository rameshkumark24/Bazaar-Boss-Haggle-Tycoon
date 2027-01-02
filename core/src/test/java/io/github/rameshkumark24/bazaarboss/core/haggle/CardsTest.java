package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.rameshkumark24.bazaarboss.core.testing.Bargains;
import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Petals;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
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
        assertEquals(UiLine.PAUSED_BODY, Cards.pauseBodyId(true));
        assertNotEquals(UiLine.PAUSED_BODY, Cards.pauseBodyId(false), "the last save failed");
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

    /**
     * Phase 15: a fake the player had found out is compared with its scrap value, not the market, and the line says
     * it's a fake (PRD F4, the owner 2026-12-15). One they hadn't found out reads as a genuine one's.
     */
    @Test
    void aFoundOutFakesDealIsAgainstItsScrapValue_andSaysItsAFake() {
        assertEquals("₹60 below its scrap value: it’s a fake", Cards.marketLine(true, 60, true));
        assertEquals("₹640 above its scrap value: it’s a fake", Cards.marketLine(true, -640, true));
        assertEquals("₹200 above its scrap value: it’s a fake", Cards.marketLine(false, 200, true));
        assertEquals("At its scrap value: it’s a fake", Cards.marketLine(false, 0, true));
        assertEquals("₹140 below market", Cards.marketLine(true, 140, false));
    }

    /** F23 AC2: what a deal's marigolds mean is in words, and none of them says more than the deal did. */
    @Test
    void aDealsMarigolds_sayWhatTheyMean() {
        assertEquals("A brilliant bargain", marigolds(3, Bargains.bought(400, 400)));
        assertEquals("A strong bargain", marigolds(2, Bargains.bought(480, 400)));
        assertEquals("A fair deal", marigolds(1, Bargains.bought(600, 400)), "the market price");
        assertEquals("Over the market price", marigolds(0, Bargains.bought(610, 400)));
        assertEquals("A brilliant bargain", marigolds(3, Bargains.sold(800, 800, 300)));
        assertEquals("A strong bargain", marigolds(2, Bargains.sold(720, 800, 300)));
        assertEquals("A profit, under the market price", marigolds(1, Bargains.sold(590, 800, 300)));
        assertEquals("Sold at a loss", marigolds(0, Bargains.sold(590, 800, 595)));
        assertEquals("No profit, no loss", marigolds(0, Bargains.sold(590, 800, 590)));
    }

    private static String marigolds(int how, DealResult deal) {
        assertEquals(how, deal.marigolds());
        return Strings.text(Cards.marigoldsId(deal));
    }

    /** F23 AC3: petals fall for two or three marigolds, more for three, and never for a deal that lost anything. */
    @Test
    void petalsFallForABargain_andNeverForALoss() {
        assertEquals(Petals.MANY, Cards.petals(Bargains.bought(400, 400)));
        assertEquals(Petals.SOME, Cards.petals(Bargains.bought(480, 400)));
        assertEquals(0, Cards.petals(Bargains.bought(600, 400)));
        assertEquals(0, Cards.petals(Bargains.bought(620, 620)), "their limit, and still dearer than it's worth");
        assertEquals(Petals.MANY, Cards.petals(Bargains.sold(800, 800, 300)));
        assertEquals(0, Cards.petals(Bargains.sold(590, 590, 300)), "a profit, for less than it's worth");
        assertEquals(0, Cards.petals(Bargains.sold(800, 800, 900)), "the best they'd pay, and still a loss");
    }

    /** F11 AC2: a sale says what of it went to the loan, and what's left; paid back, Periyappa says so (Phase 27). */
    @Test
    void aSaleSaysWhatItPaidBack_andWhatsLeft() {
        assertEquals("₹84 went to Periyappa’s loan. ₹556 still to pay back.", Cards.loanLine(84, 556));
        assertEquals("₹1 went to Periyappa’s loan.", Cards.loanLine(1, 0));
        assertEquals("Periyappa: “All paid back. I knew it!”",
                Strings.said(UiLine.PERIYAPPA, Strings.text(UiLine.PERIYAPPA_LOAN_CLEARED)));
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
