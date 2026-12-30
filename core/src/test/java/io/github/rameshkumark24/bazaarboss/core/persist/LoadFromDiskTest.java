package io.github.rameshkumark24.bazaarboss.core.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles.Slot;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A launch's load through real files (TRD §4.10; LLD §7.3; Phase 13's DONE WHEN 2): a damaged save, all three
 * damaged, a newer {@code writtenBy}, the loading marker, and a marker a full disk won't take. Two real saves
 * from the game: a new game's first commit, and the one after a deal.
 */
class LoadFromDiskTest {

    @TempDir
    File dir;

    private SaveFolder folder;
    private byte[] newGame;
    private byte[] afterADeal;

    @BeforeEach
    void setUp() throws IOException {
        folder = new SaveFolder(dir);
        folder.make();
        List<byte[]> commits = new ArrayList<>();
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> commits.add(document), 42, 1);
        assertTrue(game.haggle().accept(game.turn()).isOk());
        newGame = commits.get(0);
        afterADeal = commits.get(1);
    }

    @Test
    void aDamagedSave_restoresBak1_andTheDamagedSaveIsKeptInBroken() throws IOException {
        put(Slot.GAME, damaged(afterADeal));
        put(Slot.BAK1, newGame);
        LoadOutcome outcome = load(new FileSaveFiles(folder), 1);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, outcome.kind(), outcome.toString());
        assertEquals(Slot.BAK1, outcome.restoredFrom());
        assertEquals(folder.slot(Slot.BAK1).lastModified(), outcome.backupWrittenAtMs());
        assertFalse(folder.game().exists());
        assertArrayEquals(damaged(afterADeal), Files.readAllBytes(new File(folder.broken(), "game.json").toPath()));
        assertArrayEquals(newGame, Files.readAllBytes(folder.slot(Slot.BAK1).toPath()), "bak1 is left as it was");
    }

    @Test
    void allThreeDamaged_goToBroken_andANewGameStarts() throws IOException {
        put(Slot.GAME, damaged(afterADeal));
        put(Slot.BAK1, damaged(newGame));
        put(Slot.BAK2, damaged(newGame));
        LoadOutcome outcome = load(new FileSaveFiles(folder), 1);
        assertEquals(LoadOutcome.Kind.UNREADABLE, outcome.kind());
        for (Slot slot : Slot.values()) {
            assertFalse(folder.slot(slot).exists(), slot + " left in place");
            assertTrue(new File(folder.broken(), folder.slot(slot).getName()).isFile(), slot + " not kept in broken/");
        }
    }

    /** F15 AC7, SV-7: a save from a newer build is never touched, so every file hashes the same after. */
    @Test
    void aNewerWrittenBy_blocks_andEveryFileHashesTheSameAfter() throws Exception {
        put(Slot.GAME, afterADeal);
        put(Slot.BAK1, newGame);
        put(Slot.BAK2, damaged(newGame));
        Map<String, String> before = hashes();
        LoadOutcome outcome = load(new FileSaveFiles(folder), 0);
        assertEquals(LoadOutcome.Kind.NEWER_SAVE, outcome.kind());
        assertEquals(before, hashes());
    }

    /** SV-6, K36: one death may be only a kill, so the save is tried again, and its marker says so. */
    @Test
    void theMarker_firstGivesTheSaveAnotherTry() throws IOException {
        put(Slot.GAME, afterADeal);
        put(Slot.BAK1, newGame);
        Files.write(folder.loadingMarker().toPath(), "game".getBytes(StandardCharsets.UTF_8));
        LoadOutcome outcome = load(new FileSaveFiles(folder), 1);
        assertEquals(LoadOutcome.Kind.LOADED, outcome.kind(), outcome.toString());
        assertEquals("game-again", marker());
        assertFalse(folder.broken().exists());
    }

    /** SV-6: the save ended the last two launches, so this one loads bak1, and the save is kept aside. */
    @Test
    void theMarker_thenStartsFromBak1() throws IOException {
        put(Slot.GAME, afterADeal);
        put(Slot.BAK1, newGame);
        Files.write(folder.loadingMarker().toPath(), "game-again".getBytes(StandardCharsets.UTF_8));
        LoadOutcome outcome = load(new FileSaveFiles(folder), 1);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, outcome.kind(), outcome.toString());
        assertEquals(Slot.BAK1, outcome.restoredFrom());
        assertTrue(new File(folder.broken(), "game.json").isFile());
        assertEquals("bak1", marker(), "the marker now names the file this launch is loading");
    }

    private String marker() throws IOException {
        return new String(Files.readAllBytes(folder.loadingMarker().toPath()), StandardCharsets.UTF_8);
    }

    /** A full disk refuses the marker; the load goes on, and only SV-6's guard is lost for this launch. */
    @Test
    void aMarkerTheDiskWontTake_doesntStopTheLoad() throws IOException {
        put(Slot.GAME, afterADeal);
        LoadOutcome outcome = load(new FaultySaveFiles(folder).failMarkerWrites("ENOSPC (No space left on device)"),
                1);
        assertEquals(LoadOutcome.Kind.LOADED, outcome.kind(), outcome.toString());
    }

    /** A damaged file that won't move aside still lets the backup load; the next commit replaces it. */
    @Test
    void aFileThatWontMoveAside_stillLetsTheBackupLoad() throws IOException {
        put(Slot.GAME, damaged(afterADeal));
        put(Slot.BAK1, newGame);
        LoadOutcome outcome = load(new FaultySaveFiles(folder).failMoves(), 1);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, outcome.kind(), outcome.toString());
        assertTrue(outcome.problem().contains("couldn't move game"), outcome.problem());
    }

    private static LoadOutcome load(SaveFiles files, int versionCode) {
        return new SaveLoader().load(files, Content.pack(), versionCode);
    }

    private void put(Slot slot, byte[] bytes) throws IOException {
        Files.write(folder.slot(slot).toPath(), bytes);
    }

    private static byte[] damaged(byte[] document) {
        byte[] copy = document.clone();
        copy[copy.length - 2] ^= 0x01;
        return copy;
    }

    /** Every save file's SHA-256, by name: the marker isn't a save file. */
    private Map<String, String> hashes() throws IOException, NoSuchAlgorithmException {
        Map<String, String> hashes = new TreeMap<>();
        for (Slot slot : Slot.values()) {
            File file = folder.slot(slot);
            if (file.exists()) {
                byte[] digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file.toPath()));
                StringBuilder hex = new StringBuilder();
                for (byte b : digest) {
                    hex.append(Integer.toHexString((b & 0xff) | 0x100).substring(1));
                }
                hashes.put(file.getName(), hex.toString());
            }
        }
        return hashes;
    }
}
