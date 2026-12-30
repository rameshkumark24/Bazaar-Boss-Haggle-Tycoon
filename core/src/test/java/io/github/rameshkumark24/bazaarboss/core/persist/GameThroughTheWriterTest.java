package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.QueuePoster;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.TurnRef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The real Game saving through the real writer to real files, as the phone will (LLD §7.2). */
class GameThroughTheWriterTest {

    @TempDir
    File dir;

    private final ContentPack pack = Content.pack();
    private final QueuePoster renderThread = new QueuePoster();

    /** IN-1, DONE WHEN 6: a double tap on Accept reaches the disk once, as one deal. */
    @Test
    void aDoubleTapOnAccept_makesOneDeal_onDisk() {
        SaveFolder folder = new SaveFolder(dir);
        AtomicInteger writes = new AtomicInteger();
        SaveWriter writer = SaveWriter.open(folder.key(), counting(new FileSaveDisk(folder, TestDisks.REPLACE), writes),
                renderThread);
        ToGame listener = new ToGame();
        Game game = Game.newGame(pack, Clocks.SLICE_DAY, writer.sinkFor(listener), 42, 1);
        listener.game = game;
        TurnRef seen = game.turn();
        assertTrue(game.haggle().accept(seen).isOk());
        assertEquals(Rejected.STALE_TURN, game.haggle().accept(seen).reason());
        assertTrue(writer.awaitIdle(5_000));
        renderThread.runAll();
        assertTrue(game.saveHealth().isOk());
        assertTrue(writes.get() <= 2, "the new game and one deal: " + writes.get() + " writes");
        LoadOutcome reloaded = new SaveLoader().load(new FileSaveFiles(folder), pack, 1);
        assertEquals(1, reloaded.state().stats().deals());
        assertEquals(1, reloaded.state().day().deals().size());
    }

    /** F15 AC1: the game dies, and the next launch is at the same seller, offers, mood and patience. */
    @Test
    void afterAKill_theNextLaunchIsWhereThePlayerWas() {
        SaveFolder folder = new SaveFolder(dir);
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE), renderThread);
        ToGame listener = new ToGame();
        Game game = Game.newGame(pack, Clocks.SLICE_DAY, writer.sinkFor(listener), 7, 1);
        listener.game = game;
        game.haggle().quick(game.turn(), game.haggle().current().haggle().quick().get(1));
        HaggleView view = game.haggle().current().haggle();
        game.haggle().offer(game.turn(), view.offerMin());
        HaggleView before = game.haggle().current().haggle();
        assertTrue(writer.awaitIdle(5_000), "pause() drains the writer before the process can die (TD-38)");

        LoadOutcome reloaded = new SaveLoader().load(new FileSaveFiles(folder), pack, 1);
        Game resumed = Game.resume(reloaded, pack, writer.sinkFor(new ToGame()), 1);
        HaggleView after = resumed.haggle().current().haggle();
        assertEquals(before.visitId(), after.visitId());
        assertEquals(before.priceOnTable(), after.priceOnTable());
        assertEquals(before.offers().size(), after.offers().size());
        assertEquals(before.mood(), after.mood());
        assertEquals(before.patience(), after.patience());
    }

    /** SV-5: a commit that fails leaves the game unsaved, and the next one that lands clears it. */
    @Test
    void aFailedCommitShowsInSaveHealth_untilOneLands() {
        SaveFolder folder = new SaveFolder(dir);
        AtomicInteger failuresLeft = new AtomicInteger(1);
        SaveDisk real = new FileSaveDisk(folder, TestDisks.REPLACE);
        SaveDisk full = new SaveDisk() {
            @Override
            public void writeTemp(byte[] document) throws IOException {
                if (failuresLeft.getAndDecrement() > 0) {
                    throw new IOException("write failed: ENOSPC (No space left on device)");
                }
                real.writeTemp(document);
            }

            @Override
            public void syncTemp() throws IOException {
                real.syncTemp();
            }

            @Override
            public boolean replaceSave() throws IOException {
                return real.replaceSave();
            }

            @Override
            public boolean rotateBackups(boolean onlyIfChanged) throws IOException {
                return real.rotateBackups(onlyIfChanged);
            }

            @Override
            public void wipe(List<File> folders) {
                throw new UnsupportedOperationException("nobody starts over in this test");
            }
        };
        SaveWriter writer = SaveWriter.open(folder.key(), full, renderThread);
        ToGame listener = new ToGame();
        Game game = Game.newGame(pack, Clocks.SLICE_DAY, writer.sinkFor(listener), 42, 1);
        listener.game = game;
        assertTrue(writer.awaitIdle(5_000));
        renderThread.runAll();
        assertEquals(SaveProblem.STORAGE_FULL, game.saveHealth().problem());
        game.haggle().walkAway(game.turn());
        assertTrue(writer.awaitIdle(5_000));
        renderThread.runAll();
        assertTrue(game.saveHealth().isOk());
    }

    private static SaveDisk counting(SaveDisk real, AtomicInteger writes) {
        return new SaveDisk() {
            @Override
            public void writeTemp(byte[] document) throws IOException {
                writes.incrementAndGet();
                real.writeTemp(document);
            }

            @Override
            public void syncTemp() throws IOException {
                real.syncTemp();
            }

            @Override
            public boolean replaceSave() throws IOException {
                return real.replaceSave();
            }

            @Override
            public boolean rotateBackups(boolean onlyIfChanged) throws IOException {
                return real.rotateBackups(onlyIfChanged);
            }

            @Override
            public void wipe(List<File> folders) {
                throw new UnsupportedOperationException("nobody starts over in this test");
            }
        };
    }

    /** Hands the writer's reports to the game, as core.app will, once the game exists. */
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
