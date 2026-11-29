package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.testing.MemorySaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** A launch's load, in the slice's part (TRD §4.10): the first launch, the game file, and what's never touched. */
class SaveLoaderTest {

    private final SaveLoader loader = new SaveLoader();

    @Test
    void noSaveIsAFirstLaunch() {
        LoadOutcome outcome = loader.load(new MemorySaveFiles(), Saves.pack(), 1);
        assertEquals(LoadOutcome.Kind.FIRST_LAUNCH, outcome.kind());
        assertNull(outcome.problem());
    }

    @Test
    void aGoodSaveLoads() {
        LoadOutcome outcome = load(SaveCodecTest.richSave(), 1);
        assertEquals(LoadOutcome.Kind.LOADED, outcome.kind());
        assertEquals(1_890, outcome.state().player().cash());
    }

    @Test
    void anUnreadableSaveSaysWhy_neverCrashes() {
        LoadOutcome garbage = load("not a save".getBytes(StandardCharsets.US_ASCII), 1);
        assertEquals(LoadOutcome.Kind.UNREADABLE, garbage.kind());
        assertTrue(garbage.problem().contains("header"), garbage.problem());
        MemorySaveFiles failing = new MemorySaveFiles().put(SaveFiles.Slot.GAME, SaveCodecTest.richSave()).failReads();
        LoadOutcome ioFailure = loader.load(failing, Saves.pack(), 1);
        assertEquals(LoadOutcome.Kind.UNREADABLE, ioFailure.kind());
        assertTrue(ioFailure.problem().contains("couldn't read"), ioFailure.problem());
    }

    /** TRD §4.10 step 4, F15 AC7: a save from a newer build or newer content is left exactly as it is. */
    @Test
    void aNewerSaveIsLeftUntouched() {
        String json = Saves.json(SaveCodecTest.richSave());
        assertNewer(Saves.withJson(json.replace("\"formatVersion\":1", "\"formatVersion\":2")), 1);
        assertNewer(SaveCodecTest.richSave(), 0);
        assertNewer(Saves.withJson(json.replace("\"contentVersion\":1", "\"contentVersion\":2")), 1);
        assertNewer(Saves.withJson(json.replace("\"brass_lamp\"", "\"silver_lamp\"")), 1);
    }

    private void assertNewer(byte[] document, int thisVersionCode) {
        MemorySaveFiles files = new MemorySaveFiles().put(SaveFiles.Slot.GAME, document);
        LoadOutcome outcome = loader.load(files, Saves.pack(), thisVersionCode);
        assertEquals(LoadOutcome.Kind.NEWER_SAVE, outcome.kind(), outcome.toString());
        assertTrue(files.exists(SaveFiles.Slot.GAME), "a newer save is never moved or deleted");
    }

    private LoadOutcome load(byte[] document, int thisVersionCode) {
        return loader.load(new MemorySaveFiles().put(SaveFiles.Slot.GAME, document), Saves.pack(), thisVersionCode);
    }
}
