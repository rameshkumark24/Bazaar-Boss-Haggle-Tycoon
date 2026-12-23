package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.NextCustomerView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * EF-1 (PRD F1; EDGE-CASES EF-1, F-5): a new player who makes no deal still reaches the game. When the first walk-in
 * seller leaves without one, Continue brings a second; when that one leaves too, the stall opens anyway, with one hint.
 */
class TheStallOpensAnywayTest {

    private final RecordingSink sink = new RecordingSink();

    @Test
    void ef01_theFirstSellerLeft_continueBringsTheSecond_inOneCommit() {
        ContentPack pack = Saves.pack();
        Game game = Saves.newGame(42, sink);
        Play.leave(game);
        HaggleStep lesson = game.haggle().current();
        NextCustomerView next = lesson.next();
        assertTrue(next.selling(), "the Lesson says who comes next: someone selling");
        int commits = sink.commits();
        StallStep step = game.haggle().continueToNext(game.turn()).view();
        assertEquals(commits + 1, sink.commits());
        assertTrue(step.haggling(), "no stop at the stall, which the player hasn't seen yet (F1 AC2)");
        Visit second = Play.haggling(sink);
        assertEquals(Packs.WALK_IN_SELLER, second.customerTypeId());
        assertEquals(next.customerLineId(), game.haggle().current().haggle().customerLineId(), "who the Lesson said");
        assertEquals(pack.items().get(1).id(), second.brings().itemDefId(), "another item, not the lamp again");
        assertFalse(second.brings().fake(), "genuine, as the first was");
    }

    @Test
    void ef01_twoSellersLeft_theStallOpens_withItsOneHint() {
        Game game = Saves.newGame(42, sink);
        StallStep stall = Play.leaveToTheStall(game);
        assertTrue(stall.trading() && !stall.haggling());
        assertFalse(stall.waiting().isEmpty(), "there's someone to tap");
        assertEquals(LineId.HINT_NO_DEAL, stall.hintId());
        assertEquals(2, Play.state(sink).stats().haggles());
        assertEquals(Saves.pack().tuning().startingCash(), stall.cash(), "and the cash is all there");
    }

    /** A kill on the first Lesson, then a relaunch: Continue still brings the second seller, the same one. */
    @Test
    void ef01_aRestartOnTheLesson_changesNothing() {
        Game game = Saves.newGame(42, sink);
        Play.leave(game);
        RecordingSink after = new RecordingSink();
        Game restarted = Saves.resume(sink.last(), after);
        assertTrue(restarted.haggle().continueToNext(restarted.turn()).view().haggling());
        game.haggle().continueToNext(game.turn());
        assertEquals(Play.haggling(sink).id(), Play.haggling(after).id());
        assertEquals(Play.haggling(sink).openingPrice(), Play.haggling(after).openingPrice());
    }

    @Test
    void ef01_aDealWithTheSecondSeller_opensTheStallTheUsualWay() {
        Game game = Saves.newGame(42, sink);
        Play.leave(game);
        game.haggle().continueToNext(game.turn());
        Play.accept(game);
        StallStep stall = game.haggle().continueToNext(game.turn()).view();
        assertFalse(stall.haggling());
        assertEquals(LineId.HINT_STALL, stall.hintId(), "the stall's own hint: there's been a deal");
    }

    @Test
    void ef01_aDealWithTheFirstSeller_bringsNoSecondOne() {
        Game game = Play.atTheStall(42, sink);
        assertEquals(1, Play.state(sink).stats().haggles());
        assertFalse(game.stall().current().haggling());
    }

    /** Whoever the seed, the second seller can be bought from too, and the day keeps DR40: 5–8, every type. */
    @Test
    void ef01_theSecondSeller_fitsTheStartingCash_andTheDaysPlan() {
        ContentPack pack = Saves.pack();
        for (long seed = 0; seed < 1_000; seed++) {
            RecordingSink saves = new RecordingSink();
            Game game = Saves.newGame(seed, saves);
            int planned = 1 + Play.state(saves).day().toCome().size();
            Play.leave(game);
            game.haggle().continueToNext(game.turn());
            String where = "seed " + seed;
            HaggleView haggle = game.haggle().current().haggle();
            assertTrue(haggle.priceOnTable() <= pack.tuning().startingCash(), where + ": ₹" + haggle.priceOnTable());
            assertTrue(haggle.acceptAvailable(), where);
            GameState state = Play.state(saves);
            List<String> today = new ArrayList<>(state.day().toCome());
            for (Visit visit : state.day().visits()) {
                today.add(visit.customerTypeId());
                assertTrue(visit.direction() == Direction.SELLS, where + ": nothing on display, so nobody buys");
            }
            assertEquals(Math.max(6, planned), today.size(), where + ": one more only on a day of five");
            assertTrue(today.containsAll(Customers.typeIds(pack)), where + ": " + today);
        }
    }

    @Test
    void ef01_gotItOnTheStallsHint_isForGood_andOnlyTheOneShowing() {
        Game game = Saves.newGame(42, sink);
        StallStep stall = Play.leaveToTheStall(game);
        int commits = sink.commits();
        assertFalse(game.records().dismissStallHint(stall.turn(), LineId.HINT_STALL).isOk(), "not the one showing");
        assertEquals(commits, sink.commits());
        assertNull(game.records().dismissStallHint(stall.turn(), stall.hintId()).view().hintId());
        assertEquals(commits + 1, sink.commits());
        assertFalse(game.records().dismissStallHint(stall.turn(), stall.hintId()).isOk(), "an old turn (IN-1)");
        Game restarted = Saves.resume(sink.last(), new RecordingSink());
        assertNull(restarted.stall().current().hintId());
    }
}
