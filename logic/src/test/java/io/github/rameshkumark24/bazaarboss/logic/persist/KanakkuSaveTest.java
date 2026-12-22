package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/** The evening in the save (TRD §4.5; Phase 19): the kanakku and the owed tier-up read back exactly, or not at all. */
class KanakkuSaveTest {

    private final RecordingSink sink = new RecordingSink();

    @Test
    void anEvening_readsBackAsItWasWritten() {
        Play.toTheEvening(5, sink, 20);
        assertRoundTrip(sink.last());
        assertTrue(Saves.json(sink.last()).contains("\"kanakku\":{\"open\":true"), Saves.json(sink.last()));
    }

    @Test
    void anOwedTierUp_readsBackAsItWasWritten() {
        byte[] save = tierUp();
        assertTrue(Saves.json(save).contains("\"owed\":[{\"kind\":\"tier_up\"}]"), Saves.json(save));
        assertRoundTrip(save);
    }

    @Test
    void anEveningWithoutItsKanakku_isUnreadable() {
        Play.toTheEvening(5, sink, 0);
        assertUnreadable(Saves.json(sink.last()).replaceFirst("\"kanakku\":\\{[^}]*\\}", "\"kanakku\":null"),
                "only the evening");
    }

    @Test
    void aTierUpOwedAtTheStall_isUnreadable() {
        assertUnreadable(Saves.json(tierUp()).replace("\"tierId\":\"shop\"", "\"tierId\":\"stall\""), "a tier-up is owed");
    }

    @Test
    void aTierThisBuildDoesntHave_isUnreadable() {
        Play.toTheEvening(5, sink, 0);
        assertUnreadable(Saves.json(sink.last()).replace("\"tierId\":\"stall\"", "\"tierId\":\"gallery\""), "gallery");
    }

    @Test
    void aFoundOutFakeThatRaisesReputation_isUnreadable() {
        Play.toTheEvening(5, sink, 0);
        assertUnreadable(Saves.json(sink.last()).replace("\"foundOutChange\":0", "\"foundOutChange\":3"), "found out");
    }

    private byte[] tierUp() {
        Play.toTheEvening(5, sink, 20);
        RecordingSink after = new RecordingSink();
        Game game = Play.withTheBarFull(sink, after);
        assertTrue(game.day().upgrade(game.turn()).isOk());
        return after.last();
    }

    private static void assertRoundTrip(byte[] save) {
        LoadOutcome loaded = Saves.load(save);
        assertEquals(LoadOutcome.Kind.LOADED, loaded.kind(), loaded.problem());
        assertEquals(Saves.json(save), Saves.json(new SaveCodec().encode(loaded.state())), "every field, exactly");
    }

    private static void assertUnreadable(String json, String says) {
        LoadOutcome loaded = Saves.load(Saves.withJson(json));
        assertEquals(LoadOutcome.Kind.UNREADABLE, loaded.kind(), "loaded: " + loaded.kind());
        assertTrue(loaded.problem().contains(says), loaded.problem());
    }
}
