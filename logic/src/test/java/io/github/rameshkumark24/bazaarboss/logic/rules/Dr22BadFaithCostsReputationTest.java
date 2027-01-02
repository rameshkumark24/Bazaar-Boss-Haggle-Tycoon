package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.ReputationTuning;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.BadFaith;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Side;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.player.Reputation;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * DR22: bad faith costs reputation (F8 AC1, AC2). In this phase that's an insulting lowball on something a
 * collector loves; selling a known fake joins with Inspect (Phase 15). Fair dealing raises it.
 */
class Dr22BadFaithCostsReputationTest {

    private static final ReputationTuning NUMBERS = Haggles.PACK.tuning().reputation();
    private static final CustomerTypeDef COLLECTOR = Haggles.PACK.customerType("antique_collector");
    private static final long LOWBALL = Haggles.STEPS.next(0);

    @Test
    void dr22_anInsultingLowballOnALovedItem_isBadFaith() {
        Visit collector = Haggles.fromSeed(COLLECTOR, Direction.SELLS, 1);
        assertTrue(Haggles.loves(collector), "the collector loves brass");
        Haggle lowballed = Haggles.opened(collector);
        Haggles.respond(collector, lowballed, LOWBALL);
        assertEquals(LineId.REASON_INSULT_LOVED, lowballed.offers().get(1).reasonId());
        assertTrue(BadFaith.in(collector, lowballed, worth(collector), Haggles.STEPS));
        Visit again = Haggles.fromSeed(COLLECTOR, Direction.SELLS, 1);
        Haggle fair = Haggles.opened(again);
        Haggles.respond(again, fair, Haggles.STEPS.previous(fair.tablePrice()));
        assertFalse(BadFaith.in(again, fair, worth(again), Haggles.STEPS));
    }

    @Test
    void dr22_theSameLowball_onSomeoneWhoDoesntLoveIt_isJustAnInsult() {
        Visit seller = Haggles.sellerFromSeed(1);
        assertFalse(Haggles.loves(seller));
        Haggle haggle = Haggles.opened(seller);
        Haggles.respond(seller, haggle, LOWBALL);
        assertEquals(LineId.REASON_INSULT, haggle.offers().get(1).reasonId());
        assertFalse(BadFaith.in(seller, haggle, worth(seller), Haggles.STEPS));
    }

    /**
     * Phase 30j, on the owner's word: whatever the collector feels about it, an offer at the market price or better
     * is fair, and never costs reputation. They still take it as an insult, so their patience drops as before.
     */
    @Test
    void dr22_anOfferAtTheMarketPriceOrBetter_neverCostsReputation() {
        int insultedAtMarket = 0;
        for (long seed = 1; seed <= 200; seed++) {
            long market = Side.BUYING.roundForPlayer(Haggles.STEPS,
                    worth(Haggles.fromSeed(COLLECTOR, Direction.SELLS, seed)));
            for (long offer : new long[] {market, Haggles.STEPS.next(market), Haggles.STEPS.previous(market)}) {
                Visit collector = Haggles.fromSeed(COLLECTOR, Direction.SELLS, seed);
                Haggle haggle = Haggles.opened(collector);
                if (offer >= haggle.tablePrice()) {
                    continue;
                }
                Haggles.respond(collector, haggle, offer);
                boolean insulted = haggle.offers().size() > 1
                        && LineId.REASON_INSULT_LOVED.equals(haggle.offers().get(1).reasonId());
                assertEquals(insulted && offer < market, BadFaith.in(collector, haggle, worth(collector), Haggles.STEPS),
                        "seed " + seed + ", offering " + offer + " against a market price of " + market);
                insultedAtMarket += insulted && offer >= market ? 1 : 0;
            }
        }
        assertTrue(insultedAtMarket > 0, "some collectors ask so much that the market price insults them");
    }

    /** DR22 names the lowball: asking a collector far too much for a loved item annoys them, nothing more. */
    @Test
    void dr22_askingACollectorTooMuch_isntBadFaith() {
        Visit collector = Haggles.fromSeed(COLLECTOR, Direction.BUYS, 1);
        Haggle haggle = Haggles.opened(collector);
        Haggles.respond(collector, haggle, Haggles.STEPS.ceil(Money.applyBp(haggle.tablePrice(), 50_000)));
        assertEquals(LineId.REASON_INSULT_LOVED, haggle.offers().get(1).reasonId());
        assertFalse(BadFaith.in(collector, haggle, worth(collector), Haggles.STEPS));
    }

    /** F8 AC1, AC2, through the game: the Lesson says by how much and why, and the meter has dropped. */
    @Test
    void f8ac1_ac2_lowballingACollector_costsReputation_andTheResultSaysWhy() {
        int found = 0;
        for (long seed = 1; seed <= 40 && found < 3; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            if (!untilTheCollectorSells(game, sink)) {
                continue;
            }
            found++;
            int before = Play.state(sink).player().reputation();
            HaggleView view = game.haggle().current().haggle();
            HaggleStep step = game.haggle().offer(game.turn(), view.offerMin()).view();
            if (step.haggle() != null) {
                Play.leave(game);
                step = game.haggle().current();
            }
            WalkedAway lesson = step.walkedAway();
            assertNotNull(lesson, "seed " + seed);
            assertEquals(NUMBERS.badFaith(), lesson.reputationDelta(), "seed " + seed);
            assertEquals(LineId.REPUTATION_LOWBALLED_COLLECTOR, lesson.reputationReasonId(), "seed " + seed);
            assertEquals(before + NUMBERS.badFaith(), Play.state(sink).player().reputation(), "seed " + seed);
        }
        assertEquals(3, found, "the collector should sell within 40 seeds' first customers");
    }

    @Test
    void f8ac1_aFairDeal_raisesIt_andTheResultSaysSo() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        DealResult deal = game.haggle().accept(game.turn()).view().deal();
        assertEquals(NUMBERS.fairDeal(), deal.reputationDelta());
        assertEquals(LineId.REPUTATION_FAIR_DEAL, deal.reputationReasonId());
        assertEquals(NUMBERS.start() + NUMBERS.fairDeal(), Play.state(sink).player().reputation());
    }

    @Test
    void walkingAwayInGoodFaith_changesNothing_andSaysNothing() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(3, sink);
        Play.leave(game);
        WalkedAway lesson = game.haggle().current().walkedAway();
        assertEquals(0, lesson.reputationDelta());
        assertNull(lesson.reputationReasonId());
        assertEquals(NUMBERS.start(), Play.state(sink).player().reputation());
    }

    /** At the top a fair deal can't add anything, so the result has no reputation line (F8 AC1: "a deal that changes"). */
    @Test
    void atTheTop_aFairDealHasNoReputationLine() {
        RecordingSink sink = new RecordingSink();
        Saves.newGame(42, sink);
        String json = Saves.json(sink.last()).replace("\"reputation\":" + NUMBERS.start() + ",", "\"reputation\":100,");
        RecordingSink after = new RecordingSink();
        Game game = Saves.resume(Saves.withJson(json), after);
        DealResult deal = game.haggle().accept(game.turn()).view().deal();
        assertEquals(0, deal.reputationDelta());
        assertNull(deal.reputationReasonId());
        assertEquals(Reputation.HIGHEST, Play.state(after).player().reputation());
    }

    /** The market price of what they brought, in its condition, as the player's screen shows it. */
    private static long worth(Visit visit) {
        return visit.brings() == null ? 0 : VisitFactory.worth(Haggles.PACK.item(visit.itemDefId()),
                visit.brings().condition(), Haggles.PACK.tuning());
    }

    /**
     * Plays on, leaving every customer, until the collector is selling something they love; false if not within
     * ten.
     */
    private static boolean untilTheCollectorSells(Game game, RecordingSink sink) {
        for (int i = 0; i < 10; i++) {
            Visit visit = Play.haggling(sink);
            // DR22 is about something they love: since Phase 12a, customers bring items from other categories too.
            if (visit.customerTypeId().equals(COLLECTOR.id()) && visit.direction() == Direction.SELLS
                    && COLLECTOR.loves(Haggles.PACK.item(visit.itemDefId()).categoryId())) {
                return true;
            }
            Play.leave(game);
            Play.next(game);
        }
        return false;
    }
}
