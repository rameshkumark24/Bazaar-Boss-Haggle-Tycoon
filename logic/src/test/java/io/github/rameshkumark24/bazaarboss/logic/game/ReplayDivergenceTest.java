package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * A replay that leaves the file's path, as it would on a platform that computes differently: it stops at the
 * first difference and says where, rather than playing on against the wrong state, or throwing (the dev menu
 * plays these on the phone, code review 2026-12-10, finding 1).
 */
class ReplayDivergenceTest {

    /** After a hash that differs, the next command would meet a state the file never saw. */
    @Test
    void aHashThatDiffers_stopsThePlay_andNothingAfterItRuns() {
        Replay replay = Replay.parse("drift.txt", "seed 11\naccept\nhash 00000000\noffer 520\n");
        RecordingSink sink = new RecordingSink();
        Game game = replay.newGame(Packs.slice(), sink);
        int commits = sink.commits();
        List<Replay.Check> checks = replay.play(game, sink::last, 0, replay.size());
        assertEquals(1, checks.size(), "it stops at the first difference");
        assertFalse(checks.get(0).matches());
        assertNull(checks.get(0).refused);
        assertEquals(3, checks.get(0).line, "the file's line number");
        assertEquals(commits + 1, sink.commits(), "the accept ran, the offer after the difference didn't");
    }

    /** A command the rules refuse is a check that fails, with the reason, not an exception. */
    @Test
    void aRefusedCommand_isACheckThatFails() {
        Replay replay = Replay.parse("refused.txt", "seed 11\ncontinue\nhash 00000000\n");
        RecordingSink sink = new RecordingSink();
        List<Replay.Check> checks = replay.play(replay.newGame(Packs.slice(), sink), sink::last, 0, replay.size());
        assertEquals(1, checks.size());
        assertFalse(checks.get(0).matches());
        assertNotNull(checks.get(0).refused, "why the rules refused it");
        assertEquals("continue", checks.get(0).expected);
        assertEquals(2, checks.get(0).line);
    }

    /** The line comes from the file, whatever the file is called (finding 8). */
    @Test
    void theLineNumber_doesntDependOnTheFileName() {
        Replay replay = Replay.parse("baseline-seed-3.txt", "# a comment\nseed 11\naccept\nhash 00000000\n");
        RecordingSink sink = new RecordingSink();
        List<Replay.Check> checks = replay.play(replay.newGame(Packs.slice(), sink), sink::last, 0, replay.size());
        assertEquals(4, checks.get(0).line);
        assertEquals("baseline-seed-3.txt line 4", checks.get(0).where);
    }
}
