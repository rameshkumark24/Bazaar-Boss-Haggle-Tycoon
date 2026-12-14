package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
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
        // ₹2,500 less the walk-in seller's opening price: since Phase 12a's six items, seed 42's seller brings a
        // steel tiffin box in condition 2, and the draw fixes his price at ₹305 (DR6).
        assertEquals(2_195, outcome.state().player().cash());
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

    /**
     * TRD §4.10 step 1, "references resolve". The game's first frame follows these links (Game.step), so a save
     * whose CRC holds but whose links don't would crash every launch. It's unreadable instead: set aside, and a
     * new game starts. Phase 13 adds the repairs, for what can be fixed rather than refused (TD-27).
     */
    @Test
    void aSaveWhoseLinksDontHold_isUnreadable_neverACrashOnEveryLaunch() {
        String json = Saves.json(SaveCodecTest.richSave());
        String dealSeq = digitsAfter(json, "\"deals\":[{\"seq\":");
        assertUnreadable(json.replace("\"owed\":[]", "\"owed\":[{\"kind\":\"deal\",\"dealSeq\":999}]"),
                "an owed deal that isn't one of today's");
        assertUnreadable(json.replace("\"owed\":[]", "\"owed\":[{\"kind\":\"deal\",\"dealSeq\":" + dealSeq + "}]"),
                "an owed deal whose visit has gone");
        assertUnreadable(between(json, "\"visits\":", ",\"deals\":", "[],\"haggle\":null")
                .replace("\"owed\":[]", "\"owed\":[{\"kind\":\"lesson\",\"lessonLineId\":\"lesson_you_walked\"}]"),
                "an owed Lesson with no visit");
        assertUnreadable(between(json, "\"haggle\":", ",\"deals\":", "null"), "nothing owed and no haggle open");
        assertUnreadable(json.replace("\"nextId\":" + digitsAfter(json, "\"nextId\":"), "\"nextId\":1"),
                "a nextId the visits and deals already use");
    }

    /**
     * Only a buyer haggling, or waiting to, holds an item, and they hold the one they want (TRD §4.5). The v1
     * fixture's buyer, visit 60, waits holding item 58.
     */
    @Test
    void aSaveWhoseReservationsDontHold_isUnreadable() throws Exception {
        String json = Saves.json(SaveCodecTest.v1Fixture());
        assertTrue(json.contains("\"reservedByVisit\":60"), "the fixture's buyer holds item 58");
        assertEquals(LoadOutcome.Kind.LOADED, load(Saves.withJson(json), 1).kind());
        assertUnreadable(json.replace("\"reservedByVisit\":60", "\"reservedByVisit\":null"),
                "the buyer waiting doesn't hold the item they want");
        assertUnreadable(json.replace("\"reservedByVisit\":60", "\"reservedByVisit\":4"),
                "an item held by a visit that isn't haggling or waiting for it");
        assertUnreadable(json.replace("\"wantsItemId\":58", "\"wantsItemId\":99"),
                "a buyer who wants an item the godown doesn't hold");
        String unknownItem = json.replace("\"itemDefId\":\"brass_lamp\",\"condition\"",
                "\"itemDefId\":\"gold_crown\",\"condition\"");
        assertEquals(LoadOutcome.Kind.NEWER_SAVE, load(Saves.withJson(unknownItem), 1).kind(),
                "an item this content doesn't have is newer content's, so the save is left untouched");
        assertUnreadable(json.replace("\"displaySlot\":null", "\"displaySlot\":1"),
                "an item on the stall's display, which arrives in Phase 14");
        assertUnreadable(json.replace("\"id\":58,\"itemDefId\"", "\"id\":3,\"itemDefId\"")
                .replace("\"wantsItemId\":58", "\"wantsItemId\":3"), "an item id a deal already uses");
    }

    /**
     * The next customer is drawn as a haggle ends (Phase 12a), so a result never shows with nobody after it:
     * Continue would have nobody to serve. The v1 fixture's waiting buyer, finished and holding nothing, breaks it.
     */
    @Test
    void aResultWithNobodyWaiting_isUnreadable() throws Exception {
        String json = Saves.json(SaveCodecTest.v1Fixture());
        String nobody = json.replace("\"status\":\"waiting\"", "\"status\":\"done\"")
                .replace("\"reservedByVisit\":60", "\"reservedByVisit\":null");
        assertTrue(json.contains("\"status\":\"waiting\"") && !nobody.contains("\"waiting\""), nobody);
        LoadOutcome outcome = load(Saves.withJson(nobody), 1);
        assertEquals(LoadOutcome.Kind.UNREADABLE, outcome.kind());
        assertTrue(outcome.problem().contains("nobody waiting"), outcome.problem());
    }

    private void assertUnreadable(String json, String what) {
        LoadOutcome outcome = load(Saves.withJson(json), 1);
        assertEquals(LoadOutcome.Kind.UNREADABLE, outcome.kind(), what);
    }

    private static String digitsAfter(String json, String prefix) {
        int start = json.indexOf(prefix) + prefix.length();
        int end = start;
        while (Character.isDigit(json.charAt(end))) {
            end++;
        }
        return json.substring(start, end);
    }

    /** The JSON with what lies between the two markers replaced. */
    private static String between(String json, String from, String to, String replacement) {
        int start = json.indexOf(from) + from.length();
        return json.substring(0, start) + replacement + json.substring(json.indexOf(to, start));
    }

    /** TRD §4.10 step 4, F15 AC7: a save from a newer build or newer content is left exactly as it is. */
    @Test
    void aNewerSaveIsLeftUntouched() {
        String json = Saves.json(SaveCodecTest.richSave());
        assertNewer(Saves.withJson(json.replace("\"formatVersion\":" + SaveFormat.CURRENT,
                "\"formatVersion\":" + (SaveFormat.CURRENT + 1))), 1);
        assertNewer(SaveCodecTest.richSave(), 0);
        assertNewer(Saves.withJson(json.replace("\"contentVersion\":1", "\"contentVersion\":2")), 1);
        String unknownItem = json;
        for (ItemDef item : Saves.pack().items()) {
            unknownItem = unknownItem.replace("\"" + item.id() + "\"", "\"silver_lamp\"");
        }
        assertNotEquals(json, unknownItem, "the save names an item of the pack");
        assertNewer(Saves.withJson(unknownItem), 1);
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
