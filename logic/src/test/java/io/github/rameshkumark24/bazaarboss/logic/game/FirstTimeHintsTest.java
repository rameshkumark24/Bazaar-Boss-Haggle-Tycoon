package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.records.Hints;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/**
 * The first-time hints (PRD F1, F2 AC13; Phase 12a): one at a time, each until "Got it", and never again, even
 * after a restart (§7.10). Which one shows is the rules' choice, never a screen's.
 */
class FirstTimeHintsTest {

    @Test
    void theFirstHaggle_showsBuying_thenPatience_thenNothing() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        assertEquals(Hints.BUYING, game.haggle().current().hintId(), "the walk-in seller comes first (F1)");
        assertEquals(Hints.PATIENCE, game.records().dismissHint(game.turn(), Hints.BUYING).view().hintId());
        assertNull(game.records().dismissHint(game.turn(), Hints.PATIENCE).view().hintId());
        assertEquals(Arrays.asList(Hints.BUYING, Hints.PATIENCE), Play.state(sink).hintsSeen());
    }

    @Test
    void onlyTheHintShowing_canBeDismissed_andAnOldTurnChangesNothing() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        TurnRef before = game.turn();
        assertEquals(Rejected.NOT_AVAILABLE, game.records().dismissHint(game.turn(), Hints.GOAL).reason());
        assertEquals(Rejected.NOT_AVAILABLE, game.records().dismissHint(game.turn(), "hint_nonsense").reason());
        int commits = sink.commits();
        assertTrue(game.records().dismissHint(game.turn(), Hints.BUYING).isOk());
        assertEquals(commits + 1, sink.commits(), "one commit: the hint is saved as seen");
        assertEquals(Rejected.STALE_TURN, game.records().dismissHint(before, Hints.PATIENCE).reason());
        assertEquals(commits + 1, sink.commits());
        assertEquals(Hints.PATIENCE, game.haggle().current().hintId());
    }

    @Test
    void aDismissedHintNeverShowsAgain_evenAfterARestart() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        game.records().dismissHint(game.turn(), Hints.BUYING);
        Game resumed = Saves.resume(sink.last(), new RecordingSink());
        assertEquals(Hints.PATIENCE, resumed.haggle().current().hintId());
    }

    @Test
    void theFirstDealResult_showsTheGoalHint_once() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        Play.accept(game);
        assertEquals(Hints.GOAL, game.haggle().current().hintId());
        assertNull(game.records().dismissHint(game.turn(), Hints.GOAL).view().hintId());
        for (int customers = 0; customers < 10; customers++) {
            Play.next(game);
            if (game.haggle().current().haggle().acceptAvailable()) {
                Play.accept(game);
                assertFalse(Hints.GOAL.equals(game.haggle().current().hintId()), "never twice");
            } else {
                Play.leave(game);
            }
        }
    }

    /**
     * On a deal result the hint is a line on the card, and Continue dismisses it with the card, so the card keeps
     * one action (DESIGN §2.7, row 10; Phase 12a, item 4). It still never shows twice, and it's saved in
     * Continue's one commit.
     */
    @Test
    void continueOnAResultWithItsHint_dismissesTheHint() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        Play.accept(game);
        assertEquals(Hints.GOAL, game.haggle().current().hintId());
        int commits = sink.commits();
        assertTrue(game.haggle().continueToNext(game.turn()).isOk());
        assertEquals(commits + 1, sink.commits(), "one commit: back at the stall, and the hint seen");
        assertTrue(Play.state(sink).hintsSeen().contains(Hints.GOAL), "Continue counts as Got it");
        Play.toTheNextHaggle(game);
        for (int customers = 0; customers < 10; customers++) {
            if (game.haggle().current().haggle().acceptAvailable()) {
                Play.accept(game);
                assertFalse(Hints.GOAL.equals(game.haggle().current().hintId()), "never twice");
            } else {
                Play.leave(game);
            }
            Play.next(game);
        }
    }

    @Test
    void theFirstSale_showsTheSellingHint_andALessonShowsNone() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        Play.leave(game);
        assertNull(game.haggle().current().hintId(), "a Lesson teaches on its own");
        Play.next(game);
        assertTrue(Play.untilABuyer(game, sink, 30));
        assertEquals(Hints.SELLING, game.haggle().current().hintId());
    }
}
