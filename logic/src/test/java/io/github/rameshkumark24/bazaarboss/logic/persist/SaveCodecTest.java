package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/**
 * The save codec (TRD §4.5; SV-1): an exact round trip, literal keys read strictly, and a damaged file refused
 * before it's parsed. The v1 fixture is a real save from this build: every later build must still read it.
 */
class SaveCodecTest {

    private final SaveCodec codec = new SaveCodec();

    /** A deal behind it and a haggle under way: visits, a haggle with offers, a deal record. */
    static byte[] richSave() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        game.haggle().accept(game.turn());
        game.haggle().continueToNext(game.turn());
        game.haggle().quick(game.turn(), game.haggle().current().haggle().quick().get(1));
        return sink.last();
    }

    @Test
    void aRoundTripIsExact() throws SaveFormatException {
        byte[] save = richSave();
        assertArrayEquals(save, codec.encode(codec.decode(save)));
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(3, sink);
        game.haggle().walkAway(game.turn());
        byte[] owingALesson = sink.last();
        assertArrayEquals(owingALesson, codec.encode(codec.decode(owingALesson)));
    }

    @Test
    void theFirstLineIsTheHeader() {
        String text = new String(richSave(), StandardCharsets.UTF_8);
        String header = text.substring(0, text.indexOf('\n'));
        assertTrue(header.matches("BBSAVE [0-9a-f]{8} [0-9]+"), header);
        assertEquals(Saves.json(richSave()).getBytes(StandardCharsets.UTF_8).length,
                Integer.parseInt(header.split(" ")[2]));
    }

    /** The v1 fixture, value by value, and written back byte for byte: a renamed key would differ here. */
    @Test
    void theV1FixtureStillReads_valueByValue() throws Exception {
        byte[] fixture = v1Fixture();
        GameState state = codec.decode(fixture);
        assertEquals(1, state.writtenBy());
        assertEquals(1, state.contentVersion());
        assertEquals(1_795_667_400_000L, state.createdAtUtcMs());
        assertEquals(11, state.nextId());
        assertEquals(1_306_568_399_842_537_876L, state.rng().s0());
        assertEquals(-1_372_760_031_469_710_812L, state.rng().s1());
        assertEquals(2_500 - 695 - 610 + 455, state.player().cash());
        assertEquals(50 + 3, state.player().reputation());
        assertEquals("stall", state.player().tierId());
        assertEquals(3, state.day().deals().size());
        DealRecord bought = state.day().deals().get(0);
        assertEquals(Direction.SELLS, bought.direction());
        assertEquals(695, bought.price());
        assertNull(bought.profit());
        DealRecord sale = state.day().deals().get(2);
        assertEquals(8, sale.seq());
        assertEquals(7, sale.visitId());
        assertEquals(Direction.BUYS, sale.direction());
        assertEquals(455, sale.price());
        assertEquals(695, sale.costBasis());
        assertEquals(Long.valueOf(455 - 695), sale.profit());
        assertEquals(1, sale.reputationDelta());
        assertEquals("reputation_fair_deal", sale.reputationReasonId());
        assertEquals(610, sale.walkAway());
        assertTrue(state.day().bohniDone());
        OwnedItem lamp = state.godown().items().get(0);
        assertEquals(1, state.godown().items().size());
        assertEquals(5, lamp.id());
        assertEquals("brass_lamp", lamp.itemDefId());
        assertEquals(2, lamp.condition());
        assertEquals(610, lamp.paid());
        assertEquals(1, lamp.acquiredDay());
        assertNull(lamp.displaySlot());
        assertEquals(Long.valueOf(10), lamp.reservedByVisit());
        Visit visit = state.day().visits().get(0);
        assertEquals(10, visit.id());
        assertEquals(Direction.BUYS, visit.direction());
        assertEquals(Long.valueOf(lamp.id()), visit.wantsItemId());
        assertNull(visit.brings());
        assertEquals(560, visit.walkAway());
        assertEquals(420, visit.openingPrice());
        assertEquals(1, visit.patience());
        assertEquals(2, visit.patienceMax());
        assertEquals(10, visit.mood());
        Haggle haggle = state.day().haggle();
        assertNotNull(haggle);
        assertEquals(visit.id(), haggle.visitId());
        assertEquals(1, haggle.round());
        assertEquals(Arrays.asList(420L, 465L, 445L), Arrays.asList(haggle.offers().get(0).price(),
                haggle.offers().get(1).price(), haggle.offers().get(2).price()));
        assertTrue(state.owed().isEmpty());
        assertEquals(5, state.stats().haggles());
        assertEquals(3, state.stats().deals());
        assertArrayEquals(fixture, codec.encode(state));
    }

    @Test
    void aKeyRenamedOnDisk_isCaught_neverReadAsZero() {
        SaveFormatException e = refused(Saves.json(richSave()).replace("\"walkAway\":", "\"walkaway\":"));
        assertTrue(e.getMessage().contains("\"walkAway\""), e.getMessage());
    }

    @Test
    void anUnknownOrRepeatedKeyIsCaught() {
        String json = Saves.json(richSave());
        assertTrue(refused(json.replace("\"cash\":", "\"bonus\":1,\"cash\":")).getMessage().contains("unknown \"bonus\""));
        assertTrue(refused(json.replace("\"cash\":", "\"cash\":1,\"cash\":")).getMessage().contains("repeats a key"));
    }

    @Test
    void aValueOfTheWrongType_orOutOfRange_isCaught() {
        String json = Saves.json(richSave());
        assertTrue(refused(json.replaceFirst("\"cash\":(\\d+)", "\"cash\":\"$1\"")).getMessage().contains("whole number"));
        assertTrue(refused(json.replaceFirst("\"cash\":(\\d+)", "\"cash\":-1")).getMessage().contains("out of range"));
        assertTrue(refused(json.replaceFirst("\"direction\":\"sells\"", "\"direction\":\"swaps\"")).getMessage()
                .contains("unknown"));
    }

    @Test
    void aFeatureThisBuildDoesntHave_isRefused_notDropped() {
        String json = Saves.json(richSave());
        assertTrue(refused(json.replace("\"loan\":null", "\"loan\":{\"principal\":100}")).getMessage()
                .contains("can't read yet"));
        assertTrue(refused(json.replace("\"auction\":null", "\"auction\":{}")).getMessage().contains("can't read yet"));
    }

    @Test
    void aNewerFormatNeedsAMigration() {
        String json = Saves.json(richSave()).replace("\"formatVersion\":1", "\"formatVersion\":2");
        assertTrue(refused(json).getMessage().contains("needs a migration"));
    }

    @Test
    void damagedBytesAreRefusedBeforeTheyreParsed() {
        byte[] save = richSave();
        byte[] flipped = save.clone();
        flipped[flipped.length - 5] ^= 1;
        assertTrue(refusedBytes(flipped).getMessage().contains("CRC"));
        assertTrue(refusedBytes(Arrays.copyOf(save, save.length - 10)).getMessage().contains("cut short"));
        assertTrue(refusedBytes(Saves.json(save).getBytes(StandardCharsets.UTF_8)).getMessage().contains("header"));
        byte[] renamed = save.clone();
        renamed[5] = 'X';
        assertTrue(refusedBytes(renamed).getMessage().contains("header"));
        assertTrue(refused("{\"formatVersion\":").getMessage().contains("doesn't parse"));
    }

    @Test
    void anOwedResultKeepsItsKind() throws SaveFormatException {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        game.haggle().accept(game.turn());
        OwedResult owed = codec.decode(sink.last()).owed().get(0);
        assertEquals(OwedResult.Kind.DEAL, owed.kind());
        assertTrue(owed.dealSeq() >= 1);
    }

    private SaveFormatException refused(String json) {
        return refusedBytes(Saves.withJson(json));
    }

    private SaveFormatException refusedBytes(byte[] document) {
        return assertThrows(SaveFormatException.class, () -> codec.decode(document));
    }

    /** The v1 fixture: a real save, a buyer haggling for an item from the godown (TRD §4.5). */
    static byte[] v1Fixture() throws IOException {
        return resource("/saves/v1.json");
    }

    private static byte[] resource(String name) throws IOException {
        try (InputStream in = SaveCodecTest.class.getResourceAsStream(name)) {
            assertNotNull(in, "no fixture " + name);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4_096];
            for (int read = in.read(buffer); read >= 0; read = in.read(buffer)) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }
}
