package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Offer;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Party;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Each habit plays the way its name says, buying and selling, and only makes moves the rules allow. The grid
 * is the real one: ₹5 steps from ₹100, ₹10 from ₹1,000.
 */
class HabitsTest {

    private static final BazaarSteps STEPS = BazaarSteps.of(0, 1, 100, 5, 1_000, 10, 10_000, 50, 100_000, 100);

    /** A seller asking {@code table}; the player's last offer, or none. */
    private static HabitTable buying(long table, long lastOffer, boolean calledBack, boolean lastPriceUsed) {
        OfferedItem lamp = new OfferedItem("brass_lamp", 3, null, Collections.<String>emptyList());
        Visit visit = new Visit(1, "walk_in_seller", null, Direction.SELLS, null, lamp, 300, 800, 3, 4, 0,
                VisitStatus.WAITING, calledBack);
        return new HabitTable(visit, haggle(table, lastOffer, lastPriceUsed), STEPS);
    }

    /** A buyer offering {@code table}; the player's last price, or none. */
    private static HabitTable selling(long table, long lastOffer) {
        Visit visit = new Visit(1, "busy_shopper", null, Direction.BUYS, 1L, null, 900, 400, 2, 2, 0,
                VisitStatus.WAITING, false);
        return new HabitTable(visit, haggle(table, lastOffer, false), STEPS);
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

    private static void assertOffer(long price, Habit.Move move) {
        assertEquals(Habit.Move.Kind.OFFER, move.kind);
        assertEquals(price, move.price);
    }

    @Test
    void theLowballerInsults_thenGivesUpATenthOfTheGap() {
        Habit habit = Habits.byId("lowballer");
        assertOffer(320, habit.next(buying(800, -1, false, false)));
        assertOffer(355, habit.next(buying(700, 320, false, false)));
        assertOffer(640, habit.next(selling(400, -1)));
    }

    @Test
    void theCreeperOpensAtTheBigChip_thenMovesOneStep() {
        Habit habit = Habits.byId("creeper");
        assertOffer(600, habit.next(buying(800, -1, false, false)));
        assertOffer(605, habit.next(buying(700, 600, false, false)));
        assertOffer(500, habit.next(selling(400, -1)));
        assertOffer(495, habit.next(selling(450, 500)));
    }

    @Test
    void theSplitterSplitsTheDifference() {
        Habit habit = Habits.byId("splitter");
        assertOffer(600, habit.next(buying(800, -1, false, false)));
        assertOffer(650, habit.next(buying(700, 600, false, false)));
        assertOffer(475, habit.next(selling(450, 500)));
    }

    @Test
    void theImpatientBotOffersOnce_thenTakesWhateverComes() {
        Habit habit = Habits.byId("impatient");
        assertOffer(720, habit.next(buying(800, -1, false, false)));
        assertSame(Habit.Move.ACCEPT, habit.next(buying(780, 720, false, false)));
    }

    @Test
    void theHonestBotTakesTheFirstPrice() {
        assertSame(Habit.Move.ACCEPT, Habits.byId("honest").next(buying(800, -1, false, false)));
        assertSame(Habit.Move.ACCEPT, Habits.byId("honest").next(selling(400, -1)));
    }

    @Test
    void theWalkerWalks_andTakesTheCallBack() {
        Habit habit = Habits.byId("walker");
        assertSame(Habit.Move.WALK, habit.next(buying(800, -1, false, false)));
        assertSame(Habit.Move.ACCEPT, habit.next(buying(650, -1, true, false)));
    }

    @Test
    void theLastPriceBotAsksFirst_andTakesTheFirmPrice() {
        Habit habit = Habits.byId("last-price-first");
        assertSame(Habit.Move.LAST_PRICE, habit.next(buying(800, -1, false, false)));
        assertSame(Habit.Move.ACCEPT, habit.next(buying(600, -1, false, true)));
    }

    /** Offers only move toward the deal (PRD F2); with nothing better than the table left, a habit accepts. */
    @Test
    void aBotNeverGoesBackPastItsOwnLastPrice_andAcceptsWhenNothingBeatsTheTable() {
        HabitTable table = buying(700, 650, false, false);
        assertEquals(650, table.legal(600), "never below its own last offer");
        assertEquals(-1, table.legal(700), "the table's own price is Accept's job");
        assertSame(Habit.Move.ACCEPT, Habits.byId("creeper").next(buying(655, 650, false, false)));
        assertEquals(-1, selling(500, 505).legal(495), "selling, the mirror: nothing below the buyer's price");
    }

    /** In a real game a habit moves on what the screen shows, so its move is one the game's command takes (Phase 20). */
    @Test
    void inAGame_aHabitsMoveIsOneTheGameTakes() {
        Game game = Saves.newGame(5, new RecordingSink());
        long asked = game.haggle().current().haggle().priceOnTable();
        assertSame(Habit.Move.ACCEPT, Habits.nextIn(game, Habits.byId("honest")));
        Habit.Move offer = Habits.nextIn(game, Habits.byId("creeper"));
        assertEquals(Habit.Move.Kind.OFFER, offer.kind());
        assertTrue(offer.price() < asked, "buying, it offers less than the " + asked + " asked");
        assertTrue(game.haggle().offer(game.turn(), offer.price()).isOk());
        Play.leave(game);
        assertThrows(IllegalArgumentException.class, () -> Habits.nextIn(game, Habits.byId("honest")));
    }
}
