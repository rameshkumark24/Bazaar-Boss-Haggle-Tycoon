package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.testing.Days;
import io.github.rameshkumark24.bazaarboss.logic.testing.FakeClock;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * What brings a player back, in the save (Phase 20a): the special visitor met in the morning, the special lot, the
 * welcome-back lot and the regulars' last deals. Each is read back exactly, a damaged one is unreadable, and one this
 * content doesn't know is a newer game's, left alone (TRD §4.10).
 */
class ComeBackSaveTest {

    private final RecordingSink sink = new RecordingSink();

    /** Killed at any point of a morning's visitor: their haggle is there again, then its result, then the morning. */
    @Test
    void aMorningVisitor_readsBack_atEachStep() {
        FakeClock clock = Days.whoseSpecialIs(false);
        Game game = Days.morning(1, clock, sink);
        game.comeBack().meetVisitor(game.turn());
        assertReadsBack();
        Game again = Saves.resume(sink.last(), sink);
        assertNotNull(again.haggle().current().haggle(), "the same haggle");
        Play.leave(again);
        assertReadsBack();
        again = Saves.resume(sink.last(), sink);
        assertEquals(OwedResult.Kind.LESSON, Play.state(sink).owed().get(0).kind());
        assertTrue(again.haggle().continueToNext(again.turn()).isOk());
        assertReadsBack();
        assertTrue(Saves.resume(sink.last(), sink).stall().current().morning());
    }

    @Test
    void aSpecialLotUnderTheHammer_readsBack_asTheSpecialOne() {
        Game game = Days.morning(2, Days.whoseSpecialIs(true), sink);
        game.comeBack().openLot(game.turn());
        assertReadsBack();
        assertTrue(Saves.resume(sink.last(), sink).auction().current().auction().special());
    }

    /** One thing at a time: a haggle beside a running auction is nothing the game writes. */
    @Test
    void customersInTheWrongPartOfTheDay_areUnreadable() {
        FakeClock clock = Days.whoseSpecialIs(false);
        Game game = Days.morning(1, clock, sink);
        game.comeBack().meetVisitor(game.turn());
        String visiting = Saves.json(sink.last());
        assertUnreadable(visiting.replace("\"phase\":\"morning\"", "\"phase\":\"evening\""), "evening");
        assertUnreadable(visiting.replace("\"status\":\"haggling\"", "\"status\":\"waiting\""), "waiting");
    }

    @Test
    void aStarterLotWithoutItemsOrAPrice_isUnreadable() {
        String json = Saves.json(SaveCodecTest.richSave());
        assertUnreadable(json.replace("\"starterLot\":null",
                "\"starterLot\":{\"items\":[],\"price\":330,\"seen\":false}"), "starter");
        assertUnreadable(json.replace("\"starterLot\":null",
                "\"starterLot\":{\"items\":[" + item("steel_tiffin") + "],\"price\":0,\"seen\":false}"), "starter");
    }

    /** From a later game's content: left exactly as it is, never a crash when the card or the haggle looks it up. */
    @Test
    void aStarterLotOrARegularThisContentDoesntHave_isNewer() {
        String json = Saves.json(SaveCodecTest.richSave());
        assertNewer(json.replace("\"starterLot\":null",
                "\"starterLot\":{\"items\":[" + item("silver_lamp") + "],\"price\":330,\"seen\":false}"));
        assertNewer(json.replaceFirst("\"regulars\":\\{[^}]*\\}*", "\"regulars\":{\"regular_from_later\":"
                + "{\"itemDefId\":\"brass_lamp\",\"price\":500,\"theyBought\":true,\"soldFake\":false,\"day\":1}}"));
        assertNewer(json.replaceFirst("\"regulars\":\\{[^}]*\\}*", "\"regulars\":{\"regular_shopper\":"
                + "{\"itemDefId\":\"silver_lamp\",\"price\":500,\"theyBought\":true,\"soldFake\":false,\"day\":1}}"));
    }

    private static String item(String id) {
        return "{\"itemDefId\":\"" + id + "\",\"condition\":3,\"giveawayClueId\":null,\"cluesSeen\":[]}";
    }

    private void assertReadsBack() {
        LoadOutcome loaded = Saves.load(sink.last());
        assertEquals(LoadOutcome.Kind.LOADED, loaded.kind(), loaded.problem());
        assertEquals(Saves.json(sink.last()), Saves.json(new SaveCodec().encode(loaded.state())), "every field");
    }

    private static void assertUnreadable(String json, String what) {
        LoadOutcome outcome = Saves.load(Saves.withJson(json));
        assertEquals(LoadOutcome.Kind.UNREADABLE, outcome.kind(), what);
        assertTrue(outcome.problem().contains(what), outcome.problem());
    }

    private static void assertNewer(String json) {
        assertNotEquals(json, Saves.json(SaveCodecTest.richSave()), "the save was changed");
        LoadOutcome outcome = Saves.load(Saves.withJson(json));
        assertEquals(LoadOutcome.Kind.NEWER_SAVE, outcome.kind(), outcome.toString());
    }
}
