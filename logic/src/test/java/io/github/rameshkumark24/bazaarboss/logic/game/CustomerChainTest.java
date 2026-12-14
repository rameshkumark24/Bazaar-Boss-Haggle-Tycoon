package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.NextCustomerView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The customer chain (PRD F2; decision E): after each result the next customer comes, a seller or a buyer, with
 * cash and stock carried over. What the player buys goes into the godown; a buyer wants one of its items, held
 * for them while they haggle. The stall's real queue is Phase 14.
 */
class CustomerChainTest {

    private static final int SEEDS = 30;

    @Test
    void aPurchaseGoesIntoTheGodown_atWhatItCost() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        Visit seller = Play.haggling(sink);
        DealResult deal = game.haggle().accept(game.turn()).view().deal();
        GameState state = Play.state(sink);
        assertEquals(1, state.godown().items().size());
        OwnedItem item = state.godown().items().get(0);
        assertEquals(seller.itemDefId(), item.itemDefId());
        assertEquals(seller.brings().condition(), item.condition());
        assertEquals(deal.price(), item.paid());
        assertEquals(1, item.acquiredDay());
        // Free, unless the next customer, already waiting, is a buyer who wants it (Phase 12a).
        assertTrue(!item.reserved() || item.reservedByVisit() == state.day().waiting().id());
        assertEquals(2_500 - deal.price(), state.player().cash());
    }

    /**
     * F2 AC13 (Phase 12a): the next customer is drawn as a haggle ends, so the result says who comes next, buying
     * or selling, and Continue serves exactly them.
     */
    @Test
    void theResultSaysWhoComesNext_andContinueServesThem() {
        ContentPack pack = Saves.pack();
        for (long seed = 1; seed <= SEEDS; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            for (int i = 0; i < 8; i++) {
                if (game.haggle().current().haggle().acceptAvailable()) {
                    Play.accept(game);
                } else {
                    Play.leave(game);
                }
                NextCustomerView next = game.haggle().current().next();
                Visit waiting = Play.state(sink).day().waiting();
                assertEquals(pack.customerType(waiting.customerTypeId()).nameLineId(), next.customerLineId());
                assertEquals(waiting.direction() == Direction.SELLS, next.selling(), "seed " + seed);
                Play.next(game);
                assertEquals(waiting.id(), Play.haggling(sink).id(), "seed " + seed);
            }
        }
    }

    @Test
    void withNoStock_theNextCustomerSells() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            for (int i = 0; i < 5; i++) {
                Play.leave(game);
                Play.next(game);
                assertEquals(Direction.SELLS, Play.haggling(sink).direction(), "seed " + seed);
            }
        }
    }

    @Test
    void withStock_aBuyerComes_forAnItemTheStallHolds_heldForThemWhileTheyHaggle() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            assertTrue(Play.untilABuyer(game, sink, 30), "seed " + seed);
            GameState state = Play.state(sink);
            Visit buyer = Play.haggling(sink);
            OwnedItem wanted = state.godown().find(buyer.wantsItemId());
            assertNotNull(wanted, "seed " + seed);
            assertEquals(Long.valueOf(buyer.id()), wanted.reservedByVisit());
            for (OwnedItem other : state.godown().items()) {
                assertTrue(other == wanted || !other.reserved(), "only the buyer's item is held");
            }
            HaggleView view = game.haggle().current().haggle();
            assertFalse(view.buying());
            assertEquals(wanted.itemDefId(), view.itemDefId());
            assertEquals(wanted.condition(), view.condition());
        }
    }

    @Test
    void aSale_paysTheCash_takesTheItemOut_andShowsTheProfit() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            assertTrue(Play.untilABuyer(game, sink, 30));
            GameState before = Play.state(sink);
            Visit buyer = Play.haggling(sink);
            OwnedItem item = before.godown().item(buyer.wantsItemId());
            DealResult deal = game.haggle().accept(game.turn()).view().deal();
            GameState after = Play.state(sink);
            assertFalse(deal.bought());
            assertEquals(before.player().cash() + deal.price(), after.player().cash(), "seed " + seed);
            assertNull(after.godown().find(item.id()));
            assertEquals(before.godown().items().size() - 1, after.godown().items().size());
            assertEquals(item.paid(), deal.costBasis());
            assertEquals(Long.valueOf(deal.price() - item.paid()), deal.profit());
            DealRecord record = after.day().deals().get(after.day().deals().size() - 1);
            assertEquals(Direction.BUYS, record.direction());
            assertEquals(item.itemDefId(), record.itemDefId());
        }
    }

    @Test
    void aBuyerWhoLeaves_freesTheItemForTheNext() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            assertTrue(Play.untilABuyer(game, sink, 30));
            long wanted = Play.haggling(sink).wantsItemId();
            long cash = Play.state(sink).player().cash();
            Play.leave(game);
            GameState state = Play.state(sink);
            assertNotNull(game.haggle().current().walkedAway());
            // Freed: free, unless the next customer, already waiting, is a buyer who wants it (Phase 12a).
            OwnedItem freed = state.godown().item(wanted);
            assertTrue(!freed.reserved() || freed.reservedByVisit() == state.day().waiting().id(), "seed " + seed);
            assertTrue(freed.reservedByVisit() == null || state.day().waiting().wantsItemId() == wanted);
            assertEquals(cash, state.player().cash());
        }
    }

    /**
     * Each customer's face is drawn from their own visit, never from their personality (F3 AC4): the view's look
     * seed is the visit's id, so two customers of one type look different, and the face is a woman's exactly
     * when the type is.
     */
    @Test
    void eachCustomersLook_comesFromTheirVisit_andTheirTypesGender() {
        ContentPack pack = Packs.slice();
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(5, sink);
        Set<Long> seeds = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            Visit visit = Play.haggling(sink);
            HaggleView view = game.haggle().current().haggle();
            assertEquals(visit.id(), view.lookSeed());
            assertTrue(seeds.add(view.lookSeed()), "a new face for each visit");
            assertEquals(pack.customerType(visit.customerTypeId()).gender() == Gender.FEMALE,
                    view.customerIsWoman(), visit.customerTypeId());
            Play.leave(game);
            Play.next(game);
        }
    }

    /** A restart mid-sale: the same buyer, the same item held, and the same answers (LC-3). */
    @Test
    void aRestartMidSale_resumesTheSameSale() {
        for (long seed = 1; seed <= 10; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            assertTrue(Play.untilABuyer(game, sink, 30));
            byte[] saved = sink.last();
            RecordingSink after = new RecordingSink();
            Game resumed = Saves.resume(saved, after);
            HaggleView before = game.haggle().current().haggle();
            HaggleView now = resumed.haggle().current().haggle();
            assertEquals(before.itemDefId(), now.itemDefId());
            assertEquals(before.priceOnTable(), now.priceOnTable());
            assertEquals(game.haggle().accept(game.turn()).view().deal().price(),
                    resumed.haggle().accept(resumed.turn()).view().deal().price());
            assertEquals(Saves.json(sink.last()), Saves.json(after.last()), "seed " + seed);
        }
    }
}
