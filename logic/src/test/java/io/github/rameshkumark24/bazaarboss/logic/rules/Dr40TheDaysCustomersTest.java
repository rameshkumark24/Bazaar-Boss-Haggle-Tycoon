package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPlanner;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * DR40: the day's customers (PRD F6). A day plans 5–8, and every customer type comes each day; up to 3 wait at the
 * stall at once; "Close for the day" sends the line home quietly; and the day ends after its last customer, into an
 * evening, with the next morning opening again.
 */
class Dr40TheDaysCustomersTest {

    private static final List<String> TYPES = Arrays.asList("walk_in_seller", "shrewd_trader", "busy_shopper",
            "antique_collector", "smooth_talker");

    private RecordingSink sink = new RecordingSink();

    @Test
    void dr40_aDayHas5To8_andEveryTypeComes() {
        int[] counts = new int[9];
        for (long seed = 1; seed <= 2_000; seed++) {
            List<String> plan = DayPlanner.plan(Rng.seeded(seed), TYPES, 5, 8, null);
            assertTrue(plan.size() >= 5 && plan.size() <= 8, "seed " + seed + ": " + plan);
            assertTrue(plan.containsAll(TYPES), "seed " + seed + ": " + plan);
            counts[plan.size()]++;
        }
        for (int size = 5; size <= 8; size++) {
            assertTrue(counts[size] > 300, "each count from 5 to 8 is drawn: " + Arrays.toString(counts));
        }
    }

    @Test
    void dr40_afterTheFirstCustomer_theStallTrades_withThreeWaiting() {
        Game game = Play.atTheStall(42, sink);
        StallStep stall = game.stall().current();
        assertEquals(DayPhase.TRADING, stall.phase());
        assertEquals(1, stall.dayNumber());
        assertEquals(3, stall.waiting().size(), "Day 1 plans 5–8, and three wait at once (DR40)");
        assertTrue(stall.canClose());
        assertFalse(stall.haggling());
    }

    /**
     * Close for the day (DR40; F6 AC3): those waiting leave quietly, with no reputation change, and the items the
     * buyers among them held are free again. The day's customers, deals and plan are cleared, and it counts as
     * finished.
     */
    @Test
    void dr40_closingForTheDay_sendsTheLineHomeQuietly() {
        Game game = null;
        for (long seed = 1; seed <= 50 && game == null; seed++) {
            sink = new RecordingSink();
            Game candidate = Play.atTheStall(seed, sink);
            if (Play.waitingBuyer(Play.state(sink)) != null) {
                game = candidate;
            }
        }
        assertNotNull(game, "a buyer waits at the stall after the first purchase, on some seed");
        GameState before = Play.state(sink);
        assertTrue(anyReserved(before), "the waiting buyer holds their item");
        StallStep closed = game.stall().closeForTheDay(game.turn()).view();
        assertEquals(DayPhase.EVENING, closed.phase());
        assertTrue(closed.waiting().isEmpty());
        GameState after = Play.state(sink);
        assertEquals(before.player().reputation(), after.player().reputation());
        assertFalse(anyReserved(after), "every item is free again");
        assertTrue(after.day().visits().isEmpty() && after.day().deals().isEmpty() && after.day().toCome().isEmpty());
        assertEquals(1, after.stats().gameDaysFinished());
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().closeForTheDay(game.turn()).reason(), "closed already");
    }

    /**
     * The day ends after its last customer, at Continue (DR40), never with a result still showing (LC-3). The
     * evening is the same day; Start Day 2 is the next morning, with bohni back, and opening brings the line.
     * Every customer is left here, so the stall holds nothing, and a busy shopper, who only buys, doesn't come:
     * the day has 4–8, not 5–8.
     */
    @Test
    void dr40_aDayEnds_afterItsLastCustomer_andTheNextMorningOpensAgain() {
        Game game = Saves.newGame(42, sink);
        int customers = 0;
        StallStep stall;
        do {
            Play.leave(game);
            stall = game.haggle().continueToNext(game.turn()).view();
            customers++;
            assertTrue(customers <= 8, "a day plans at most 8");
            assertEquals(customers == 1, stall.haggling(), "only the first seller's Continue opens a haggle (EF-1)");
            if (stall.phase() == DayPhase.TRADING && !stall.haggling()) {
                assertTrue(game.stall().serve(game.turn(), stall.waiting().get(0).visitId()).isOk());
            }
        } while (stall.phase() == DayPhase.TRADING);
        assertEquals(DayPhase.EVENING, stall.phase());
        assertTrue(customers >= 4, customers + " customers");
        GameState evening = Play.state(sink);
        assertEquals(1, evening.player().dayNumber());
        assertEquals(1, evening.stats().gameDaysFinished());
        assertTrue(evening.owed().isEmpty() && evening.day().visits().isEmpty());
        StallStep morning = game.stall().startNextDay(game.turn()).view();
        assertEquals(DayPhase.MORNING, morning.phase());
        assertEquals(2, morning.dayNumber());
        assertTrue(morning.waiting().isEmpty());
        assertFalse(Play.state(sink).day().bohniDone());
        assertEquals(2, Play.state(sink).stats().gameDaysStarted());
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().startNextDay(game.turn()).reason(), "started already");
        StallStep open = game.stall().openStall(game.turn()).view();
        assertEquals(DayPhase.TRADING, open.phase());
        assertTrue(!open.waiting().isEmpty() && open.waiting().size() <= 3, open.waiting().size() + " waiting");
    }

    private static boolean anyReserved(GameState state) {
        for (OwnedItem item : state.godown().items()) {
            if (item.reserved()) {
                return true;
            }
        }
        return false;
    }
}
