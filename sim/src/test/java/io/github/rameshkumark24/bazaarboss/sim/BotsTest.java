package io.github.rameshkumark24.bazaarboss.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Offer;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Party;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Each bot plays the habit its name says, buying and selling, and only makes moves the rules allow. The grid
 * is the real one: ₹5 steps from ₹100, ₹10 from ₹1,000.
 */
class BotsTest {

    private static final BazaarSteps STEPS = BazaarSteps.of(0, 1, 100, 5, 1_000, 10, 10_000, 50, 100_000, 100);

    /** A seller asking {@code table}; the player's last offer, or none. */
    private static Table buying(long table, long lastOffer, boolean calledBack, boolean lastPriceUsed) {
        OfferedItem lamp = new OfferedItem("brass_lamp", 3, false, Collections.<String>emptyList());
        Visit visit = new Visit(1, "walk_in_seller", null, Direction.SELLS, null, lamp, 300, 800, 3, 4, 0,
                VisitStatus.HAGGLING, calledBack);
        return new Table(visit, haggle(table, lastOffer, lastPriceUsed), STEPS);
    }

    /** A buyer offering {@code table}; the player's last price, or none. */
    private static Table selling(long table, long lastOffer) {
        Visit visit = new Visit(1, "busy_shopper", null, Direction.BUYS, 1L, null, 900, 400, 2, 2, 0,
                VisitStatus.HAGGLING, false);
        return new Table(visit, haggle(table, lastOffer, false), STEPS);
    }

    private static Haggle haggle(long table, long lastOffer, boolean lastPriceUsed) {
        List<Offer> offers = new ArrayList<>();
        offers.add(new Offer(Party.CUSTOMER, 800, 0, "reason_opening"));
        if (lastOffer >= 0) {
            offers.add(new Offer(Party.PLAYER, lastOffer, 0, "reason_first_offer"));
        }
        offers.add(new Offer(Party.CUSTOMER, table, 0, "reason_counter"));
        return new Haggle(1, lastOffer >= 0 ? 1 : 0, offers, lastPriceUsed);
    }

    private static void assertOffer(long price, Bot.Move move) {
        assertEquals(Bot.Move.Kind.OFFER, move.kind);
        assertEquals(price, move.price);
    }

    @Test
    void theLowballerInsults_thenGivesUpATenthOfTheGap() {
        Bot bot = Bots.byId("lowballer");
        assertOffer(320, bot.next(buying(800, -1, false, false)));
        assertOffer(355, bot.next(buying(700, 320, false, false)));
        assertOffer(640, bot.next(selling(400, -1)));
    }

    @Test
    void theCreeperOpensAtTheBigChip_thenMovesOneStep() {
        Bot bot = Bots.byId("creeper");
        assertOffer(600, bot.next(buying(800, -1, false, false)));
        assertOffer(605, bot.next(buying(700, 600, false, false)));
        assertOffer(500, bot.next(selling(400, -1)));
        assertOffer(495, bot.next(selling(450, 500)));
    }

    @Test
    void theSplitterSplitsTheDifference() {
        Bot bot = Bots.byId("splitter");
        assertOffer(600, bot.next(buying(800, -1, false, false)));
        assertOffer(650, bot.next(buying(700, 600, false, false)));
        assertOffer(475, bot.next(selling(450, 500)));
    }

    @Test
    void theImpatientBotOffersOnce_thenTakesWhateverComes() {
        Bot bot = Bots.byId("impatient");
        assertOffer(720, bot.next(buying(800, -1, false, false)));
        assertSame(Bot.Move.ACCEPT, bot.next(buying(780, 720, false, false)));
    }

    @Test
    void theHonestBotTakesTheFirstPrice() {
        assertSame(Bot.Move.ACCEPT, Bots.byId("honest").next(buying(800, -1, false, false)));
        assertSame(Bot.Move.ACCEPT, Bots.byId("honest").next(selling(400, -1)));
    }

    @Test
    void theWalkerWalks_andTakesTheCallBack() {
        Bot bot = Bots.byId("walker");
        assertSame(Bot.Move.WALK, bot.next(buying(800, -1, false, false)));
        assertSame(Bot.Move.ACCEPT, bot.next(buying(650, -1, true, false)));
    }

    @Test
    void theLastPriceBotAsksFirst_andTakesTheFirmPrice() {
        Bot bot = Bots.byId("last-price-first");
        assertSame(Bot.Move.LAST_PRICE, bot.next(buying(800, -1, false, false)));
        assertSame(Bot.Move.ACCEPT, bot.next(buying(600, -1, false, true)));
    }

    /** Offers only move toward the deal (PRD F2); with nothing better than the table left, a bot accepts. */
    @Test
    void aBotNeverGoesBackPastItsOwnLastPrice_andAcceptsWhenNothingBeatsTheTable() {
        Table table = buying(700, 650, false, false);
        assertEquals(650, table.legal(600), "never below its own last offer");
        assertEquals(-1, table.legal(700), "the table's own price is Accept's job");
        assertSame(Bot.Move.ACCEPT, Bots.byId("creeper").next(buying(655, 650, false, false)));
        assertEquals(-1, selling(500, 505).legal(495), "selling, the mirror: nothing below the buyer's price");
    }
}
