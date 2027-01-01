package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.day.StarterLot;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.OwedResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Offer;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.records.RegularMemory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.MemorySaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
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
 * before it's parsed.
 *
 * <p>Two saves on disk. {@code saves/v1.json} is format v1's fixture: what a release build wrote on an emulator,
 * copied byte for byte (Phase 30). Once that format has shipped, the release guard stops a build that changes it,
 * and every later build must read it (TRD §6.3). {@code states/result-showing.json} is for the tests that need a
 * save at that moment, and may be edited.
 */
class SaveCodecTest {

    private final SaveCodec codec = new SaveCodec();

    /** A deal behind it and a haggle under way: visits, a line waiting, a haggle with offers, a deal record. */
    static byte[] richSave() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        game.haggle().accept(game.turn());
        Play.next(game);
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

    /**
     * The v1 fixture, value by value (SV-1): day 2, in the middle of a haggle. Day 1 sold the lamp to the first buyer
     * and bought a fake whose two clues were both looked at; day 2 won a lot of three and bought a bedspread whose
     * giveaway nobody has seen. Written back, it's the same bytes.
     */
    @Test
    void theV1FixtureStillReads_valueByValue() throws Exception {
        byte[] fixture = v1Fixture();
        GameState state = codec.decode(fixture);
        Invariants.check(state, Saves.pack().tuning().stall());
        assertEquals(2, state.writtenBy());
        assertEquals(1, state.contentVersion());
        assertEquals(1_798_801_425_217L, state.createdAtUtcMs());
        assertEquals(24, state.nextId());
        assertEquals(-2_292_329_284_192_627_071L, state.rng().s0());
        assertEquals(6_829_770_889_852_517_261L, state.rng().s1());
        assertEquals(480, state.player().cash());
        assertEquals(55, state.player().reputation());
        assertEquals("stall", state.player().tierId());
        assertEquals(2, state.player().dayNumber());
        assertEquals(1_600 + 80, state.player().goalProgress(), "the gift, and the lamp's profit");
        assertTrue(state.player().periyappaGiftGiven());
        assertEquals("8 copper_tumblers 2 copper_wear [copper_wear, copper_weight] 540 1 1 20; "
                + "10 stone_mortar 5 null [] 310 1 2 null; 14 carrom_board 5 null [] 672 2 0 null; "
                + "15 painted_dolls 3 null [] 376 2 3 null; 16 spinning_top 5 null [] 202 2 null null; "
                + "21 printed_bedspread 3 cloth_marks [] 500 2 null null; ", items(state));
        assertEquals("17 walk_in_seller null SELLS null 2700 5080 0/4 -50 LEFT; "
                + "18 shrewd_trader regular_trader SELLS null 420 525 4/5 0 DONE; "
                + "19 antique_collector regular_collector SELLS null 795 1340 2/5 -5 HAGGLING; "
                + "20 busy_shopper null BUYS 8 425 390 1/1 10 WAITING; "
                + "23 smooth_talker null SELLS null 645 1590 6/6 30 WAITING; ", visits(state));
        assertEquals(Arrays.asList("glass_marks"), state.day().visits().get(2).brings().cluesSeen());
        assertEquals("copper_weight", state.day().visits().get(4).brings().giveawayClueId());
        assertEquals(19, state.day().haggle().visitId());
        assertEquals(1, state.day().haggle().round());
        assertFalse(state.day().haggle().lastPriceUsed());
        StringBuilder offers = new StringBuilder();
        for (Offer offer : state.day().haggle().offers()) {
            offers.append(offer.by()).append(' ').append(offer.price()).append(' ').append(offer.moodAfter())
                    .append(' ').append(offer.reasonId()).append("; ");
        }
        assertEquals("CUSTOMER 1340 10 reason_opening; PLAYER 480 -5 reason_insult; "
                + "CUSTOMER 1160 -5 reason_counter; ", offers.toString());
        assertEquals(1, state.day().deals().size());
        DealRecord bought = state.day().deals().get(0);
        assertEquals(22, bought.seq());
        assertEquals(500, bought.price());
        assertNull(bought.profit());
        assertEquals(640, bought.marketPrice());
        assertFalse(bought.unknownFake(), "only a sale can pass on a fake nobody found");
        DealRecord best = state.records().bestDealEver();
        assertEquals(Long.valueOf(80), best.profit());
        assertEquals(530, best.price());
        assertEquals(450, best.costBasis());
        assertEquals(Arrays.asList("brass_lamp", "carrom_board", "copper_tumblers", "hanging_lamp", "painted_dolls",
                "printed_bedspread", "silk_saree", "spinning_top", "stone_mortar"), state.records().discovered());
        assertTrue(state.records().regular("regular_shopper").theyBought());
        assertEquals(500, state.records().regular("regular_trader").price());
        assertEquals(20_819, state.records().maxEpochDaySeen());
        assertEquals(8, state.stats().haggles());
        assertEquals(5, state.stats().deals());
        assertEquals(1, state.stats().gameDaysFinished());
        assertEquals(337_740, state.stats().playTimeMs());
        assertNull(state.stats().playTimeToShopMs());
        assertEquals(Arrays.asList("hint_buying", "hint_goal", "hint_inspect", "hint_patience", "hint_selling",
                "hint_stall"), state.hintsSeen());
        assertFalse(state.day().bohniDone());
        assertTrue(state.day().toCome().isEmpty());
        assertTrue(state.owed().isEmpty());
        assertArrayEquals(fixture, codec.encode(state));
    }

    /** What an update does (SV-1): the next release loads the fixture with nothing to repair, and plays on. */
    @Test
    void theNextReleaseLoadsTheV1Fixture_andPlaysOn() throws Exception {
        LoadOutcome outcome = new SaveLoader().load(new MemorySaveFiles().put(SaveFiles.Slot.GAME, v1Fixture()),
                Saves.pack(), 3);
        assertEquals(LoadOutcome.Kind.LOADED, outcome.kind(), outcome.toString());
        RecordingSink sink = new RecordingSink();
        Game game = Game.resume(outcome, Saves.pack(), sink, 3);
        game.haggle().walkAway(game.turn());
        GameState after = codec.decode(sink.last());
        assertEquals(3, after.writtenBy());
        assertEquals(480, after.player().cash());
        assertEquals(OwedResult.Kind.LESSON, after.owed().get(0).kind());
    }

    private static String items(GameState state) {
        StringBuilder out = new StringBuilder();
        for (OwnedItem item : state.godown().items()) {
            out.append(item.id()).append(' ').append(item.itemDefId()).append(' ').append(item.condition())
                    .append(' ').append(item.giveawayClueId()).append(' ').append(item.cluesSeen()).append(' ')
                    .append(item.paid()).append(' ').append(item.acquiredDay()).append(' ').append(item.displaySlot())
                    .append(' ').append(item.reservedByVisit()).append("; ");
        }
        return out.toString();
    }

    private static String visits(GameState state) {
        StringBuilder out = new StringBuilder();
        for (Visit visit : state.day().visits()) {
            out.append(visit.id()).append(' ').append(visit.customerTypeId()).append(' ').append(visit.regularId())
                    .append(' ').append(visit.direction()).append(' ').append(visit.wantsItemId()).append(' ')
                    .append(visit.walkAway()).append(' ').append(visit.openingPrice()).append(' ')
                    .append(visit.patience()).append('/').append(visit.patienceMax()).append(' ').append(visit.mood())
                    .append(' ').append(visit.status()).append("; ");
        }
        return out.toString();
    }

    /**
     * A second save, value by value, written with a deal's result still showing and
     * the next customer, a buyer, already waiting and holding the item they want. Its deals carry their market
     * prices, none of a found-out fake; Periyappa's head start is given, the goal holds the gift and the one sale at
     * a profit, the four hints are seen, and the lamp is the one kind found. A starter lot waits, put off once, and two
     * regulars remember their last deals (Phase 20a). Written back, it's the same bytes.
     */
    @Test
    void aSaveWithAResultShowing_reads_valueByValue() throws Exception {
        byte[] fixture = resultShowing();
        GameState state = codec.decode(fixture);
        Invariants.check(state, Saves.pack().tuning().stall());
        assertEquals(1, state.writtenBy());
        assertEquals(1, state.contentVersion());
        assertEquals(1_795_667_400_000L, state.createdAtUtcMs());
        assertEquals(61, state.nextId());
        assertEquals(7_804_138_863_522_195_746L, state.rng().s0());
        assertEquals(-6_448_796_969_223_074_449L, state.rng().s1());
        assertEquals(70, state.player().cash());
        assertEquals(71, state.player().reputation());
        assertEquals("stall", state.player().tierId());
        assertEquals(5_000 + 60, state.player().goalProgress(), "the gift, and the one sale at a profit");
        assertTrue(state.player().periyappaGiftGiven());
        assertEquals(1, state.godown().items().size());
        OwnedItem lamp = state.godown().items().get(0);
        assertEquals(58, lamp.id());
        assertEquals("brass_lamp", lamp.itemDefId());
        assertEquals(2, lamp.condition());
        assertNull(lamp.giveawayClueId(), "genuine");
        assertTrue(lamp.cluesSeen().isEmpty());
        assertEquals(570, lamp.paid());
        assertEquals(1, lamp.acquiredDay());
        assertNull(lamp.displaySlot());
        assertEquals(Long.valueOf(60), lamp.reservedByVisit());
        assertEquals(21, state.day().deals().size());
        DealRecord first = state.day().deals().get(0);
        assertEquals(Direction.SELLS, first.direction());
        assertEquals(620, first.price());
        assertNull(first.profit());
        assertEquals(425, first.walkAway());
        assertEquals(700, first.marketPrice());
        assertFalse(first.knownFake());
        DealRecord sale = state.day().deals().get(17);
        assertEquals(50, sale.seq());
        assertEquals(49, sale.visitId());
        assertEquals(Direction.BUYS, sale.direction());
        assertEquals(505, sale.price());
        assertEquals(445, sale.costBasis());
        assertEquals(Long.valueOf(60), sale.profit());
        assertEquals(1, sale.reputationDelta());
        assertEquals("reputation_fair_deal", sale.reputationReasonId());
        assertEquals(625, sale.walkAway());
        assertEquals(490, sale.marketPrice());
        DealRecord shown = state.day().deals().get(20);
        assertEquals(59, shown.seq());
        assertEquals(57, shown.visitId());
        assertEquals(Direction.SELLS, shown.direction());
        assertEquals(570, shown.price());
        assertEquals(415, shown.walkAway());
        assertEquals(490, shown.marketPrice());
        assertNull(state.day().haggle());
        assertEquals(2, state.day().visits().size());
        assertEquals(VisitStatus.DONE, state.day().visits().get(0).status());
        assertNull(state.day().visits().get(0).brings().giveawayClueId());
        assertEquals(Arrays.asList("brass_lamp"), state.records().discovered());
        Visit next = state.day().visits().get(1);
        assertEquals(60, next.id());
        assertEquals(VisitStatus.WAITING, next.status());
        assertEquals("shrewd_trader", next.customerTypeId());
        assertEquals(Direction.BUYS, next.direction());
        assertEquals(Long.valueOf(lamp.id()), next.wantsItemId());
        assertNull(next.brings());
        assertEquals(520, next.walkAway());
        assertEquals(335, next.openingPrice());
        assertEquals(5, next.patience());
        assertEquals(5, next.patienceMax());
        assertEquals(0, next.mood());
        assertEquals(1, state.owed().size());
        assertEquals(OwedResult.Kind.DEAL, state.owed().get(0).kind());
        assertEquals(shown.seq(), state.owed().get(0).dealSeq());
        assertEquals(Arrays.asList("hint_buying", "hint_goal", "hint_patience", "hint_selling"), state.hintsSeen());
        assertEquals(27, state.stats().haggles());
        assertEquals(21, state.stats().deals());
        assertTrue(state.day().bohniDone());
        assertEquals(Arrays.asList("walk_in_seller", "busy_shopper"), state.day().toCome());
        assertFalse(state.day().auctionDone());
        StarterLot lot = state.day().starterLot();
        assertEquals(2, lot.items().size());
        assertEquals("steel_tiffin", lot.items().get(0).itemDefId());
        assertEquals(4, lot.items().get(1).condition());
        assertEquals(330, lot.price());
        assertTrue(lot.seen());
        assertEquals(2, state.records().regulars().size());
        RegularMemory bought = state.records().regular("regular_shopper");
        assertEquals("brass_lamp", bought.itemDefId());
        assertEquals(505, bought.price());
        assertTrue(bought.theyBought());
        assertFalse(bought.soldFake());
        assertEquals(1, bought.day());
        assertFalse(state.records().regular("regular_trader").theyBought());
        assertEquals(-1, state.records().lastSpecialEpochDay());
        assertEquals(20_783, state.records().maxEpochDaySeen());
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
    void aFeatureHalfWritten_isRefused_notDropped() {
        String json = Saves.json(richSave());
        // Every feature the format names is read since Phase 20a, so none is still to come: one written without its
        // values is refused as malformed, never dropped.
        assertTrue(refused(json.replaceFirst("\"regulars\":\\{", "\"regulars\":{\"meena\":{},")
                .replace("{},}", "{}}")).getMessage().contains("a regular's last deal"));
        assertTrue(refused(json.replace("\"starterLot\":null", "\"starterLot\":{}")).getMessage()
                .contains("day.starterLot"));
        assertTrue(refused(json.replace("\"loan\":null", "\"loan\":{\"principal\":100}")).getMessage()
                .contains("player.loan"));
        assertTrue(refused(json.replace("\"reveal\":null", "\"reveal\":{}")).getMessage().contains("day.reveal"));
        assertTrue(refused(json.replace("\"auction\":null", "\"auction\":{}")).getMessage().contains("day.auction"));
    }

    @Test
    void aNewerFormatNeedsAMigration() {
        String json = Saves.json(richSave()).replace("\"formatVersion\":" + SaveFormat.CURRENT,
                "\"formatVersion\":" + (SaveFormat.CURRENT + 1));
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

    /**
     * DR20: a fake stays the same fake through a save, its giveaway clue with it: the con artist's item while he
     * haggles, then in the godown once it's bought. Every customer comes each day (DR40), so he comes on Day 1.
     */
    @Test
    void aFakesGiveawaySurvivesTheSave_offeredAndBought() throws SaveFormatException {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        for (int customer = 0; customer < 40; customer++) {
            Visit visit = Play.haggling(sink);
            if (visit != null && "smooth_talker".equals(visit.customerTypeId())) {
                byte[] save = sink.last();
                String giveaway = visit.brings().giveawayClueId();
                assertNotNull(giveaway, "the con artist's item is a fake");
                assertNotNull(Saves.pack().item(visit.itemDefId()).clue(giveaway), "one of its own clues");
                assertArrayEquals(save, codec.encode(codec.decode(save)));
                assertTrue(game.haggle().current().haggle().acceptAvailable(), "the cash covers his price");
                Play.accept(game);
                GameState bought = codec.decode(sink.last());
                OwnedItem fake = bought.godown().items().get(bought.godown().items().size() - 1);
                assertEquals(visit.itemDefId(), fake.itemDefId());
                assertEquals(giveaway, fake.giveawayClueId(), "the same giveaway, fixed when it was made");
                assertArrayEquals(sink.last(), codec.encode(bought));
                return;
            }
            if (visit != null) {
                Play.leave(game);
            }
            Play.next(game);
        }
        throw new AssertionError("the con artist never came in 40 customers");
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

    private static byte[] v1Fixture() throws IOException {
        return resource("/saves/v1.json");
    }

    /** A deal's result showing and a buyer waiting with their item: the save other tests change one thing in. */
    static byte[] resultShowing() throws IOException {
        return resource("/states/result-showing.json");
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
