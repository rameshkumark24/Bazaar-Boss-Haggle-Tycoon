package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveCodec;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The stall and the market day (PRD F6, DR40; Phase 14): the player chooses whom to serve from a line of up to
 * three, closes early or plays the day out, and the day ends into the evening; the next morning opens again. A
 * waiting buyer whose item has gone is turned away kindly as they're served (HE-7). Every command is refused on a
 * stale turn (IN-1) and outside its phase.
 */
class StallCommandsTest {

    private static final ContentPack PACK = Saves.pack();

    private RecordingSink sink = new RecordingSink();

    @Test
    void afterTheFirstCustomer_theStallTrades_withThreeWaiting() {
        Game game = atTheStall(42);
        StallStep stall = game.stall().current();
        assertEquals(DayPhase.TRADING, stall.phase());
        assertEquals(1, stall.dayNumber());
        assertEquals(3, stall.waiting().size(), "Day 1 plans 5–8, and three wait at once (DR40)");
        assertTrue(stall.canClose());
        assertFalse(stall.haggling());
    }

    /** F6 AC3: the player chooses whom to serve; the third in line is served first. */
    @Test
    void theStallServesWhomThePlayerChooses() {
        Game game = atTheStall(42);
        long third = game.stall().current().waiting().get(2).visitId();
        assertTrue(game.stall().serve(game.turn(), third).isOk());
        assertFalse(game.atStall());
        assertEquals(third, game.haggle().current().haggle().visitId());
        assertEquals(2, Play.state(sink).day().waiting().size());
    }

    /** IN-1 and the phases: a stale tap, a tap outside its phase, or on nobody, is refused and changes nothing. */
    @Test
    void staleOrWrongTaps_areRefused_andChangeNothing() {
        Game game = atTheStall(42);
        TurnRef seen = game.turn();
        long first = game.stall().current().waiting().get(0).visitId();
        long second = game.stall().current().waiting().get(1).visitId();
        assertTrue(game.stall().serve(seen, first).isOk());
        int commits = sink.commits();
        assertEquals(Rejected.STALE_TURN, game.stall().serve(seen, second).reason());
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().serve(game.turn(), second).reason(), "mid-haggle");
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().closeForTheDay(game.turn()).reason(), "mid-haggle");
        assertEquals(commits, sink.commits());
        Play.leave(game);
        assertTrue(game.haggle().continueToNext(game.turn()).isOk());
        commits = sink.commits();
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().serve(game.turn(), 999_999).reason(), "nobody by that id");
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().serve(game.turn(), first).reason(), "served already");
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().openStall(game.turn()).reason(), "open already");
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().startNextDay(game.turn()).reason(), "the day isn't over");
        assertEquals(commits, sink.commits());
    }

    /**
     * Close for the day (DR40; F6 AC3): those waiting leave quietly, with no reputation change, and the items the
     * buyers among them held are free again. The day's customers, deals and plan are cleared, and it counts as
     * finished.
     */
    @Test
    void closingForTheDay_sendsTheLineHomeQuietly() {
        Game game = null;
        for (long seed = 1; seed <= 50 && game == null; seed++) {
            sink = new RecordingSink();
            Game candidate = atTheStall(seed);
            if (waitingBuyer(Play.state(sink)) != null) {
                game = candidate;
            }
        }
        assertNotNull(game, "a buyer waits at the stall after the first purchase, on some seed");
        GameState before = Play.state(sink);
        assertTrue(anyReserved(before), "the waiting buyer holds their item");
        StallStep closed = game.stall().closeForTheDay(game.turn()).view();
        assertEquals(DayPhase.EVENING, closed.phase());
        assertTrue(closed.waiting().isEmpty());
        GameState after = Play.state(sink);
        assertEquals(before.player().reputation(), after.player().reputation());
        assertFalse(anyReserved(after), "every item is free again");
        assertTrue(after.day().visits().isEmpty() && after.day().deals().isEmpty() && after.day().toCome().isEmpty());
        assertEquals(1, after.stats().gameDaysFinished());
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().closeForTheDay(game.turn()).reason(), "closed already");
    }

    /**
     * The day ends after its last customer, at Continue (DR40), never with a result still showing (LC-3). The
     * evening is the same day; Start Day 2 is the next morning, with bohni back, and opening brings the line.
     * Every customer is left here, so the stall holds nothing, and a busy shopper, who only buys, doesn't come:
     * the day has 4–8, not 5–8.
     */
    @Test
    void aDayEnds_afterItsLastCustomer_andTheNextMorningOpensAgain() {
        Game game = Saves.newGame(42, sink);
        int customers = 0;
        StallStep stall;
        do {
            Play.leave(game);
            stall = game.haggle().continueToNext(game.turn()).view();
            customers++;
            assertTrue(customers <= 8, "a day plans at most 8");
            if (stall.phase() == DayPhase.TRADING) {
                assertTrue(game.stall().serve(game.turn(), stall.waiting().get(0).visitId()).isOk());
            }
        } while (stall.phase() == DayPhase.TRADING);
        assertEquals(DayPhase.EVENING, stall.phase());
        assertTrue(customers >= 4, customers + " customers");
        GameState evening = Play.state(sink);
        assertEquals(1, evening.player().dayNumber());
        assertEquals(1, evening.stats().gameDaysFinished());
        assertTrue(evening.owed().isEmpty() && evening.day().visits().isEmpty());
        StallStep morning = game.stall().startNextDay(game.turn()).view();
        assertEquals(DayPhase.MORNING, morning.phase());
        assertEquals(2, morning.dayNumber());
        assertTrue(morning.waiting().isEmpty());
        assertFalse(Play.state(sink).day().bohniDone());
        assertEquals(2, Play.state(sink).stats().gameDaysStarted());
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().startNextDay(game.turn()).reason(), "started already");
        StallStep open = game.stall().openStall(game.turn()).view();
        assertEquals(DayPhase.TRADING, open.phase());
        assertTrue(!open.waiting().isEmpty() && open.waiting().size() <= 3, open.waiting().size() + " waiting");
    }

    /**
     * The day's deals feed the best deal ever as it ends (TRD §4.8): the sale with the highest profit, the earlier
     * on a tie. Purchases have no profit, and never count.
     */
    @Test
    void theDaysBestSale_becomesTheBestDealEver() {
        int sold = 0;
        for (long seed = 1; seed <= 20; seed++) {
            sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            List<DealRecord> deals = new ArrayList<>();
            for (int customers = 0; customers < 9 && !game.atStall(); customers++) {
                if (game.haggle().current().haggle().acceptAvailable()) {
                    Play.accept(game);
                } else {
                    Play.leave(game);
                }
                deals = Play.state(sink).day().deals();
                StallStep stall = game.haggle().continueToNext(game.turn()).view();
                if (stall.phase() == DayPhase.TRADING) {
                    game.stall().serve(game.turn(), stall.waiting().get(0).visitId());
                }
            }
            assertEquals(DayPhase.EVENING, game.stall().current().phase(), "seed " + seed);
            DealRecord best = null;
            for (DealRecord deal : deals) {
                if (deal.profit() != null && (best == null || deal.profit() > best.profit())) {
                    best = deal;
                }
            }
            DealRecord ever = Play.state(sink).records().bestDealEver();
            if (best == null) {
                assertNull(ever, "seed " + seed + ": nothing sold");
            } else {
                sold++;
                assertNotNull(ever, "seed " + seed);
                assertEquals(best.seq(), ever.seq(), "seed " + seed);
                assertEquals(Direction.BUYS, ever.direction(), "seed " + seed + ": a sale, so the customer bought");
            }
        }
        assertTrue(sold > 5, sold + " of 20 seeds sold something on Day 1");
    }

    /**
     * Items move on and off display from the stall (F6 AC2; Phase 14's owner decision): a taken-off item waits in
     * the godown, an empty slot takes it, and an occupied slot doesn't. An item a waiting buyer holds stays.
     */
    @Test
    void itemsMoveOnAndOffDisplay_butAHeldOneStays() {
        Game game = Saves.newGame(42, sink);
        Play.accept(game);
        StallStep stall = game.haggle().continueToNext(game.turn()).view();
        StallStep.Item bought = stall.slots().get(0).item();
        assertNotNull(bought, "what the player buys goes on display by itself");
        if (bought.spokenFor()) {
            assertEquals(Rejected.NOT_AVAILABLE, game.stall().takeOffDisplay(game.turn(), bought.itemId()).reason());
            game.stall().closeForTheDay(game.turn());
        }
        StallStep off = game.stall().takeOffDisplay(game.turn(), bought.itemId()).view();
        assertNull(off.slots().get(0).item());
        assertEquals(bought.itemId(), off.offDisplay().get(0).itemId());
        StallStep on = game.stall().putOnDisplay(game.turn(), bought.itemId(), 3).view();
        assertEquals(bought.itemId(), on.slots().get(3).item().itemId());
        assertTrue(on.offDisplay().isEmpty());
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().putOnDisplay(game.turn(), bought.itemId(), 4).reason(),
                "the stall has 4 slots");
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().takeOffDisplay(game.turn(), 999_999).reason());
        assertEquals(3, Play.state(sink).godown().find(bought.itemId()).displaySlot().intValue());
    }

    /**
     * HE-7, as EDGE-CASES §HE-7 reproduces it: two buyers want item X; the first buys it, then the second is
     * served. They leave quietly, with a line and no reputation change, and the stall goes on.
     */
    @Test
    void he7_aWaitingBuyerWhoseItemWasSold_leavesQuietly() {
        sink = new RecordingSink();
        Game first = Saves.newGame(1, sink);
        assertTrue(Play.untilABuyer(first, sink, 30));
        GameState state = Play.state(sink);
        Visit buyer = Play.haggling(sink);
        assertTrue(state.day().waiting().size() <= 2, "room in the line for one more");
        long second = queueBuyerFor(state, state.godown().find(buyer.wantsItemId()));
        RecordingSink after = new RecordingSink();
        Game game = Saves.resume(new SaveCodec().encode(state), after);
        assertTrue(game.haggle().accept(game.turn()).isOk(), "the first buyer buys X");
        assertNull(Play.state(after).godown().find(buyer.wantsItemId()), "X is sold");
        game.haggle().continueToNext(game.turn());
        int reputation = Play.state(after).player().reputation();
        StallStep served = game.stall().serve(game.turn(), second).view();
        assertEquals(LineId.STALL_CUSTOMER_LEFT, served.noticeLineId());
        assertTrue(game.atStall(), "no haggle opens over an item that's gone");
        GameState left = Play.state(after);
        assertEquals(VisitStatus.LEFT, left.day().find(second).status());
        assertEquals(reputation, left.player().reputation());
        assertTrue(left.owed().isEmpty(), "no Lesson: they never haggled");
    }

    /**
     * HE-7's other half: a buyer whose item another buyer holds asks for another on display in the same category,
     * and holds it; with none, they leave quietly too.
     */
    @Test
    void he7_aWaitingBuyerWhoseItemAnotherHolds_asksForAnotherLikeIt_orLeaves() {
        for (boolean another : new boolean[] {true, false}) {
            sink = new RecordingSink();
            Game game = null;
            for (long seed = 1; seed <= 50 && game == null; seed++) {
                sink = new RecordingSink();
                Game candidate = atTheStall(seed);
                if (waitingBuyer(Play.state(sink)) != null) {
                    game = candidate;
                }
            }
            assertNotNull(game);
            GameState state = Play.state(sink);
            Visit holder = waitingBuyer(state);
            OwnedItem x = state.godown().find(holder.wantsItemId());
            for (Visit waiting : state.day().waiting()) {
                if (waiting != holder && state.day().waiting().size() >= 3) {
                    waiting.leaveQuietly();
                }
            }
            long second = queueBuyerFor(state, x);
            Long like = null;
            if (another) {
                like = state.takeId();
                state.godown().add(new OwnedItem(like, x.itemDefId(), x.condition(), x.giveawayClueId(),
                        Collections.<String>emptyList(), x.paid(), 1, freeSlot(state), null));
            }
            RecordingSink after = new RecordingSink();
            Game resumed = Saves.resume(new SaveCodec().encode(state), after);
            StallStep served = resumed.stall().serve(resumed.turn(), second).view();
            GameState now = Play.state(after);
            assertEquals(holder.id(), now.godown().find(x.id()).reservedByVisit().longValue(), "X stays the holder's");
            if (another) {
                assertNull(served.noticeLineId());
                assertFalse(resumed.atStall());
                assertEquals(second, resumed.haggle().current().haggle().visitId());
                OwnedItem asked = now.godown().find(now.day().find(second).wantsItemId());
                assertTrue(asked.id() != x.id() && asked.displaySlot() != null, "another item, on display");
                assertEquals(PACK.item(x.itemDefId()).categoryId(), PACK.item(asked.itemDefId()).categoryId());
                assertEquals(Long.valueOf(second), asked.reservedByVisit());
                assertEquals(asked.itemDefId(), resumed.haggle().current().haggle().itemDefId());
                assertNotNull(like);
            } else {
                assertEquals(LineId.STALL_CUSTOMER_LEFT, served.noticeLineId());
                assertEquals(VisitStatus.LEFT, now.day().find(second).status());
            }
        }
    }

    /** A new game on this seed, its first customer bought from, and back at the stall. */
    private Game atTheStall(long seed) {
        Game game = Saves.newGame(seed, sink);
        if (game.haggle().current().haggle().acceptAvailable()) {
            Play.accept(game);
        } else {
            Play.leave(game);
        }
        assertTrue(game.haggle().continueToNext(game.turn()).isOk());
        assertTrue(game.atStall());
        return game;
    }

    private static Visit waitingBuyer(GameState state) {
        for (Visit visit : state.day().waiting()) {
            if (visit.direction() == Direction.BUYS) {
                return visit;
            }
        }
        return null;
    }

    private static boolean anyReserved(GameState state) {
        for (OwnedItem item : state.godown().items()) {
            if (item.reserved()) {
                return true;
            }
        }
        return false;
    }

    /** Puts a second buyer for this item at the back of the line, holding nothing: two want one item. */
    private static long queueBuyerFor(GameState state, OwnedItem item) {
        CustomerTypeDef type = PACK.customerType("shrewd_trader");
        Visit visit = VisitFactory.buyer(state.takeId(), type, PACK.personality(type.personalityId()),
                PACK.item(item.itemDefId()), item.condition(), item.id(), PACK.tuning(), PACK.steps(), state.rng(),
                state.player().reputation(), false);
        state.day().queue(visit);
        return visit.id();
    }

    private static int freeSlot(GameState state) {
        Set<Integer> taken = new HashSet<>();
        for (OwnedItem item : state.godown().items()) {
            if (item.displaySlot() != null) {
                taken.add(item.displaySlot());
            }
        }
        for (int slot = 0; slot < PACK.tuning().stall().displaySlots(); slot++) {
            if (!taken.contains(slot)) {
                return slot;
            }
        }
        throw new AssertionError("the stall has no empty slot");
    }
}
