package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * A won lot in the save (TRD §4.5; Phase 18): what's written is what's read, and a save that breaks the reveal's own
 * rules is unreadable rather than a crash or a lost item.
 */
class RevealSaveTest {

    private final RecordingSink sink = new RecordingSink();

    @Test
    void aRevealMidway_readsBackAsItWasWritten() {
        byte[] save = midReveal();
        LoadOutcome loaded = Saves.load(save);
        assertEquals(LoadOutcome.Kind.LOADED, loaded.kind(), loaded.problem());
        assertEquals(Saves.json(save), Saves.json(new SaveCodec().encode(loaded.state())), "every field, exactly");
    }

    @Test
    void anItemOutThatIsntInTheGodown_isUnreadable() {
        String json = Saves.json(midReveal()).replaceFirst("\"itemIds\":\\[\\d+", "\"itemIds\":[999999");
        assertUnreadable(json, "isn't the lot's item 1");
    }

    @Test
    void theSameItemOutTwice_isUnreadable() {
        String json = Saves.json(midReveal()).replaceFirst("\"itemIds\":\\[(\\d+)", "\"itemIds\":[$1,$1");
        assertUnreadable(json, "isn't the lot's item 2");
    }

    @Test
    void aRevealOfALotThePlayerDidntWin_isUnreadable() {
        String json = Saves.json(midReveal()).replace("\"leader\":\"player\"", "\"leader\":\"murugan\"");
        assertUnreadable(json, "didn't win it");
    }

    @Test
    void aRevealOfAnotherLot_isUnreadable() {
        String json = Saves.json(midReveal()).replaceFirst("(\"reveal\":\\{\"lotSeq\":)\\d+", "$11");
        assertUnreadable(json, "this morning's lot");
    }

    private byte[] midReveal() {
        Game game = Play.wonAuction(1, sink);
        game.auction().continueToStall(game.turn());
        game.reveal().next(game.turn());
        String json = Saves.json(sink.last());
        assertTrue(json.contains("\"reveal\":{"), json);
        return sink.last();
    }

    private static void assertUnreadable(String json, String says) {
        LoadOutcome loaded = Saves.load(Saves.withJson(json));
        assertEquals(LoadOutcome.Kind.UNREADABLE, loaded.kind(), "loaded: " + loaded.kind());
        assertTrue(loaded.problem().contains(says), loaded.problem());
    }
}
