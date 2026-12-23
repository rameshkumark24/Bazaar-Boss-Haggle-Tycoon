package io.github.rameshkumark24.bazaarboss.core.share;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.utils.GdxNativesLoader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The cards in {@code cache/share/} (TRD §4.7; HO-4), on a real disk. */
class ShareFilesTest {

    private static final long NOW = 1_795_000_000_000L;

    @TempDir
    File cache;

    private Pixmap card;
    private ShareFiles files;

    @BeforeEach
    void aCard() {
        GdxNativesLoader.load();
        card = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        files = new ShareFiles(cache);
    }

    @AfterEach
    void disposeIt() {
        card.dispose();
    }

    /** HO-4: an app may still be reading the first while the second is written. */
    @Test
    void twoShares_makeTwoFiles_andTheFirstIsUntouched() throws IOException {
        File first = files.write(card, NOW);
        byte[] before = Files.readAllBytes(first.toPath());
        card.setColor(0xE06C44FF);
        card.fill();
        File second = files.write(card, NOW);

        assertNotEquals(first, second);
        assertEquals(new File(cache, "share"), first.getParentFile());
        assertEquals(new File(cache, "share"), second.getParentFile());
        assertArrayEquals(before, Files.readAllBytes(first.toPath()));
        assertEquals(2, shared().length);
    }

    /** Even once its card is gone: an app that remembers a picture by its address would show the old one. */
    @Test
    void aName_isNeverUsedAgain() throws IOException {
        File first = files.write(card, NOW);
        assertTrue(first.setLastModified(NOW));
        long later = NOW + 2 * ShareFiles.KEPT_MS;
        files.deleteOld(later);
        assertFalse(first.exists());
        assertNotEquals(first, files.write(card, later));
    }

    /** The clock went back between two shares, or both landed in one millisecond. */
    @Test
    void aClockThatWentBack_stillGivesANewName() throws IOException {
        File first = files.write(card, NOW);
        File sameMoment = files.write(card, NOW);
        File before = new ShareFiles(cache).write(card, NOW - 5_000);
        assertEquals(3, shared().length);
        assertNotEquals(first, sameMoment);
        assertNotEquals(sameMoment, before);
    }

    @Test
    void aLaunch_deletesTheCardsOverAnHourOld_andOnlyThose() throws IOException {
        File old = dated(files.write(card, NOW), NOW - ShareFiles.KEPT_MS - 1_000);
        File recent = dated(files.write(card, NOW), NOW - ShareFiles.KEPT_MS + 1_000);
        File ahead = dated(files.write(card, NOW), NOW + ShareFiles.KEPT_MS + 1_000);

        files.deleteOld(NOW);

        assertFalse(old.exists(), "over an hour old");
        assertTrue(recent.exists(), "another app may still be reading it");
        assertFalse(ahead.exists(), "from a clock that was fast: it would never grow old");
    }

    @Test
    void aFirstLaunch_hasNothingToDelete() {
        files.deleteOld(NOW);
        assertFalse(new File(cache, "share").exists());
    }

    /** Something in the way, as a full phone would be: it says so, and the next share can still work. */
    @Test
    void aWriteThatFails_saysSo_andLeavesNoFile() throws IOException {
        File inTheWay = new File(cache, "share");
        assertTrue(inTheWay.createNewFile());
        assertThrows(IOException.class, () -> files.write(card, NOW));

        assertTrue(inTheWay.delete());
        assertTrue(files.write(card, NOW).isFile());
        assertEquals(1, shared().length);
    }

    private static File dated(File file, long ms) {
        assertTrue(file.setLastModified(ms));
        return file;
    }

    private File[] shared() {
        return new File(cache, "share").listFiles();
    }
}
