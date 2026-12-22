package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ClueDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveCodec;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Inspect mid-haggle, through the game's commands (PRD F4; Q4, decided 2026-12-15): one clue a look, for a point
 * of the customer's patience; the last point ends the haggle with its Lesson (HE-12); a fake shows a genuine one's
 * price until its giveaway is found, then its scrap value (DR21); a found-out fake sold above its scrap value is
 * bad faith (DR22); and "Found X of 40" counts each kind once (F4 AC4).
 */
class InspectTest {

    private static final ContentPack PACK = Saves.pack();
    private static final String CON_ARTIST = "smooth_talker";

    private RecordingSink sink;

    @Test
    void eachLook_findsTheNextClue_forAPointOfPatience_andMovesNothingElse() {
        Game game = atTheConArtist(42);
        Visit visit = Play.haggling(sink);
        ItemDef item = PACK.item(visit.itemDefId());
        String giveaway = visit.brings().giveawayClueId();
        assertNotNull(giveaway, "the con artist's item is a fake (F3)");
        HaggleView before = game.haggle().current().haggle();
        assertFalse(before.knownFake());
        assertEquals(VisitFactory.worth(item, before.condition(), PACK.tuning()), before.marketPrice(),
                "a genuine one's price until it's found out");
        assertTrue(before.inspectAvailable());
        assertEquals(1, before.inspect().patienceCost());
        boolean givenAway = false;
        for (int look = 1; look <= item.clues().size(); look++) {
            int commits = sink.commits();
            Outcome<HaggleStep> outcome = game.haggle().inspect(game.turn());
            assertTrue(outcome.isOk(), () -> String.valueOf(outcome.reason()));
            assertEquals(commits + 1, sink.commits(), "one commit a look");
            HaggleView view = outcome.view().haggle();
            ClueDef clue = item.clues().get(look - 1);
            InspectView.Row row = view.inspect().rows().get(look - 1);
            assertEquals(look, view.inspect().found());
            assertTrue(row.found());
            givenAway |= clue.id().equals(giveaway);
            assertEquals(clue.id().equals(giveaway) ? clue.fakeLineId() : clue.genuineLineId(), row.lineId());
            assertEquals(before.patience() - look, view.patience(), "a point of patience a look (Q4)");
            assertEquals(before.priceOnTable(), view.priceOnTable());
            assertEquals(before.mood(), view.mood());
            assertEquals(before.offers().size(), view.offers().size(), "a look isn't an offer");
            assertEquals(givenAway, view.knownFake(), "a fake shows once its giveaway is found, not before");
            assertEquals(givenAway ? item.scrapValue() : before.marketPrice(), view.marketPrice());
        }
        assertTrue(givenAway, "a fake always has a clue that gives it away (DR21)");
        int commits = sink.commits();
        TurnRef turn = game.turn();
        assertEquals(Rejected.NOT_AVAILABLE, game.haggle().inspect(turn).reason(), "every clue is found");
        assertFalse(game.haggle().current().haggle().inspectAvailable());
        assertEquals(commits, sink.commits(), "a refusal commits nothing");
        assertEquals(Rejected.STALE_TURN, game.haggle().inspect(new TurnRef(turn.value() - 1)).reason());
        GameState saved = Play.state(sink);
        assertEquals(item.clues().size(), saved.day().visit(visit.id()).brings().cluesSeen().size(),
                "what was found is saved");
    }

    @Test
    void aFoundOutFake_boughtFromTheConArtist_comparesWithItsScrapValue_andKeepsItsCluesInTheGodown() {
        Game game = atTheConArtist(42);
        Visit visit = Play.haggling(sink);
        ItemDef item = PACK.item(visit.itemDefId());
        while (game.haggle().current().haggle().inspectAvailable()) {
            game.haggle().inspect(game.turn());
        }
        assertTrue(game.haggle().current().haggle().acceptAvailable(), "the cash covers his price");
        DealResult deal = game.haggle().accept(game.turn()).view().deal();
        assertTrue(deal.knownFake());
        assertEquals(item.scrapValue(), deal.marketPrice(), "the card compares with a fake's worth");
        assertEquals(1, deal.reputationDelta(), "buying a fake is a fair deal");
        GameState saved = Play.state(sink);
        OwnedItem bought = saved.godown().items().get(saved.godown().items().size() - 1);
        assertTrue(bought.knownFake(), "the clues found come with it");
        assertEquals(item.clues().size(), bought.cluesSeen().size());
        assertTrue(saved.day().deals().get(saved.day().deals().size() - 1).knownFake());
    }

    /** HE-12: the look that takes the last point of patience ends the haggle, with its own Lesson. */
    @Test
    void he12_theLastPointOfPatienceGoesOnALook_andTheCustomerWalksAway() {
        Game game = null;
        Visit rushed = null;
        for (long seed = 1; seed <= 60 && rushed == null; seed++) {
            sink = new RecordingSink();
            game = Saves.newGame(seed, sink);
            game.haggle().accept(game.turn());
            game.haggle().continueToNext(game.turn());
            for (StallStep.Waiting waiting : game.stall().current().waiting()) {
                Visit candidate = Play.state(sink).day().visit(waiting.visitId());
                if (candidate.direction() == Direction.BUYS && candidate.patience() == 1) {
                    rushed = candidate;
                }
            }
        }
        assertNotNull(rushed, "some seed's line holds a buyer with one point of patience: the busy shopper");
        game.stall().serve(game.turn(), rushed.id());
        HaggleView view = game.haggle().current().haggle();
        assertFalse(view.buying(), "the player's own item, inspected while selling");
        assertTrue(view.inspectAvailable(), "the last point can go on a look; the screen says so");
        HaggleStep step = game.haggle().inspect(game.turn()).view();
        WalkedAway lesson = step.walkedAway();
        assertNotNull(lesson, "the haggle has ended");
        assertNull(step.haggle());
        CustomerTypeDef type = PACK.customerType(rushed.customerTypeId());
        assertEquals(type.gender().variant(LineId.LESSON_INSPECTED), lesson.lessonLineId());
        assertEquals(0, lesson.reputationDelta(), "no fault of the player's");
        GameState saved = Play.state(sink);
        assertNull(saved.day().haggle());
        assertNotEquals(Long.valueOf(rushed.id()), saved.godown().find(rushed.wantsItemId()).reservedByVisit(),
                "the buyer who left no longer holds it (a buyer who arrives next may)");
        assertEquals(Rejected.NOT_AVAILABLE, game.haggle().inspect(game.turn()).reason(), "no haggle to look in");
    }

    /** DR22's fake half (the owner, 2026-12-15): a found-out fake sold above its scrap value costs reputation. */
    @Test
    void dr22_aFoundOutFakeSoldAboveItsWorth_isBadFaith_anUnknownOneIsAFairSale() {
        for (boolean known : new boolean[] {true, false}) {
            sink = new RecordingSink();
            Game game = Saves.newGame(42, sink);
            game.haggle().accept(game.turn());
            game.haggle().continueToNext(game.turn());
            GameState state = Play.state(sink);
            ItemDef lamp = PACK.item("brass_lamp");
            String giveaway = lamp.clues().get(2).id();
            List<String> seen = known ? Collections.singletonList(giveaway) : Collections.<String>emptyList();
            OwnedItem fake = new OwnedItem(state.takeId(), lamp.id(), 3, giveaway, seen, 300, 1, freeSlot(state),
                    null);
            state.godown().add(fake);
            for (Visit waiting : state.day().waiting()) {
                waiting.leaveQuietly();
            }
            CustomerTypeDef trader = PACK.customerType("shrewd_trader");
            Visit buyer = VisitFactory.buyer(state.takeId(), trader, PACK.personality(trader.personalityId()), lamp,
                    fake.condition(), fake.id(), PACK.tuning(), PACK.steps(), state.rng(),
                    state.player().reputation(), false);
            state.day().queue(buyer);
            int reputation = state.player().reputation();
            Game resumed = Saves.resume(new SaveCodec().encode(state), sink);
            resumed.stall().serve(resumed.turn(), buyer.id());
            HaggleView view = resumed.haggle().current().haggle();
            assertEquals(known, view.knownFake());
            assertTrue(view.priceOnTable() > lamp.scrapValue(), "the buyer offers a genuine one's price");
            DealResult deal = resumed.haggle().accept(resumed.turn()).view().deal();
            assertEquals(known ? -3 : 1, deal.reputationDelta(), known ? "bad faith (DR22)" : "Q5's, at day end");
            assertEquals(known ? LineId.REPUTATION_SOLD_KNOWN_FAKE : LineId.REPUTATION_FAIR_DEAL,
                    deal.reputationReasonId());
            assertEquals(known, deal.knownFake());
            assertEquals(known ? lamp.scrapValue() : VisitFactory.worth(lamp, 3, PACK.tuning()), deal.marketPrice());
            assertEquals(reputation + (known ? -3 : 1), Play.state(sink).player().reputation());
        }
    }

    /** F4 AC4: a new game has found the lamp; each new kind a haggle opens on counts once, and a restart keeps it. */
    @Test
    void foundXOf40_countsEachKindOnce_asItsHaggleOpens() {
        sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        Set<String> seen = new HashSet<>();
        seen.add("brass_lamp");
        for (int customer = 0; customer < 30; customer++) {
            Visit visit = Play.haggling(sink);
            if (visit != null) {
                GameState state = Play.state(sink);
                seen.add(itemOnTheTable());
                assertEquals(seen.size(), state.records().discovered().size(), "customer " + customer);
                if (game.haggle().current().haggle().acceptAvailable()) {
                    Play.accept(game);
                } else {
                    Play.leave(game);
                }
            }
            game.haggle().continueToNext(game.turn());
            StallStep stall = game.stall().current();
            assertEquals(seen.size(), stall.found());
            assertEquals(40, stall.foundOf());
            Play.toTheNextHaggle(game);
        }
        // The last step opened one more haggle, and its item counts too (until Phase 20 this left it out).
        seen.add(itemOnTheTable());
        assertTrue(seen.size() > 3, "more than a few kinds in 30 customers: " + seen);
        assertEquals(new ArrayList<>(new TreeSet<>(seen)), Play.state(sink).records().discovered(),
                "the save keeps them, sorted");
    }

    /** The kind of item the haggle open now is over. */
    private String itemOnTheTable() {
        Visit visit = Play.haggling(sink);
        return visit.direction() == Direction.SELLS ? visit.itemDefId()
                : Play.state(sink).godown().item(visit.wantsItemId()).itemDefId();
    }

    /** A new game played on to the con artist's haggle, walking away from everyone before him. */
    private Game atTheConArtist(long seed) {
        sink = new RecordingSink();
        Game game = Saves.newGame(seed, sink);
        for (int customer = 0; customer < 40; customer++) {
            Visit visit = Play.haggling(sink);
            if (visit != null && CON_ARTIST.equals(visit.customerTypeId())) {
                return game;
            }
            if (visit != null) {
                Play.leave(game);
            }
            Play.next(game);
        }
        throw new AssertionError("the con artist never came");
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
