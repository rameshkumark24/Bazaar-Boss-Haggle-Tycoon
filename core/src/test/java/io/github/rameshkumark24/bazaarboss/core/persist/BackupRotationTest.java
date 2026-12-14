package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The backups (TRD §4.10, checkpoints; SV-8): {@code bak2 ← bak1}, then {@code bak1 ← game}, each through a temp
 * file and a rename. At load, only when the save differs from {@code bak1}. On the writer's thread, in order with
 * the commits around it. Never deleting a backup to make room.
 */
class BackupRotationTest {

    @TempDir
    File dir;

    private SaveFolder folder;

    @BeforeEach
    void setUp() throws IOException {
        folder = new SaveFolder(dir);
        folder.make();
    }

    @Test
    void aRotation_movesTheSaveIntoBak1_andBak1IntoBak2() throws IOException {
        write(folder.game(), "day 2");
        write(bak1(), "day 1");
        assertTrue(disk().rotateBackups(false));
        assertEquals("day 2", read(bak1()));
        assertEquals("day 1", read(bak2()));
        assertEquals("day 2", read(folder.game()), "the save itself stays");
        assertNoTempsLeft();
    }

    @Test
    void theFirstRotation_hasNoBak1ToMoveOn() throws IOException {
        write(folder.game(), "day 1");
        assertTrue(disk().rotateBackups(false));
        assertEquals("day 1", read(bak1()));
        assertFalse(bak2().exists());
    }

    /** SV-8: two launches without play would make all three copies one; the second leaves them be. */
    @Test
    void atLoad_aSaveTheSameAsBak1_leavesTheBackupsAlone() throws IOException {
        write(folder.game(), "day 2");
        write(bak1(), "day 1");
        write(bak2(), "day 0");
        assertTrue(disk().rotateBackups(true), "the first launch: the save differs from bak1");
        assertFalse(disk().rotateBackups(true), "the second launch, no play between");
        assertEquals("day 2", read(bak1()));
        assertEquals("day 1", read(bak2()), "bak2 still holds the older day");
    }

    @Test
    void noSave_nothingToRotate() throws IOException {
        write(bak1(), "day 1");
        assertFalse(disk().rotateBackups(false));
        assertEquals("day 1", read(bak1()));
    }

    /** A copy that can't be put in place leaves the backups as they were, and its temp file gone. */
    @Test
    void aCopyThatFails_leavesTheOlderBackups_andNoTemp() throws IOException {
        write(folder.game(), "day 2");
        write(bak1(), "day 1");
        write(bak2(), "day 0");
        FileSaveDisk refusing = new FileSaveDisk(folder, (from, to) -> false);
        try {
            refusing.rotateBackups(false);
            throw new AssertionError("a refused replace must fail the rotation");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("bak2"), expected.getMessage());
        }
        assertEquals("day 1", read(bak1()));
        assertEquals("day 0", read(bak2()));
        assertNoTempsLeft();
    }

    /**
     * The writer keeps the order things were asked in: a commit queued before the rotation is written first, so
     * the rotation backs it up; one queued after it waits, and isn't merged into the one before.
     */
    @Test
    void throughTheWriter_aRotationTakesItsPlaceBetweenCommits() throws Exception {
        SlowDisk slow = new SlowDisk(new FileSaveDisk(folder, TestDisks.REPLACE));
        QueuePoster renderThread = new QueuePoster();
        SaveWriter writer = SaveWriter.open(folder.key(), slow, renderThread);
        Heard heard = new Heard();
        SaveSink sink = writer.sinkFor(heard);
        List<String> rotations = new ArrayList<>();

        sink.commit(1, bytes("first"));
        assertTrue(slow.started.await(5, TimeUnit.SECONDS), "the first commit is being written");
        writer.rotateBackups(false, listener(rotations), renderThread);
        sink.commit(2, bytes("second"));
        slow.release.countDown();
        assertTrue(writer.awaitIdle(5_000));
        renderThread.runAll();

        assertEquals("first", read(bak1()), "the rotation backed up the commit queued before it");
        assertEquals("second", read(folder.game()));
        assertEquals(Arrays.asList("committed 1", "committed 2"), heard.events);
        assertEquals(Arrays.asList("rotated"), rotations);
    }

    @Test
    void throughTheWriter_aRotationThatFails_isReported() throws Exception {
        write(folder.game(), "day 2");
        QueuePoster renderThread = new QueuePoster();
        SaveWriter writer = SaveWriter.open(folder.key(), new FileSaveDisk(folder, (from, to) -> false),
                renderThread);
        List<String> rotations = new ArrayList<>();
        writer.rotateBackups(false, listener(rotations), renderThread);
        assertTrue(writer.awaitIdle(5_000));
        renderThread.runAll();
        assertEquals(Arrays.asList("failed IO"), rotations);
    }

    private static SaveWriter.RotationListener listener(List<String> heard) {
        return new SaveWriter.RotationListener() {
            @Override
            public void rotated(boolean changed) {
                heard.add(changed ? "rotated" : "unchanged");
            }

            @Override
            public void rotationFailed(SaveProblem problem) {
                heard.add("failed " + problem);
            }
        };
    }

    private FileSaveDisk disk() {
        return new FileSaveDisk(folder, TestDisks.REPLACE);
    }

    private File bak1() {
        return folder.slot(SaveFiles.Slot.BAK1);
    }

    private File bak2() {
        return folder.slot(SaveFiles.Slot.BAK2);
    }

    private void assertNoTempsLeft() {
        String[] names = folder.game().getParentFile().list();
        for (String name : names) {
            assertFalse(name.startsWith("bak") && name.endsWith(".tmp"), "a temp file left behind: " + name);
        }
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static void write(File file, String text) throws IOException {
        Files.write(file.toPath(), bytes(text));
    }

    private static String read(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    @Test
    void theWritersOwnTempIsNeverABackupsTemp() {
        assertArrayEquals(new String[] {"game.json.tmp", "bak1.json.tmp", "bak2.json.tmp"}, new String[] {
            folder.temp().getName(), FileSaveDisk.tempFor(bak1()).getName(), FileSaveDisk.tempFor(bak2()).getName()});
    }
}
