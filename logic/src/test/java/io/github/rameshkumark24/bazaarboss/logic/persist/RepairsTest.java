package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.MemorySaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.jupiter.api.Test;

/**
 * Repair before reject (SV-3; TRD §4.10 step 1): what can be fixed is fixed, and the game loads and plays on.
 * Each repair from a fixture: the v1 fixture, whose buyer, visit 60, waits holding item 58, with one change.
 * Legal edges load as they are.
 */
class RepairsTest {

    private static String v1() {
        try {
            return Saves.json(SaveCodecTest.v1Fixture());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    void aReservationHeldByACustomerWhoLeft_isReleased_andTheWaitingBuyerGetsTheItem() {
        LoadOutcome outcome = load(v1().replace("\"reservedByVisit\":60", "\"reservedByVisit\":4"));
        assertEquals(LoadOutcome.Kind.REPAIRED, outcome.kind(), outcome.toString());
        assertEquals(Long.valueOf(60), item(outcome.state(), 58).reservedByVisit());
        assertTrue(outcome.problem().contains("released item 58"), outcome.problem());
    }

    @Test
    void aWaitingBuyerWhoseItemIsFree_isGivenItAgain() {
        LoadOutcome outcome = load(v1().replace("\"reservedByVisit\":60", "\"reservedByVisit\":null"));
        assertEquals(LoadOutcome.Kind.REPAIRED, outcome.kind(), outcome.toString());
        assertEquals(Long.valueOf(60), item(outcome.state(), 58).reservedByVisit());
        assertTrue(outcome.problem().contains("reserved item 58 for visit 60"), outcome.problem());
    }

    @Test
    void anIdCounterBehindTheIdsInUse_isRaisedPastThem() {
        String json = v1();
        String nextId = "\"nextId\":" + digitsAfter(json, "\"nextId\":");
        LoadOutcome outcome = load(json.replace(nextId, "\"nextId\":1"));
        assertEquals(LoadOutcome.Kind.REPAIRED, outcome.kind(), outcome.toString());
        assertEquals(61, outcome.state().nextId(), "one past the highest id in use, the waiting buyer's 60");
        assertTrue(outcome.problem().contains("nextId"), outcome.problem());
    }

    @Test
    void aRepairedSave_playsOn() {
        byte[] repaired = Saves.withJson(v1().replace("\"reservedByVisit\":60", "\"reservedByVisit\":null"));
        assertEquals(LoadOutcome.Kind.REPAIRED, Saves.load(repaired).kind());
        Saves.resume(repaired, new RecordingSink()).warmUp();
    }

    @Test
    void whatCantBeRepaired_isStillRefused() {
        assertEquals(LoadOutcome.Kind.UNREADABLE,
                load(v1().replace("\"wantsItemId\":58", "\"wantsItemId\":99")).kind(),
                "a buyer who wants an item the godown doesn't hold");
        assertEquals(LoadOutcome.Kind.UNREADABLE,
                load(v1().replace("\"displaySlot\":null", "\"displaySlot\":1")).kind(),
                "an item on the display, which arrives in Phase 14");
    }

    /** SV-3's legal edges: nothing about them is wrong, so they load untouched. */
    @Test
    void legalEdges_loadAsTheyAre() {
        String json = v1();
        String cash = "\"cash\":" + digitsAfter(json, "\"cash\":");
        String reputation = "\"reputation\":" + digitsAfter(json, "\"reputation\":");
        LoadOutcome broke = load(json.replace(cash, "\"cash\":0").replace(reputation, "\"reputation\":0"));
        assertEquals(LoadOutcome.Kind.LOADED, broke.kind(), broke.toString());
        assertEquals(0, broke.state().player().cash());
        assertEquals(0, broke.state().player().reputation());
        assertNull(broke.problem());
    }

    @Test
    void aGoodSave_isLoaded_notRepaired() {
        LoadOutcome outcome = load(v1());
        assertEquals(LoadOutcome.Kind.LOADED, outcome.kind(), outcome.toString());
        assertNull(outcome.problem());
    }

    private static LoadOutcome load(String json) {
        return new SaveLoader().load(new MemorySaveFiles().put(SaveFiles.Slot.GAME, Saves.withJson(json)),
                Saves.pack(), Saves.VERSION_CODE);
    }

    private static OwnedItem item(GameState state, long id) {
        return state.godown().item(id);
    }

    private static String digitsAfter(String json, String prefix) {
        int start = json.indexOf(prefix) + prefix.length();
        int end = start;
        while (Character.isDigit(json.charAt(end))) {
            end++;
        }
        return json.substring(start, end);
    }
}
