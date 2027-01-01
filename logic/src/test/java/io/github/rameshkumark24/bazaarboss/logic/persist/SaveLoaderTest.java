package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.testing.MemorySaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** A launch's load (TRD §4.10): the first launch, the game file, what's refused, and what's never touched. */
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
        // The starting cash less the walk-in seller's opening price: since Phase 15 a new game's first seller always
        // brings the brass lamp, genuine (F1), and seed 42's draws fix his price at ₹535 (DR6).
        assertEquals(Saves.pack().tuning().startingCash() - 535, outcome.state().player().cash());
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
     * new game starts. What can be fixed is repaired instead (Phase 13, SV-3): an id counter behind the ids in use
     * is one, in RepairsTest.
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
        assertUnreadable(between(json, "\"haggle\":", ",\"deals\":", "null"), "a customer haggling, with no haggle open");
    }

    /**
     * Only a buyer haggling, or waiting to, holds an item, and they hold the one they want (TRD §4.5). The v1
     * fixture's buyer, visit 60, waits holding item 58. A reservation left behind, or a buyer whose item is free,
     * is repaired since Phase 13 (RepairsTest). A waiting buyer whose item has gone loads: they're turned away as
     * they're served (HE-7, Phase 14). What's left here can't be.
     */
    @Test
    void aSaveWhoseReservationsDontHold_isUnreadable() throws Exception {
        String json = Saves.json(SaveCodecTest.resultShowing());
        assertTrue(json.contains("\"reservedByVisit\":60"), "the fixture's buyer holds item 58");
        assertEquals(LoadOutcome.Kind.LOADED, load(Saves.withJson(json), 1).kind());
        assertEquals(LoadOutcome.Kind.LOADED, load(Saves.withJson(json.replace("\"wantsItemId\":58", "\"wantsItemId\":99")
                .replace("\"reservedByVisit\":60", "\"reservedByVisit\":null")), 1).kind(),
                "a waiting buyer whose item has gone: turned away when served (HE-7)");
        assertUnreadable(buyerHagglingOverAMissingItem(), "a buyer haggling over an item the godown doesn't hold");
        String unknownItem = json.replace("\"itemDefId\":\"brass_lamp\",\"condition\"",
                "\"itemDefId\":\"gold_crown\",\"condition\"");
        assertEquals(LoadOutcome.Kind.NEWER_SAVE, load(Saves.withJson(unknownItem), 1).kind(),
                "an item this content doesn't have is newer content's, so the save is left untouched");
        assertUnreadable(json.replace("\"displaySlot\":null", "\"displaySlot\":-1"),
                "a display slot below 0, which no stall has");
        assertUnreadable(json.replace("\"id\":58,\"itemDefId\"", "\"id\":3,\"itemDefId\"")
                .replace("\"wantsItemId\":58", "\"wantsItemId\":3"), "an item id a deal already uses");
    }

    /**
     * After the day's last customer, a result shows with nobody waiting and nobody to come, and Continue ends the
     * day (DR40; K7 resolved in Phase 14). With no result either, the stall would be trading with nobody to serve,
     * and the day would never end: that can't load. That save's waiting buyer, finished and holding nothing,
     * with the rest of its day's plan emptied, makes the first.
     */
    @Test
    void theDaysLastResult_loads_andContinueEndsTheDay_butAStallWithNobodyToServe_isUnreadable() throws Exception {
        String json = Saves.json(SaveCodecTest.resultShowing());
        String last = json.replace("\"status\":\"waiting\"", "\"status\":\"done\"")
                .replace("\"reservedByVisit\":60", "\"reservedByVisit\":null")
                .replace("\"toCome\":[\"walk_in_seller\",\"busy_shopper\"]", "\"toCome\":[]");
        assertTrue(json.contains("\"status\":\"waiting\"") && !last.contains("\"waiting\"")
                && last.contains("\"toCome\":[]"), last);
        assertEquals(LoadOutcome.Kind.LOADED, load(Saves.withJson(last), 1).kind());
        Game game = Saves.resume(Saves.withJson(last), new RecordingSink());
        assertEquals(DayPhase.EVENING, game.haggle().continueToNext(game.turn()).view().phase());
        String nothingOwed = last.replace("\"owed\":[{\"kind\":\"deal\",\"dealSeq\":59}]", "\"owed\":[]");
        assertTrue(nothingOwed.contains("\"owed\":[]"), nothingOwed);
        LoadOutcome outcome = load(Saves.withJson(nothingOwed), 1);
        assertEquals(LoadOutcome.Kind.UNREADABLE, outcome.kind());
        assertTrue(outcome.problem().contains("nobody waiting"), outcome.problem());
    }

    /**
     * A real save with a buyer haggling, whose wanted item is then made one the godown doesn't hold: a link no
     * repair can mend, since the haggle is over that item.
     */
    static String buyerHagglingOverAMissingItem() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(1, sink);
        assertTrue(Play.untilABuyer(game, sink, 30));
        Visit buyer = Play.haggling(sink);
        String json = Saves.json(sink.last());
        String wants = "\"wantsItemId\":" + buyer.wantsItemId() + ",";
        assertEquals(2, json.split(Pattern.quote(wants), -1).length, "only the buyer haggling wants it");
        return json.replace(wants, "\"wantsItemId\":99999,");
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

    /** A teaser, or a best deal's item, this content doesn't have: the kanakku looks both up, and would crash. */
    @Test
    void aTeaserOrABestDealThisContentDoesntHave_isNewer() {
        String json = Saves.json(SaveCodecTest.richSave());
        String teaser = json.replaceFirst("\"pendingTeaserId\":(null|\"[a-z0-9_]+\")",
                "\"pendingTeaserId\":\"teaser_from_later\"");
        assertNotEquals(json, teaser);
        assertNewer(Saves.withJson(teaser), 1);
        // A played day whose best deal is set; its own deals keep their items, so only the best deal's is unknown.
        RecordingSink sink = new RecordingSink();
        long seed = 1;
        do {
            Play.toTheEvening(seed, sink, 20);
        } while (Play.state(sink).records().bestDealEver() == null && ++seed <= 40);
        String played = Saves.json(sink.last());
        String best = played.replaceFirst("(\"bestDealEver\":\\{[^}]*\"itemDefId\":)\"[a-z0-9_]+\"",
                "$1\"silver_lamp\"");
        assertNotEquals(played, best, "a day with a sale sets the best deal ever");
        assertNewer(Saves.withJson(best), 1);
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
