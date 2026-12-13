package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.DyingDisk;
import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.Heard;
import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.QueuePoster;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveCodec;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * IDEA H4-11, PRD §7.10, DONE WHEN 3: the process dies at each step of a commit, and the next launch loads the
 * state from before the command or after it, never anything between. The real Game, the real writer, real files.
 */
class SaveWriterKillPointTest {

    @TempDir
    File dir;

    @ParameterizedTest(name = "killed {0}")
    @EnumSource(DyingDisk.Step.class)
    void aKillAtEachStepOfACommit_reloadsAsBeforeOrAfter_neverBetween(DyingDisk.Step step) throws Exception {
        SaveFolder folder = new SaveFolder(dir);
        DyingDisk disk = new DyingDisk(folder, new FileSaveDisk(folder, TestDisks.REPLACE));
        QueuePoster renderThread = new QueuePoster();
        Heard heard = new Heard();
        SaveWriter writer = SaveWriter.open(folder.key(), disk, renderThread);
        SaveSink toWriter = writer.sinkFor(heard);
        List<byte[]> sent = new ArrayList<>();
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> {
            sent.add(document);
            toWriter.commit(seq, document);
        }, 42, 1);
        assertTrue(writer.awaitIdle(5_000));
        byte[] before = sent.get(0);
        assertArrayEquals(before, TestDisks.read(folder.game()), "the state before the command is on disk");

        disk.dieAt(step);
        assertTrue(game.haggle().accept(game.turn()).isOk(), "a deal: cash, the deal record, the owed result");
        byte[] after = sent.get(1);
        assertTrue(disk.died.await(5, TimeUnit.SECONDS), "the writer reached the kill point");
        renderThread.runAll();
        assertEquals(Arrays.asList("committed 1"), heard.events, "a commit that died was never reported as saved");

        LoadOutcome reloaded = new SaveLoader().load(new FileSaveFiles(folder), Content.pack(), 1);
        assertEquals(LoadOutcome.Kind.LOADED, reloaded.kind(), reloaded.toString());
        byte[] loaded = new SaveCodec().encode(reloaded.state());
        boolean isBefore = Arrays.equals(before, loaded);
        boolean isAfter = Arrays.equals(after, loaded);
        assertTrue(isBefore || isAfter, "the reload is neither before the command nor after it");
        assertEquals(step == DyingDisk.Step.AFTER_THE_RENAME_BEFORE_THE_CALLBACK, isAfter,
                "only a kill after the rename keeps the command");
    }
}
