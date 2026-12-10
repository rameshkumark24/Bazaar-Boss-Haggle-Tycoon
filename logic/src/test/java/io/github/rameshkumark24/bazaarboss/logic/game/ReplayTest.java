package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Replays;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The golden replays (LLD §7.1; TRD §4.3): the same seed and commands give the same state, hash for hash,
 * whether played straight through or resumed from the save at any checkpoint (F15 AC1, LC-3). A changed hash
 * is a changed rule: on purpose, record the replay again; by accident, it's a bug.
 */
class ReplayTest {

    @Test
    void everyReplayEndsInItsHashes() throws Exception {
        List<Replay> replays = Replays.all();
        assertFalse(replays.isEmpty(), "logic/src/test/resources/replays has no replays");
        for (Replay replay : replays) {
            RecordingSink sink = new RecordingSink();
            Game game = replay.newGame(Packs.slice(), sink);
            Replays.play(replay, game, sink::last, 0, replay.size());
        }
    }

    /**
     * The phone's way (LLD §7.5): the whole replay in memory, as the dev menu plays it, gives the file's every
     * hash. It prints them, as the phone does, to compare the two (Phase 11, DONE WHEN 2).
     */
    @Test
    void playedInMemory_asOnThePhone_eachHashIsTheFiles() throws Exception {
        for (Replay replay : Replays.all()) {
            List<Replay.Check> checks = replay.playInMemory(Packs.slice());
            assertTrue(checks.size() >= 10, replay.name);
            for (Replay.Check check : checks) {
                assertEquals(check.expected, check.actual, check.where);
                System.out.println("replay " + check.where + ": " + check.actual);
            }
        }
    }

    /** At every checkpoint, the game reloaded from its save plays on to the same hashes. */
    @Test
    void aReplayResumedFromAnySave_endsTheSame() throws Exception {
        for (Replay replay : Replays.all()) {
            int checkpoints = 0;
            for (int at = 0; at < replay.size(); at++) {
                if (!replay.isHash(at)) {
                    continue;
                }
                checkpoints++;
                RecordingSink sink = new RecordingSink();
                Game game = replay.newGame(Packs.slice(), sink);
                Replays.play(replay, game, sink::last, 0, at + 1);
                RecordingSink after = new RecordingSink();
                Game resumed = Saves.resume(sink.last(), after);
                Replays.play(replay, resumed, () -> after.commits() == 0 ? sink.last() : after.last(), at + 1,
                        replay.size());
            }
            assertTrue(checkpoints >= 10, replay.name + " checks the state after every customer");
        }
    }

    /** The hash is the save's own CRC, as the phone will print it. */
    @Test
    void theHashIsTheSavesHeaderCrc() {
        RecordingSink sink = new RecordingSink();
        Saves.newGame(42, sink);
        String header = new String(sink.last(), StandardCharsets.UTF_8).split("\n")[0];
        assertTrue(header.matches("BBSAVE [0-9a-f]{8} [0-9]+"), header);
        assertEquals(header.split(" ")[1], Replay.hashOf(sink.last()));
    }
}
