package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.QueuePoster;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.game.Replay;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveCodec;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Phase 9's INTEGRATION test (LLD §7.2): logic's golden replays through the real Game, the real SaveWriter
 * thread and real files. At every checkpoint, the file on disk has the replay's hash. Halfway, the game is
 * dropped, as a kill would, and the next launch loads it from disk and plays on to the same hashes (F15 AC1).
 * The replays are logic's (logic/src/test/resources/replays), played by {@code logic.game.Replay}, the one
 * class the tests and the dev menu share (Phase 11), on the replays' own day and version, so the hashes agree.
 */
class ReplayThroughTheWriterTest {

    @TempDir
    File dir;

    private final ContentPack pack = Content.pack();
    private final QueuePoster renderThread = new QueuePoster();

    @Test
    void everyReplay_onDisk_matchesItsHashes_andSurvivesAKillHalfway() throws IOException {
        List<Path> replays = replays();
        assertFalse(replays.isEmpty());
        for (Path file : replays) {
            String name = file.getFileName().toString();
            Replay replay = Replay.parse(name, new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            int hashes = 0;
            for (int i = 0; i < replay.size(); i++) {
                hashes += replay.isHash(i) ? 1 : 0;
            }
            int killAfterHash = hashes / 2;

            SaveFolder folder = new SaveFolder(new File(dir, name));
            SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE),
                    renderThread);
            ToGame listener = new ToGame();
            Game game = replay.newGame(pack, writer.sinkFor(listener));
            listener.game = game;
            int seen = 0;
            boolean resumed = false;
            for (int i = 0; i < replay.size(); i++) {
                String where = replay.where(i);
                if (!replay.isHash(i)) {
                    // A command line alone: it plays, or the rules refused it, which fails here.
                    List<Replay.Check> refused = replay.play(game, () -> null, i, i + 1);
                    assertTrue(refused.isEmpty(), where + ": " + (refused.isEmpty() ? "" : refused.get(0).refused));
                    continue;
                }
                assertTrue(writer.awaitIdle(5_000), where + ": the writer is still busy");
                renderThread.runAll();
                assertTrue(game.saveHealth().isOk(), where);
                assertEquals(replay.expectedHash(i), hashOnDisk(folder), where + ": the file on disk");
                if (++seen == killAfterHash) {
                    // A kill: the game is gone, and the next launch reads the file.
                    LoadOutcome loaded = new SaveLoader().load(new FileSaveFiles(folder), pack, Replay.VERSION_CODE);
                    assertEquals(LoadOutcome.Kind.LOADED, loaded.kind(), where);
                    ToGame next = new ToGame();
                    game = Game.resume(loaded, pack, writer.sinkFor(next), Replay.VERSION_CODE);
                    next.game = game;
                    resumed = true;
                }
            }
            assertTrue(resumed, name + " has a checkpoint to stop at");
        }
    }

    /**
     * Phase 14's DONE WHEN 2: a replayed market day, through the real writer and files, leaves exactly its deals
     * in the save. At each result the file holds today's deals in order: one more after a deal, which is the one
     * owed, and none more after a Lesson. Each morning and evening there are none; as a day ends, its best sale
     * becomes the best deal ever if it beats the one before (an earlier one keeps a tie; TRD §4.8).
     */
    @Test
    void aReplayedDay_leavesExactlyItsDealsInTheSave() throws Exception {
        int days = 0;
        int dealsSeen = 0;
        for (Path file : replays()) {
            String name = file.getFileName().toString();
            Replay replay = Replay.parse(name, new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            SaveFolder folder = new SaveFolder(new File(dir, "deals-" + name));
            SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE),
                    renderThread);
            ToGame listener = new ToGame();
            Game game = replay.newGame(pack, writer.sinkFor(listener));
            listener.game = game;
            List<Long> todays = new ArrayList<>();
            Map<Long, Long> profitOf = new HashMap<>();
            Long everSeq = null;
            Long everProfit = null;
            for (int i = 0; i < replay.size(); i++) {
                String where = replay.where(i);
                if (!replay.isHash(i)) {
                    List<Replay.Check> refused = replay.play(game, () -> null, i, i + 1);
                    assertTrue(refused.isEmpty(), where + ": " + (refused.isEmpty() ? "" : refused.get(0).refused));
                    continue;
                }
                assertTrue(writer.awaitIdle(5_000), where + ": the writer is still busy");
                renderThread.runAll();
                GameState saved = new SaveCodec().decode(new FileSaveFiles(folder).read(SaveFiles.Slot.GAME));
                String phase = saved.day().phase().id();
                if (!saved.owed().isEmpty() && saved.owed().get(0).kind() == OwedResult.Kind.DEAL) {
                    int last = saved.day().deals().size() - 1;
                    assertTrue(last >= 0, where);
                    assertEquals(saved.owed().get(0).dealSeq(), saved.day().deals().get(last).seq(),
                            where + ": the deal owed is the latest");
                    todays.add(saved.owed().get(0).dealSeq());
                    profitOf.put(saved.owed().get(0).dealSeq(), saved.day().deals().get(last).profit());
                    dealsSeen++;
                }
                if (phase.equals("trading")) {
                    assertEquals(todays, seqs(saved), where + ": exactly today's deals, in order");
                    for (int k = 0; k < saved.day().deals().size(); k++) {
                        assertEquals(saved.player().dayNumber(), saved.day().deals().get(k).day(), where);
                    }
                    continue;
                }
                assertTrue(saved.day().deals().isEmpty(), where + ": the " + phase + " has no deals");
                if (phase.equals("evening") && !todays.isEmpty()) {
                    days++;
                    for (Long seq : todays) {
                        Long profit = profitOf.get(seq);
                        if (profit != null && (everProfit == null || profit > everProfit)) {
                            everSeq = seq;
                            everProfit = profit;
                        }
                    }
                    todays.clear();
                }
                if (everSeq == null) {
                    assertNull(saved.records().bestDealEver(), where);
                } else {
                    assertEquals(everSeq.longValue(), saved.records().bestDealEver().seq(), where + ": the best deal");
                }
            }
        }
        assertTrue(days >= 4, days + " days ended with deals in them");
        assertTrue(dealsSeen >= 8, dealsSeen + " deals");
    }

    /** The seqs of the save's deals today, in order. */
    private static List<Long> seqs(GameState saved) {
        List<Long> seqs = new ArrayList<>();
        for (int k = 0; k < saved.day().deals().size(); k++) {
            seqs.add(saved.day().deals().get(k).seq());
        }
        return seqs;
    }

    private static List<Path> replays() throws IOException {
        Path folder = Paths.get(System.getProperty("repo.root"), "logic/src/test/resources/replays");
        List<Path> files = new ArrayList<>();
        try (java.util.stream.Stream<Path> listed = Files.list(folder)) {
            listed.filter(p -> p.toString().endsWith(".txt")).sorted().forEach(files::add);
        }
        return files;
    }

    /** The CRC32 in the header of game.json on disk. */
    private static String hashOnDisk(SaveFolder folder) throws IOException {
        return Replay.hashOf(new FileSaveFiles(folder).read(SaveFiles.Slot.GAME));
    }

    /** Hands the writer's reports to the game, as core.app does. */
    private static final class ToGame implements SaveWriter.Listener {
        Game game;

        @Override
        public void committed(long seqUpTo) {
            if (game != null) {
                game.committed(seqUpTo);
            }
        }

        @Override
        public void commitFailed(long seq, SaveProblem problem) {
            if (game != null) {
                game.commitFailed(seq, problem);
            }
        }
    }
}
