package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.Heard;
import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.QueuePoster;
import io.github.rameshkumark24.bazaarboss.core.persist.TestDisks.SlowDisk;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Start over on real files (PRD F17; EDGE-CASES LC-4): all of it goes, whatever was still queued, and nothing returns. */
class StartOverWipeTest {

    @TempDir
    File dir;

    private SaveFolder folder;
    private File crash;
    private final QueuePoster renderThread = new QueuePoster();
    private final List<String> heard = new ArrayList<>();
    private final SaveWriter.WipeListener listener = new SaveWriter.WipeListener() {
        @Override
        public void wiped() {
            heard.add("wiped");
        }

        @Override
        public void wipeFailed(Exception why) {
            heard.add("failed: " + why.getMessage());
        }
    };

    @BeforeEach
    void aPhone() {
        folder = new SaveFolder(dir);
        crash = new File(dir, "crash");
    }

    /** LC-4, with a slow writer: one commit under way, another waiting, and the old game sends a third after it. */
    @Test
    void aCommitUnderWay_oneWaiting_andOneSentLater_noneComesBack() throws Exception {
        write(new File(crash, "crash-1.txt"), "a note");
        SlowDisk slow = new SlowDisk(new FileSaveDisk(folder, TestDisks.REPLACE));
        SaveWriter writer = SaveWriter.open(folder.key(), slow, renderThread);
        Heard oldGame = new Heard();
        SaveSink old = writer.sinkFor(oldGame);
        old.commit(1, Saves.stall());
        assertTrue(slow.started.await(5, TimeUnit.SECONDS), "the first is being written");
        old.commit(2, Saves.haggle());

        wipe(writer);
        old.commit(3, Saves.haggle());
        slow.release.countDown();
        assertTrue(writer.awaitIdle(5_000));
        renderThread.runAll();

        assertEquals(1, slow.written.size(), "only the write already under way reached the disk");
        assertEquals(Arrays.asList("committed 1"), oldGame.events);
        assertEquals(Collections.singletonList("wiped"), heard);
        assertEquals(Collections.emptyList(), Arrays.asList(dir.list()), "neither the save nor the note");
    }

    /** The next game's own commits land as ever, its backups too; the old game's still don't. */
    @Test
    void theGameAfterIt_savesAsEver() throws IOException {
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE), renderThread);
        SaveSink old = writer.sinkFor(new Heard());
        old.commit(9, Saves.haggle());
        wipe(writer);
        Heard newGame = new Heard();
        writer.sinkFor(newGame).commit(1, Saves.firstHaggle());
        old.commit(10, Saves.haggle());
        assertTrue(writer.awaitIdle(5_000));
        renderThread.runAll();
        assertEquals(Arrays.asList("committed 1"), newGame.events);
        assertArrayEquals(Saves.firstHaggle(), TestDisks.read(folder.game()));
    }

    /** The settings go last, once every file has. */
    @Test
    void theSettingsGoLast_andStayWhenAFileDoes() {
        write(folder.game(), "a save");
        write(new File(crash, "crash-1.txt"), "a note");
        List<String> last = new ArrayList<>();
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE,
                file -> !file.getName().equals("crash-1.txt") && file.delete()), renderThread);
        writer.wipe(Collections.singletonList(crash), () -> last.add("settings"), listener, renderThread);
        assertTrue(writer.awaitIdle(5_000));
        renderThread.runAll();
        assertEquals(Collections.singletonList("failed: couldn't delete crash-1.txt"), heard);
        assertTrue(last.isEmpty());
        assertTrue(folder.game().isFile(), "the game carries on from its save");
    }

    /**
     * The phone dies after each delete in turn: the next launch has the old game, whole and its own save's, or no game
     * at all. Never a backup's, which would undo Start over with an older day.
     */
    @Test
    void killedAfterEachDelete_theOldGameIsWholeOrGone() throws Exception {
        int deletes = aWipeKilledAfter(Integer.MAX_VALUE);
        assertNull(loaded(), "with nothing in the way, all of it goes");
        assertTrue(deletes > 8, "deletes: " + deletes);
        boolean gone = false;
        for (int n = 0; n < deletes; n++) {
            aWipeKilledAfter(n);
            LoadOutcome.Kind kind = loaded();
            assertTrue(kind == null || kind == LoadOutcome.Kind.LOADED, "killed after " + n + ": " + kind);
            assertFalse(gone && kind != null, "gone, it stays gone");
            gone = kind == null;
        }
    }

    /** Every kind of file a phone can hold, then a wipe whose process dies after this many deletes. */
    private int aWipeKilledAfter(int kill) throws Exception {
        File phone = new File(dir, "phone-" + kill);
        folder = new SaveFolder(phone);
        crash = new File(phone, "crash");
        Files.createDirectories(folder.whole().toPath());
        Files.write(folder.game().toPath(), Saves.haggle());
        Files.write(new File(folder.whole(), "bak1.json").toPath(), Saves.stall());
        Files.write(new File(folder.whole(), "bak2.json").toPath(), Saves.firstHaggle());
        write(folder.temp(), "half a commit");
        write(folder.loadingMarker(), "game");
        write(new File(folder.broken(), "game.json"), "damaged");
        write(new File(crash, "crash-1.txt"), "a note");
        int[] deleted = {0};
        CountDownLatch died = new CountDownLatch(1);
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, TestDisks.REPLACE, file -> {
            if (deleted[0] == kill) {
                died.countDown();
                throw new Killed();
            }
            deleted[0]++;
            return file.delete();
        }), renderThread);
        writer.wipe(Collections.singletonList(crash), () -> { }, listener, renderThread);
        assertTrue(kill == Integer.MAX_VALUE ? writer.awaitIdle(5_000) : died.await(5, TimeUnit.SECONDS));
        return deleted[0];
    }

    /** What the next launch makes of this phone: null for a first launch. */
    private LoadOutcome.Kind loaded() {
        LoadOutcome.Kind kind = new SaveLoader().load(new FileSaveFiles(folder), Content.pack(), 1).kind();
        return kind == LoadOutcome.Kind.FIRST_LAUNCH ? null : kind;
    }

    private void wipe(SaveWriter writer) {
        writer.wipe(Collections.singletonList(crash), () -> { }, listener, renderThread);
    }

    private static void write(File file, String text) {
        try {
            Files.createDirectories(file.getParentFile().toPath());
            Files.write(file.toPath(), text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** The process dying: an Error, so the writer's catch can't swallow it. */
    private static final class Killed extends Error {
        private static final long serialVersionUID = 1L;
    }
}
