package io.github.rameshkumark24.bazaarboss.logic.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** F23 AC2: how well a deal was bargained, from its price, the market price and the price they'd have gone to. */
class MarigoldsTest {

    @Test
    void f23_ac2_buying_moreTheNearerTheirLimit() {
        assertEquals(0, buy(610, 600, 400), "dearer than the market");
        assertEquals(1, buy(600, 600, 400), "the market price");
        assertEquals(1, buy(501, 600, 400));
        assertEquals(2, buy(500, 600, 400), "half of what there was to win");
        assertEquals(2, buy(425, 600, 400));
        assertEquals(3, buy(420, 600, 400), "nine tenths of it");
        assertEquals(3, buy(400, 600, 400), "their limit");
    }

    @Test
    void f23_ac2_selling_isTheMirror() {

        assertEquals(1, sell(600, 600, 800), "the market price");
        assertEquals(1, sell(699, 600, 800));
        assertEquals(2, sell(700, 600, 800));
        assertEquals(3, sell(780, 600, 800));
        assertEquals(3, sell(800, 600, 800));
    }

    /** A sale under the market price: a profit is still worth one, and a loss none. */
    @Test
    void f23_ac2_sellingUnderTheMarket_aProfitIsWorthOne() {
        assertEquals(1, Marigolds.of(false, 590, 600, 800, 589));
        assertEquals(1, Marigolds.of(false, 450, 600, 450, 300), "all a shrewd trader would pay");
        assertEquals(0, Marigolds.of(false, 590, 600, 800, 590), "no profit");
        assertEquals(0, Marigolds.of(false, 450, 600, 450, 500), "a loss");
    }

    /** What they overpaid earlier isn't this customer's doing: sold for the most they'd pay, it was still bargained well. */
    @Test
    void f23_ac2_anItemOverpaidFor_canStillBeSoldWell() {
        assertEquals(3, Marigolds.of(false, 800, 600, 800, 900));
        assertEquals(1, Marigolds.of(false, 600, 600, 800, 900));
    }

    /** Their limit was no better than the market: as good as the market's price was all there was to win. */
    @Test
    void f23_ac2_nothingToWin_theMarketPriceIsAllOfIt() {
        assertEquals(3, buy(600, 600, 600));
        assertEquals(3, buy(590, 600, 650), "a quick chip they took below their own limit's side");
        assertEquals(0, buy(620, 600, 620), "at their limit, and still dearer than the market: walk away");
        assertEquals(3, sell(600, 600, 550));
    }

    /** A little room, and a step short of their limit: nobody haggles over the rest. */
    @Test
    void f23_ac2_withinThreePercentOfTheirLimit_isAtIt() {
        assertEquals(3, buy(590, 600, 575), "two thirds of the room, and 3% off");
        assertEquals(2, buy(5_450, 6_000, 5_000), "9% off");
        assertTrue(Marigolds.atTheLimit(103, 100));
        assertTrue(Marigolds.atTheLimit(97, 100));
        assertFalse(Marigolds.atTheLimit(104, 100));
    }

    private static int buy(long price, long market, long limit) {
        return Marigolds.of(true, price, market, limit, price);
    }

    private static int sell(long price, long market, long limit) {
        return Marigolds.of(false, price, market, limit, 500);
    }
}
