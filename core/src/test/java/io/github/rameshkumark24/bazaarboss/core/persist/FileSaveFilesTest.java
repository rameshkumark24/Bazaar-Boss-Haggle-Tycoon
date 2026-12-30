package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Reading the save for logic's loader, moving an unreadable one aside, and the loading marker (TRD §4.10). */
class FileSaveFilesTest {

    @TempDir
    File dir;

    private SaveFolder folder;
    private FileSaveFiles files;

    @BeforeEach
    void setUp() {
        folder = new SaveFolder(dir);
        files = new FileSaveFiles(folder);
    }

    @Test
    void itReadsWhatsThere_andKnowsWhatIsnt() throws IOException {
        assertFalse(files.exists(SaveFiles.Slot.GAME));
        assertTrue(folder.game().getParentFile().mkdirs());
        Files.write(folder.game().toPath(), "a save".getBytes(StandardCharsets.UTF_8));
        assertTrue(files.exists(SaveFiles.Slot.GAME));
        assertFalse(files.exists(SaveFiles.Slot.BAK1));
        assertArrayEquals("a save".getBytes(StandardCharsets.UTF_8), files.read(SaveFiles.Slot.GAME));
    }

    @Test
    void aFileFarTooBigForASave_isRefused_notReadIntoMemory() throws IOException {
        assertTrue(folder.game().getParentFile().mkdirs());
        try (RandomAccessFile huge = new RandomAccessFile(folder.game(), "rw")) {
            huge.setLength(FileSaveFiles.MAX_BYTES + 1);
        }
        assertThrows(IOException.class, () -> files.read(SaveFiles.Slot.GAME));
    }

    @Test
    void anUnreadableSaveMovesIntoBroken_withoutReplacingAnEarlierOne() throws IOException {
        assertTrue(folder.game().getParentFile().mkdirs());
        Files.write(folder.game().toPath(), "first".getBytes(StandardCharsets.UTF_8));
        files.moveToBroken(SaveFiles.Slot.GAME);
        Files.write(folder.game().toPath(), "second".getBytes(StandardCharsets.UTF_8));
        files.moveToBroken(SaveFiles.Slot.GAME);
        assertFalse(files.exists(SaveFiles.Slot.GAME));
        assertArrayEquals("first".getBytes(StandardCharsets.UTF_8),
                Files.readAllBytes(new File(folder.broken(), "game.json").toPath()));
        assertArrayEquals("second".getBytes(StandardCharsets.UTF_8),
                Files.readAllBytes(new File(folder.broken(), "game.json.2").toPath()));
    }

    /** SV-6: the marker names the file a load began, and the game clears it after its first frame. */
    @Test
    void theLoadingMarker_namesTheFileBeingLoaded_untilCleared() throws IOException {
        assertNull(files.interruptedLoad(), "no marker: the last launch finished loading");
        for (String text : new String[] {"game", "game-again", "bak1", "bak2"}) {
            files.beginLoad(SaveFiles.LoadingMarker.read(text));
            assertEquals(text, new FileSaveFiles(folder).interruptedLoad().text(), "the next launch reads it");
        }
        files.endLoad();
        assertNull(new FileSaveFiles(folder).interruptedLoad());
        assertFalse(folder.loadingMarker().exists());
        files.endLoad();
    }

    /** A marker cut short by the crash it records: a launch died loading something, so the save is given up. */
    @Test
    void aMarkerThatCantBeRead_givesUpOnTheSave() throws IOException {
        assertTrue(folder.game().getParentFile().mkdirs());
        Files.write(folder.loadingMarker().toPath(), "ba".getBytes(StandardCharsets.UTF_8));
        assertEquals("game-again", files.interruptedLoad().text());
        Files.write(folder.loadingMarker().toPath(), new byte[0]);
        assertEquals("game-again", files.interruptedLoad().text());
    }

    @Test
    void aFilesLastWrite_isWhatTheCardShows() throws IOException {
        assertTrue(folder.game().getParentFile().mkdirs());
        Files.write(folder.slot(SaveFiles.Slot.BAK1).toPath(), "a backup".getBytes(StandardCharsets.UTF_8));
        assertTrue(folder.slot(SaveFiles.Slot.BAK1).setLastModified(1_797_000_000_000L));
        assertEquals(1_797_000_000_000L, files.writtenAtMs(SaveFiles.Slot.BAK1));
    }
}
