package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.Heard;
import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.QueuePoster;
import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.SlowDisk;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The save writer with real files (TRD §4.10; LLD §7.2): what lands, what's reported, and when. */
class SaveWriterTest {

    @TempDir
    File dir;

    private SaveFolder folder;
    private final QueuePoster poster = new QueuePoster();
    private final Heard heard = new Heard();

    @BeforeEach
    void setUp() {
        folder = new SaveFolder(dir);
    }

    /**
     * LC-1's duplicate launcher calls libGDX's initialize(), which points Gdx.app at the duplicate until the live
     * activity resumes. A result posted through "whatever Gdx.app is now" lands in a queue that never runs, and
     * the game's TapGuard waits for it forever. So each game's results go through that game's own poster.
     */
    @Test
    void aResultReachesTheGameThatCommitted_evenWhileADuplicateHoldsGdxApp() {
        QueuePoster duplicate = new QueuePoster(); // where Gdx.app points when the write ends
        QueuePoster game = new QueuePoster(); // the live game's own render thread
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE), duplicate);
        writer.sinkFor(heard, game).commit(1, bytes("a move"));
        assertTrue(writer.awaitIdle(5_000));
        game.runAll();
        assertEquals(Arrays.asList("committed 1"), heard.events);
    }

    @Test
    void aCommitReachesTheDisk_andOnlyThenSaysSo() throws IOException {
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE), poster);
        writer.sinkFor(heard).commit(1, bytes("first"));
        assertTrue(writer.awaitIdle(5_000));
        assertArrayEquals(bytes("first"), TestDisks.read(folder.game()));
        assertFalse(folder.temp().exists(), "the temp file was renamed into place");
        poster.runAll();
        assertEquals(Arrays.asList("committed 1"), heard.events);
        writer.sinkFor(heard).commit(2, bytes("second"));
        assertTrue(writer.awaitIdle(5_000));
        assertArrayEquals(bytes("second"), TestDisks.read(folder.game()));
    }

    /** SV-4: a rename that fails is a failed commit, and the save stays as it was. */
    @Test
    void aRenameThatFails_isAFailedCommit() throws IOException {
        assertTrue(folder.game().getParentFile().mkdirs());
        Files.write(folder.game().toPath(), bytes("old"));
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, (from, to) -> false), poster);
        writer.sinkFor(heard).commit(1, bytes("new"));
        assertTrue(writer.awaitIdle(5_000));
        poster.runAll();
        assertEquals(Arrays.asList("failed 1 IO"), heard.events);
        assertArrayEquals(bytes("old"), TestDisks.read(folder.game()));
    }

    /** F15 AC4: a full phone is told so, and the writer goes on to the next commit. */
    @Test
    void aFullPhoneIsStorageFull_andTheNextCommitStillRuns() {
        AtomicReference<String> failNext = new AtomicReference<>("write failed: ENOSPC (No space left on device)");
        SaveWriter writer = SaveWriter.open(folder.key(), failingFirst(failNext), poster);
        SaveSink sink = writer.sinkFor(heard);
        sink.commit(1, bytes("one"));
        assertTrue(writer.awaitIdle(5_000));
        sink.commit(2, bytes("two"));
        assertTrue(writer.awaitIdle(5_000));
        poster.runAll();
        assertEquals(Arrays.asList("failed 1 STORAGE_FULL", "committed 2"), heard.events);
    }

    @Test
    void storageFullIsReadFromTheError() {
        assertEquals(SaveProblem.STORAGE_FULL, SaveWriter.problemOf(new IOException("write failed: ENOSPC")));
        assertEquals(SaveProblem.STORAGE_FULL, SaveWriter.problemOf(new IOException("There is not enough space on the disk")));
        assertEquals(SaveProblem.IO, SaveWriter.problemOf(new IOException("Permission denied")));
        assertEquals(SaveProblem.IO, SaveWriter.problemOf(new IOException()));
    }

    /** A surprise inside a write is reported as a failure, and the writer's thread lives on. */
    @Test
    void aSurpriseInAWriteIsReported_andTheWriterLivesOn() {
        AtomicReference<String> failNext = new AtomicReference<>("surprise");
        SaveWriter writer = SaveWriter.open(folder.key(), surpriseFirst(failNext), poster);
        SaveSink sink = writer.sinkFor(heard);
        sink.commit(1, bytes("one"));
        assertTrue(writer.awaitIdle(5_000));
        sink.commit(2, bytes("two"));
        assertTrue(writer.awaitIdle(5_000));
        poster.runAll();
        assertEquals(Arrays.asList("failed 1 IO", "committed 2"), heard.events);
    }

    /** LLD §3.3: commits queued behind a slow write coalesce, and "committed up to n" covers them all. */
    @Test
    void commitsQueuedBehindASlowWrite_coalesce() throws Exception {
        SlowDisk disk = new SlowDisk(new FileSaveDisk(folder, TestDisks.REPLACE));
        SaveWriter writer = SaveWriter.open(folder.key(), disk, poster);
        SaveSink sink = writer.sinkFor(heard);
        sink.commit(1, bytes("one"));
        assertTrue(disk.started.await(5, TimeUnit.SECONDS));
        sink.commit(2, bytes("two"));
        sink.commit(3, bytes("three"));
        sink.commit(4, bytes("four"));
        disk.release.countDown();
        assertTrue(writer.awaitIdle(5_000));
        poster.runAll();
        assertEquals(2, disk.written.size(), "two writes: the first, and the newest of the three behind it");
        assertArrayEquals(bytes("four"), disk.written.get(1));
        assertEquals(Arrays.asList("committed 1", "committed 4"), heard.events);
        assertArrayEquals(bytes("four"), TestDisks.read(folder.game()));
    }

    /** TD-38: pause() waits at most its limit; a new game waits for the writer, then loads what it wrote. */
    @Test
    void awaitIdleWaitsForTheWrite_andStopsAtItsLimit() throws Exception {
        SlowDisk disk = new SlowDisk(new FileSaveDisk(folder, TestDisks.REPLACE));
        SaveWriter writer = SaveWriter.open(folder.key(), disk, poster);
        writer.sinkFor(heard).commit(1, bytes("pending"));
        assertTrue(disk.started.await(5, TimeUnit.SECONDS));
        long start = System.nanoTime();
        assertFalse(writer.awaitIdle(200), "still writing");
        assertTrue((System.nanoTime() - start) / 1_000_000L >= 190, "it waited its limit");
        AtomicReference<byte[]> loaded = new AtomicReference<>();
        Thread newGame = new Thread(() -> {
            if (writer.awaitIdle(5_000)) {
                loaded.set(readQuietly(folder.game()));
            }
        });
        newGame.start();
        disk.release.countDown();
        newGame.join(5_000);
        assertArrayEquals(bytes("pending"), loaded.get());
    }

    @Test
    void eachGameHearsOnlyItsOwnCommits() {
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE), poster);
        Heard old = new Heard();
        Heard rebuilt = new Heard();
        writer.sinkFor(old).commit(7, bytes("old game"));
        assertTrue(writer.awaitIdle(5_000));
        writer.sinkFor(rebuilt).commit(1, bytes("new game"));
        assertTrue(writer.awaitIdle(5_000));
        poster.runAll();
        assertEquals(Arrays.asList("committed 7"), old.events);
        assertEquals(Arrays.asList("committed 1"), rebuilt.events);
    }

    /** LC-1: one writer per folder. A second one refuses to start. */
    @Test
    void aSecondWriterOnTheSameFolder_refusesToStart() {
        SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE), poster);
        assertThrows(IllegalStateException.class,
                () -> SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE), poster));
    }

    @Test
    void theSharedWriterIsOnePerProcess() {
        SaveWriter first = SaveWriter.shared(dir, TestDisks.REPLACE, poster);
        assertSame(first, SaveWriter.shared(new File(dir, "elsewhere"), TestDisks.REPLACE, poster));
    }

    /** SV-4: a temp file left by a kill is overwritten by the next commit, and never loaded. */
    @Test
    void aLeftoverTempFile_isOverwritten_neverLoaded() throws IOException {
        assertTrue(folder.temp().getParentFile().mkdirs());
        Files.write(folder.temp().toPath(), bytes("half a save from before a kill"));
        assertFalse(new FileSaveFiles(folder).exists(SaveFiles.Slot.GAME));
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE), poster);
        writer.sinkFor(heard).commit(1, bytes("whole"));
        assertTrue(writer.awaitIdle(5_000));
        assertArrayEquals(bytes("whole"), TestDisks.read(folder.game()));
        assertFalse(folder.temp().exists());
    }

    private SaveDisk failingFirst(AtomicReference<String> failNext) {
        SaveDisk real = new FileSaveDisk(folder, TestDisks.REPLACE);
        return new SaveDisk() {
            @Override
            public void writeTemp(byte[] document) throws IOException {
                String failure = failNext.getAndSet(null);
                if (failure != null) {
                    throw new IOException(failure);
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
    }

    private SaveDisk surpriseFirst(AtomicReference<String> failNext) {
        SaveDisk real = new FileSaveDisk(folder, TestDisks.REPLACE);
        return new SaveDisk() {
            @Override
            public void writeTemp(byte[] document) throws IOException {
                String failure = failNext.getAndSet(null);
                if (failure != null) {
                    throw new IllegalStateException(failure);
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
    }

    private static byte[] readQuietly(File file) {
        try {
            return TestDisks.read(file);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
