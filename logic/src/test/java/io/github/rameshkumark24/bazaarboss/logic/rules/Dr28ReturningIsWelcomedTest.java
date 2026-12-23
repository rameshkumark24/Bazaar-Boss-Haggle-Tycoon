package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Rarity;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLot;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLotView;
import io.github.rameshkumark24.bazaarboss.logic.day.WelcomeBack;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.game.TurnRef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Days;
import io.github.rameshkumark24.bazaarboss.logic.testing.FakeClock;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** DR28: returning is welcomed, never punished (PRD F6 AC5, AC6; EDGE-CASES TC-2, LC-7). */
class Dr28ReturningIsWelcomedTest {

    private static final ContentPack PACK = Packs.slice();
    private static final int GAP = PACK.tuning().comeBack().welcomeGapDays();

    private final RecordingSink sink = new RecordingSink();

    @Test
    void dr28_afterTheGap_aCheapStarterLotWaits_andOneDayLessBringsNothing() {
        FakeClock clock = FakeClock.sliceDay();
        Game game = Days.morning(1, clock, sink);
        game.comeBack().noteDay(Days.forward(clock, GAP - 1));
        assertNull(game.stall().current().starterLot(), "two days away isn't a gap");
        game.comeBack().noteDay(Days.forward(clock, GAP));
        StarterLotView lot = game.stall().current().starterLot();
        assertNotNull(lot);
        assertTrue(lot.opensByItself());
        assertEquals(PACK.tuning().comeBack().starterItems(), lot.items().size());
    }

    /** TC-2: a new player has just arrived, on whatever day the phone says. Nobody welcomes them back. */
    @Test
    void tc02_aNewGame_isNoReturn() {
        for (long start : new long[] {0, FakeClock.SLICE_DAY_UTC_MS}) {
            FakeClock clock = new FakeClock(start, FakeClock.IST_MS);
            Game game = Game.newGame(PACK, clock, sink, 2, Saves.VERSION_CODE);
            game.comeBack().noteDay(clock);
            Play.leave(game);
            game.haggle().continueToNext(game.turn());
            assertNull(game.stall().current().starterLot());
            assertNull(Play.state(sink).day().starterLot());
        }
    }

    /** Away for weeks: nothing has changed but the lot (F6 AC5). No timers, no decay, no lost stock. */
    @Test
    void dr28_nothingElseChanges_howeverLongTheGap() {
        FakeClock clock = FakeClock.sliceDay();
        Game game = Days.morning(3, clock, sink);
        GameState before = Play.state(sink);
        game.comeBack().noteDay(Days.forward(clock, 400));
        assertTrue(game.comeBack().putOffStarterLot(game.turn()).isOk());
        GameState after = Play.state(sink);
        assertEquals(before.player().cash(), after.player().cash());
        assertEquals(before.player().reputation(), after.player().reputation());
        assertEquals(before.player().dayNumber(), after.player().dayNumber());
        assertEquals(before.godown().items().size(), after.godown().items().size());
        assertEquals(before.day().phase(), after.day().phase());
    }

    /** Taken: paid for once, all of it in the godown at its share of the price, on display where a slot is free. */
    @Test
    void dr28_taken_itsPaidForOnce_andIsInTheGodown() {
        FakeClock clock = FakeClock.sliceDay();
        Game game = Days.morning(4, clock, sink);
        game.comeBack().noteDay(Days.forward(clock, GAP));
        GameState before = Play.state(sink);
        StarterLotView lot = game.stall().current().starterLot();
        TurnRef turn = game.turn();
        Outcome<StallStep> taken = game.comeBack().takeStarterLot(turn);
        assertTrue(taken.isOk());
        assertEquals(LineId.STALL_STARTER_LOT_TAKEN, taken.view().noticeLineId());
        assertNull(taken.view().starterLot());
        GameState after = Play.state(sink);
        assertEquals(before.player().cash() - lot.price(), after.player().cash());
        assertEquals(before.godown().items().size() + lot.items().size(), after.godown().items().size());
        long paid = 0;
        for (OwnedItem item : after.godown().items().subList(before.godown().items().size(),
                after.godown().items().size())) {
            paid += item.paid();
            assertFalse(item.fake());
            assertTrue(after.records().discovered().contains(item.itemDefId()), "found (F4 AC4)");
        }
        assertEquals(lot.price(), paid, "the shares are the price exactly");
        assertEquals(Rejected.STALE_TURN, game.comeBack().takeStarterLot(turn).reason());
        assertEquals(Rejected.NOT_AVAILABLE, game.comeBack().takeStarterLot(game.turn()).reason());
        // And once a return: the same day brings no other, and neither does the next.
        game.comeBack().noteDay(clock);
        game.comeBack().noteDay(Days.forward(clock, 1));
        assertNull(game.stall().current().starterLot());
    }

    /** "Not now" keeps it: it never opens by itself again, and it's still there days, and restarts, later. */
    @Test
    void dr28_notNow_keepsTheLot_andItNeverOpensByItselfAgain() {
        FakeClock clock = FakeClock.sliceDay();
        Game game = Days.morning(5, clock, sink);
        game.comeBack().noteDay(Days.forward(clock, GAP));
        long price = game.stall().current().starterLot().price();
        assertTrue(game.comeBack().putOffStarterLot(game.turn()).isOk());
        game.stall().openStall(game.turn());
        game.stall().closeForTheDay(game.turn());
        game.stall().startNextDay(game.turn());
        Game later = Saves.resume(sink.last(), sink);
        later.comeBack().noteDay(Days.forward(clock, GAP));
        StarterLotView lot = later.stall().current().starterLot();
        assertEquals(price, lot.price(), "the same lot, not a second one");
        assertFalse(lot.opensByItself());
        assertTrue(later.comeBack().takeStarterLot(later.turn()).isOk());
    }

    /** Killed before anything was saved: the next launch finds the same gap, and the same lot at the same price. */
    @Test
    void dr28_aKillBeforeTheNextSave_findsTheSameLot() {
        FakeClock clock = FakeClock.sliceDay();
        Days.morning(6, clock, sink);
        byte[] saved = sink.last();
        Days.forward(clock, GAP);
        StarterLotView[] lots = new StarterLotView[2];
        for (int i = 0; i < 2; i++) {
            Game game = Saves.resume(saved, new RecordingSink());
            game.comeBack().noteDay(clock);
            lots[i] = game.stall().current().starterLot();
        }
        assertEquals(lots[0].price(), lots[1].price());
        for (int i = 0; i < lots[0].items().size(); i++) {
            assertEquals(lots[0].items().get(i).itemLineId(), lots[1].items().get(i).itemLineId());
        }
    }

    /** Too little cash, or no room: it can't be taken yet, nothing changes, and it waits (DR2, HE-8). */
    @Test
    void dr28_withoutTheCashOrTheRoom_itWaits() {
        FakeClock clock = FakeClock.sliceDay();
        Days.morning(7, clock, sink);
        String json = Saves.json(sink.last());
        Game poor = Saves.resume(Saves.withJson(json.replaceFirst("\"cash\":\\d+", "\"cash\":10")), sink);
        poor.comeBack().noteDay(Days.forward(clock, GAP));
        assertFalse(poor.stall().current().starterLot().affordable());
        assertEquals(Rejected.OVER_CASH, poor.comeBack().takeStarterLot(poor.turn()).reason());
        assertNotNull(poor.stall().current().starterLot());
        Game full = Saves.resume(Saves.withStockOf(Saves.withJson(json), PACK.tuning().godownLimit()), sink);
        full.comeBack().noteDay(clock);
        assertTrue(full.stall().current().starterLot().godownFull());
        assertEquals(Rejected.GODOWN_FULL, full.comeBack().takeStarterLot(full.turn()).reason());
    }

    /** Always a good start and never a scrap machine (HE-2): common, genuine, different, cheap, and worth selling. */
    @Test
    void dr28_theLotIsCheapAndGenuine_andScrappingItLoses() {
        for (long seed = 1; seed <= 2_000; seed++) {
            StarterLot lot = WelcomeBack.lot(PACK, Rng.seeded(seed));
            Set<String> kinds = new HashSet<>();
            long worth = 0;
            long scrap = 0;
            for (OfferedItem item : lot.items()) {
                ItemDef def = PACK.item(item.itemDefId());
                assertEquals(Rarity.COMMON, def.rarity());
                assertFalse(item.fake());
                assertTrue(kinds.add(def.id()), "no two the same");
                worth += VisitFactory.worth(def, item.condition(), PACK.tuning());
                scrap += def.scrapValue();
            }
            assertTrue(lot.price() > scrap, "seed " + seed + ": ₹" + lot.price() + " against ₹" + scrap + " of scrap");
            assertTrue(lot.price() * 2 <= worth, "seed " + seed + ": ₹" + lot.price() + " for ₹" + worth);
        }
    }
}
