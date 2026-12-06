package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.QueuePoster;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Phase 9's INTEGRATION test (LLD §7.2): logic's golden replays through the real Game, the real SaveWriter
 * thread and real files. At every checkpoint, the file on disk has the replay's hash. Halfway, the game is
 * dropped, as a kill would, and the next launch loads it from disk and plays on to the same hashes (F15 AC1).
 * The replays are logic's (logic/src/test/resources/replays); the few lines that apply a command are a copy
 * of logic's testing.Replay, as {@link Content} copies its Packs. The clock is the same instant as logic's
 * FakeClock.sliceDay, so the hashes agree.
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
            List<String[]> lines = new ArrayList<>();
            long seed = parse(new String(Files.readAllBytes(file), StandardCharsets.UTF_8), lines);
            int hashes = 0;
            for (String[] line : lines) {
                hashes += line[1].equals("hash") ? 1 : 0;
            }
            int killAfterHash = hashes / 2;

            SaveFolder folder = new SaveFolder(new File(dir, name));
            SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE),
                    renderThread);
            ToGame listener = new ToGame();
            Game game = Game.newGame(pack, TestDisks.CLOCK, writer.sinkFor(listener), seed, 1);
            listener.game = game;
            int seen = 0;
            boolean resumed = false;
            for (String[] line : lines) {
                String where = name + " line " + line[0];
                if (!line[1].equals("hash")) {
                    Outcome<HaggleStep> outcome = apply(game, line);
                    assertTrue(outcome.isOk(), where + ": refused, " + (outcome.isOk() ? "" : outcome.reason()));
                    continue;
                }
                assertTrue(writer.awaitIdle(5_000), where + ": the writer is still busy");
                renderThread.runAll();
                assertTrue(game.saveHealth().isOk(), where);
                assertEquals(line[2], hashOnDisk(folder), where + ": the file on disk");
                if (++seen == killAfterHash) {
                    // A kill: the game is gone, and the next launch reads the file.
                    LoadOutcome loaded = new SaveLoader().load(new FileSaveFiles(folder), pack, 1);
                    assertEquals(LoadOutcome.Kind.LOADED, loaded.kind(), where);
                    ToGame next = new ToGame();
                    game = Game.resume(loaded, pack, writer.sinkFor(next), 1);
                    next.game = game;
                    resumed = true;
                }
            }
            assertTrue(resumed, name + " has a checkpoint to stop at");
        }
    }

    private static List<Path> replays() throws IOException {
        Path folder = Paths.get(System.getProperty("repo.root"), "logic/src/test/resources/replays");
        List<Path> files = new ArrayList<>();
        try (java.util.stream.Stream<Path> listed = Files.list(folder)) {
            listed.filter(p -> p.toString().endsWith(".txt")).sorted().forEach(files::add);
        }
        return files;
    }

    /** The replay's seed; its other lines into {@code lines}, each with its line number first. */
    private static long parse(String text, List<String[]> lines) {
        Long seed = null;
        String[] raw = text.replace("\r\n", "\n").split("\n");
        for (int i = 0; i < raw.length; i++) {
            String line = raw[i].trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] words = line.split("\\s+");
            if (seed == null) {
                seed = Long.parseLong(words[1]);
                continue;
            }
            String[] numbered = new String[words.length + 1];
            numbered[0] = String.valueOf(i + 1);
            System.arraycopy(words, 0, numbered, 1, words.length);
            lines.add(numbered);
        }
        return seed;
    }

    private static Outcome<HaggleStep> apply(Game game, String[] line) {
        switch (line[1]) {
            case "offer":
                return game.haggle().offer(game.turn(), Long.parseLong(line[2]));
            case "quick":
                for (HaggleView.Quick chip : game.haggle().current().haggle().quick()) {
                    if (chip.percent() == Integer.parseInt(line[2])) {
                        return game.haggle().quick(game.turn(), chip);
                    }
                }
                throw new AssertionError("no " + line[2] + "% chip");
            case "last-price":
                return game.haggle().askLastPrice(game.turn());
            case "accept":
                return game.haggle().accept(game.turn());
            case "walk":
                return game.haggle().walkAway(game.turn());
            case "continue":
                return game.haggle().continueToNext(game.turn());
            default:
                throw new IllegalArgumentException("no command " + line[1]);
        }
    }

    /** The CRC32 in the header of game.json on disk. */
    private static String hashOnDisk(SaveFolder folder) throws IOException {
        String text = new String(new FileSaveFiles(folder).read(SaveFiles.Slot.GAME), StandardCharsets.UTF_8);
        return text.substring(0, text.indexOf('\n')).split(" ")[1].toLowerCase(Locale.ROOT);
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
