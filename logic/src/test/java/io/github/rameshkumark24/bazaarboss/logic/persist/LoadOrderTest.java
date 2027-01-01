package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles.Slot;
import io.github.rameshkumark24.bazaarboss.logic.testing.MemorySaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

/**
 * The load in order (TRD §4.10): the save, then bak1, then bak2. A newer one at any step blocks with nothing
 * moved (SV-7); a file that fails is set aside in broken/ only once a later one loads, or all have failed; a
 * launch that died while loading tries the save once more, then starts from the next file (SV-6, K36). Two saves told
 * apart by cash: the poor one holds ₹70, the rich save ₹2,220.
 */
class LoadOrderTest {

    private static final long BAK_TIME = 1_797_000_000_000L;

    @Test
    void nothingAtAll_isAFirstLaunch() {
        MemorySaveFiles files = new MemorySaveFiles();
        assertEquals(LoadOutcome.Kind.FIRST_LAUNCH, load(files).kind());
        assertEquals(Collections.emptyList(), files.began(), "nothing to load, so no marker");
    }

    @Test
    void aGoodSave_loads_andTheMarkerNamesIt() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, poor()).put(Slot.BAK1, rich());
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.LOADED, outcome.kind());
        assertEquals(70, outcome.state().player().cash());
        assertEquals(Arrays.asList("game"), files.began());
        assertEquals(Collections.emptyList(), files.broken());
    }

    @Test
    void aDamagedSave_restoresBak1_withItsTime_andTheDamagedOneIsKept() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, damaged(poor())).put(Slot.BAK1, rich())
                .writtenAt(Slot.BAK1, BAK_TIME);
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, outcome.kind(), outcome.toString());
        assertEquals(Saves.pack().tuning().startingCash() - 535, outcome.state().player().cash());
        assertEquals(Slot.BAK1, outcome.restoredFrom());
        assertEquals(BAK_TIME, outcome.backupWrittenAtMs());
        assertEquals(Arrays.asList("game", "bak1"), files.began());
        assertEquals(Arrays.asList(Slot.GAME), files.broken(), "kept in broken/ for a report");
        assertTrue(outcome.problem().contains("game"), outcome.problem());
    }

    @Test
    void aDamagedSaveAndBak1_restoreBak2() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, damaged(poor())).put(Slot.BAK1, damaged(rich()))
                .put(Slot.BAK2, poor());
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, outcome.kind(), outcome.toString());
        assertEquals(Slot.BAK2, outcome.restoredFrom());
        assertEquals(Arrays.asList(Slot.GAME, Slot.BAK1), files.broken());
    }

    @Test
    void aMissingSave_withABackup_restoresTheBackup() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.BAK1, rich());
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, outcome.kind(), outcome.toString());
        assertEquals(Slot.BAK1, outcome.restoredFrom());
    }

    @Test
    void allThreeDamaged_isUnreadable_andAllGoToBroken() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, damaged(poor())).put(Slot.BAK1, damaged(rich()))
                .put(Slot.BAK2, damaged(poor()));
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.UNREADABLE, outcome.kind());
        assertEquals(Arrays.asList(Slot.GAME, Slot.BAK1, Slot.BAK2), files.broken());
        for (String name : new String[] {"game", "bak1", "bak2"}) {
            assertTrue(outcome.problem().contains(name), outcome.problem());
        }
    }

    @Test
    void aNewerSave_blocks_withNothingMovedOrChanged() throws IOException {
        byte[] newer = rich();
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, newer).put(Slot.BAK1, poor());
        LoadOutcome outcome = new SaveLoader().load(files, Saves.pack(), 0);
        assertEquals(LoadOutcome.Kind.NEWER_SAVE, outcome.kind());
        assertArrayEquals(newer, files.bytes(Slot.GAME));
        assertEquals(Collections.emptyList(), files.broken());
    }

    /** TRD §4.10 step 4: a newer backup met after a damaged save blocks too, and the damaged save stays put. */
    @Test
    void aNewerBackupAfterADamagedSave_blocks_withNothingMoved() throws IOException {
        byte[] damaged = damaged(poor());
        String newerJson = Saves.json(rich()).replace("\"formatVersion\":" + SaveFormat.CURRENT,
                "\"formatVersion\":" + (SaveFormat.CURRENT + 1));
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, damaged).put(Slot.BAK1, Saves.withJson(newerJson))
                .put(Slot.BAK2, poor());
        assertEquals(LoadOutcome.Kind.NEWER_SAVE, load(files).kind());
        assertArrayEquals(damaged, files.bytes(Slot.GAME));
        assertEquals(Collections.emptyList(), files.broken());
    }

    /** K36: a kill while loading looks like a crash, and a good save must not be lost for one. */
    @Test
    void aLaunchThatDiedLoadingTheSave_triesItAgain() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, poor()).put(Slot.BAK1, rich()).diedLoading("game");
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.LOADED, outcome.kind(), outcome.toString());
        assertEquals(70, outcome.state().player().cash());
        assertEquals(Arrays.asList("game-again"), files.began());
        assertEquals(Collections.emptyList(), files.broken());
    }

    /** SV-6: the second launch in a row died loading it, so this one starts from bak1, and the save is kept aside. */
    @Test
    void twoLaunchesThatDiedLoadingTheSave_startFromBak1() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, poor()).put(Slot.BAK1, rich())
                .diedLoading("game-again");
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, outcome.kind(), outcome.toString());
        assertEquals(Slot.BAK1, outcome.restoredFrom());
        assertEquals(Arrays.asList("bak1"), files.began(), "the save that ended two launches isn't tried");
        assertEquals(Arrays.asList(Slot.GAME), files.broken());
        assertTrue(outcome.problem().contains("died while loading"), outcome.problem());
    }

    @Test
    void aLaunchThatDiedLoadingBak1_startsFromBak2() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.BAK1, rich()).put(Slot.BAK2, poor())
                .diedLoading("bak1");
        LoadOutcome outcome = load(files);
        assertEquals(Slot.BAK2, outcome.restoredFrom());
        assertEquals(Arrays.asList(Slot.BAK1), files.broken());
    }

    @Test
    void aLaunchThatDiedLoadingBak2_hasNothingLeft() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, poor()).put(Slot.BAK1, rich())
                .put(Slot.BAK2, poor())
                .diedLoading("bak2");
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.UNREADABLE, outcome.kind());
        assertEquals(Arrays.asList(Slot.GAME, Slot.BAK1, Slot.BAK2), files.broken());
    }

    /** The worst case, every load a crash and bak1 the same save: bak2 opens on the fourth launch, never later. */
    @Test
    void aSaveThatAlwaysCrashes_reachesBak2OnTheFourthLaunch() throws IOException {
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, poor()).put(Slot.BAK1, poor())
                .put(Slot.BAK2, rich());
        for (int launch = 1; launch <= 4; launch++) {
            // Each launch dies after its load: the marker it wrote is what the next one finds.
            load(files);
        }
        assertEquals(Arrays.asList("game", "game-again", "bak1", "bak2"), files.began());
    }

    /** A backup that needed a repair is still a restored backup: the card is what the player must see. */
    @Test
    void aBackupThatNeedsARepair_isRestored_repaired() throws IOException {
        String json = Saves.json(poor()).replace("\"reservedByVisit\":60", "\"reservedByVisit\":null");
        MemorySaveFiles files = new MemorySaveFiles().put(Slot.GAME, damaged(rich()))
                .put(Slot.BAK1, Saves.withJson(json));
        LoadOutcome outcome = load(files);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, outcome.kind(), outcome.toString());
        assertEquals(Long.valueOf(60), outcome.state().godown().item(58).reservedByVisit());
        assertTrue(outcome.problem().contains("reserved item 58"), outcome.problem());
    }

    @Test
    void aLoadedSave_hasNoRestoreDetails() throws IOException {
        LoadOutcome outcome = load(new MemorySaveFiles().put(Slot.GAME, poor()));
        assertNull(outcome.restoredFrom());
        assertNull(outcome.problem());
    }

    private static LoadOutcome load(MemorySaveFiles files) {
        return new SaveLoader().load(files, Saves.pack(), Saves.VERSION_CODE);
    }

    private static byte[] poor() throws IOException {
        return SaveCodecTest.resultShowing();
    }

    private static byte[] rich() {
        return SaveCodecTest.richSave();
    }

    /** One byte of the JSON changed: the CRC no longer holds. */
    private static byte[] damaged(byte[] document) {
        byte[] copy = document.clone();
        copy[copy.length - 2] ^= 0x01;
        return copy;
    }
}
