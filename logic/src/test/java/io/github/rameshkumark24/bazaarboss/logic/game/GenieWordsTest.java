package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.records.Hints;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * What Deepu, the genie, makes of a real game's screens (PRD F22; Phase 30d): what loses money is said first, what's
 * said follows what the player sees, and nothing hidden is ever in it.
 */
class GenieWordsTest {

    private final RecordingSink sink = new RecordingSink();

    @Test
    void buying_itSaysToStartLow_andWarnsAsSoonAsThePriceIsOverMarket() {
        HaggleView view = Saves.newGame(42, sink).haggle().current().haggle();
        assertTrue(view.buying() && view.priceOnTable() > view.marketPrice(), "the first seller asks over market");
        says(GenieMoment.START_BUYING, GenieWords.haggle(view, view.marketPrice()));
        says(GenieMoment.OVER_MARKET, GenieWords.haggle(view, view.marketPrice() + 5));
        says(GenieMoment.START_BUYING, GenieWords.haggle(view, 0));
    }

    @Test
    void selling_itWarnsUnderMarket_whichIsTheOtherWayRound() {
        int opened = 0;
        for (long seed = 1; seed <= 40; seed++) {
            RecordingSink saved = new RecordingSink();
            Game game = Play.atTheStall(seed, saved);
            game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
            if (!Play.untilABuyer(game, saved, 30)) {
                continue;
            }
            HaggleView view = game.haggle().current().haggle();
            if (view.knownFake()) {
                continue;
            }
            says(GenieMoment.UNDER_MARKET, GenieWords.haggle(view, view.marketPrice() - 5));
            if (view.patience() > 1) {
                opened++;
                says(view.priceOnTable() > view.marketPrice() ? GenieMoment.GOOD_SALE : GenieMoment.START_SELLING,
                        GenieWords.haggle(view, view.marketPrice()));
            }
        }
        assertTrue(opened > 10, "buyers with patience to spare: " + opened);
    }

    /** DR22: a low offer on what a collector loves costs reputation, so it says so first; where the slider starts is fine. */
    @Test
    void aLowballOnWhatACollectorLoves_isWarnedOfBeforeItsOffered() {
        int warned = 0;
        for (long seed = 1; seed <= 120 && warned < 5; seed++) {
            RecordingSink saved = new RecordingSink();
            Game game = Play.atTheStall(seed, saved);
            for (int customer = 0; customer < 4 && !game.stall().current().waiting().isEmpty(); customer++) {
                game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
                HaggleView view = game.haggle().current().haggle();
                if (view.buying() && view.offerAvailable() && view.lowball(view.offerMin()) && !view.knownFake()) {
                    warned++;
                    says(GenieMoment.LOWBALL, GenieWords.haggle(view, view.offerMin()));
                    assertFalse(GenieMoment.LOWBALL.say(0).lineId()
                            .equals(GenieWords.haggle(view, view.startingOffer()).lineId()), "seed " + seed);
                }
                Play.leaveToTheStall(game);
            }
        }
        assertEquals(5, warned, "collectors selling something they love");
    }

    /** DR7, F4: a fake the player hasn't found out is never mentioned, in any haggle of a hundred. */
    @Test
    void aFakeNobodyHasFound_isNeverSpokenOf() {
        int hidden = 0;
        int found = 0;
        for (long seed = 1; seed <= 100; seed++) {
            RecordingSink saved = new RecordingSink();
            Game game = Play.atTheStall(seed, saved);
            game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
            while (game.haggle().current().haggle() != null) {
                HaggleView view = game.haggle().current().haggle();
                GenieSays says = GenieWords.haggle(view, 0);
                boolean aboutAFake = says.lineId().startsWith("genie_fake");
                assertEquals(view.knownFake(), aboutAFake, "seed " + seed + ": " + says);
                hidden += !view.knownFake() && !aboutAFake ? 1 : 0;
                found += aboutAFake ? 1 : 0;
                if (!view.inspectAvailable() || view.lookEndsHaggle() || !game.haggle().inspect(game.turn()).isOk()) {
                    break;
                }
            }
        }
        assertTrue(hidden > 0 && found > 0, hidden + " not known, " + found + " found out");
    }

    @Test
    void anOfferThatHurt_aLastPrice_andPatienceRunningOut_areEachNoticed() {
        Set<String> heard = new HashSet<>();
        for (long seed = 1; seed <= 60; seed++) {
            Game game = Saves.newGame(seed, new RecordingSink());
            for (int round = 0; round < 12 && game.haggle().current().haggle() != null; round++) {
                HaggleView view = game.haggle().current().haggle();
                GenieSays says = GenieWords.haggle(view, 0);
                heard.add(says.lineId());
                if (says.lineId().equals(GenieMoment.LOW_PATIENCE.say(0).lineId())) {
                    assertTrue(view.patience() <= 1, "never said too early: " + view.patience());
                }
                if (seed % 3 == 0 && view.lastPriceAvailable()) {
                    game.haggle().askLastPrice(game.turn());
                } else if (view.offerAvailable()) {
                    game.haggle().offer(game.turn(), seed % 2 == 0 ? view.offerMin() : view.quick().get(0).price());
                } else {
                    break;
                }
            }
        }
        for (GenieMoment moment : EnumSet.of(GenieMoment.INSULTED, GenieMoment.LAST_PRICE, GenieMoment.LOW_PATIENCE)) {
            assertTrue(heard(moment, heard), moment + " in " + heard);
        }
    }

    /** The first lamp, bought at the asking price, is over market: the genie says so, and never cheers it. */
    @Test
    void aDealOverMarket_isntCheered_andTheirLimitIsPraisedOnlyWhenItsReached() {
        Game game = Saves.newGame(42, sink);
        Play.accept(game);
        DealResult dear = game.haggle().current().deal();
        assertTrue(dear.marketGain() < 0);
        says(GenieMoment.BOUGHT_DEAR, GenieWords.deal(dear));
        int limits = 0;
        int closed = 0;
        for (long seed = 1; seed <= 200; seed++) {
            Game other = Saves.newGame(seed, new RecordingSink());
            HaggleView view = other.haggle().current().haggle();
            long next = view.marketPrice() * (60 + seed % 40) / 100 / 5 * 5;
            for (int round = 0; round < 12 && other.haggle().current().haggle() != null; round++) {
                HaggleView now = other.haggle().current().haggle();
                other.haggle().offer(other.turn(), Math.min(now.offerMax(), Math.max(now.offerMin(), next)));
                next += 10;
            }
            DealResult deal = other.haggle().current().deal();
            if (deal == null) {
                continue;
            }
            closed++;
            GenieSays says = GenieWords.deal(deal);
            assertFalse(says.mood() == GenieSays.Mood.CHEER && deal.marketGain() < 0, "a loss is never cheered");
            if (says.equals(GenieMoment.AT_THEIR_LIMIT.say(0))) {
                limits++;
                assertTrue(Math.abs(deal.price() - deal.verdictPrice()) * 100 <= 3 * deal.verdictPrice());
            }
        }
        assertTrue(limits > 0, "met at their limit: " + limits + " of " + closed + " deals");
    }

    @Test
    void walkingAway_isntScolded() {
        Game game = Saves.newGame(42, sink);
        Play.leave(game);
        GenieSays says = GenieWords.noDeal(game.haggle().current().walkedAway());
        says(GenieMoment.YOU_WALKED, says);
        assertEquals(GenieSays.Mood.CALM, says.mood());
    }

    @Test
    void theStall_byThePartOfTheDay() {
        Game game = Play.atTheStall(42, sink);
        says(GenieMoment.CUSTOMER_WAITING, GenieWords.stall(game.stall().current()));
        StallStep.Slot first = game.stall().current().slots().get(0);
        game.stall().takeOffDisplay(game.turn(), first.item().itemId());
        says(GenieMoment.EMPTY_DISPLAY, GenieWords.stall(game.stall().current()));
        game.stall().closeForTheDay(game.turn());
        says(GenieMoment.QUIET_DAY, GenieWords.dayEnd(game.day().current()));
        game.day().close(game.turn());
        says(GenieMoment.EVENING, GenieWords.stall(game.stall().current()));
        game.stall().startNextDay(game.turn());
        says(GenieMoment.AUCTION_MORNING, GenieWords.stall(game.stall().current()));
    }

    /** CR2, DR19: through whole auctions, only who leads and what the player can pay; never a push to bid. */
    @Test
    void theAuction_saysWhoLeads_andLetsADearLotGo() {
        Set<String> heard = new HashSet<>();
        for (long seed = 1; seed <= 12; seed++) {
            Game game = Play.toTheMorning(seed, new RecordingSink());
            game.auction().open(game.turn());
            heard.add(GenieWords.auction(game.auction().current().auction()).lineId());
            for (int tick = 0; tick < 4_000 && game.auction().current().auction() != null; tick++) {
                AuctionView view = game.auction().current().auction();
                GenieSays says = GenieWords.auction(view);
                heard.add(says.lineId());
                boolean leads = view.leader() == AuctionView.Leader.PLAYER;
                assertEquals(leads, says.equals(GenieMoment.WE_LEAD.say(0)) && !view.peeking(), says.toString());
                if (!leads && !view.peeking() && view.bids().get(0).refusal() == null && tick % 7 == 0) {
                    game.auction().bid(game.turn(), view.bids().get(0).amount());
                }
                game.auction().tick(game.turn(), 100);
            }
        }
        for (GenieMoment moment : EnumSet.of(GenieMoment.PEEK, GenieMoment.NO_BIDS, GenieMoment.WE_LEAD,
                GenieMoment.OUTBID)) {
            assertTrue(heard(moment, heard), moment + " in " + heard);
        }
    }

    /** The same screen always reads the same: nothing is rolled, so a reopened game says what it said. */
    @Test
    void aReopenedGame_saysTheSame() {
        Game game = Saves.newGame(42, sink);
        HaggleView view = game.haggle().current().haggle();
        game.haggle().offer(game.turn(), view.quick().get(0).price());
        GenieSays before = GenieWords.haggle(game.haggle().current().haggle(), 0);
        Game reopened = Saves.resume(sink.last(), new RecordingSink());
        assertEquals(before, GenieWords.haggle(reopened.haggle().current().haggle(), 0));
    }

    /** Its tips are the hints for where the player is: buying's while buying, never the other side's. */
    @Test
    void itsTips_areForWhereThePlayerIs() {
        Game game = Saves.newGame(42, sink);
        assertTrue(GenieWords.tips(game.haggle().current().haggle()).contains(Hints.BUYING));
        assertFalse(GenieWords.tips(game.haggle().current().haggle()).contains(Hints.SELLING));
        Play.leave(game);
        Play.next(game);
        assertTrue(Play.untilABuyer(game, sink, 30));
        assertTrue(GenieWords.tips(game.haggle().current().haggle()).contains(Hints.SELLING));
        assertFalse(GenieWords.tips(game.haggle().current().haggle()).contains(Hints.BUYING));
    }

    private static boolean heard(GenieMoment moment, Set<String> heard) {
        for (int turn = 0; turn < moment.lines(); turn++) {
            if (heard.contains(moment.say(turn).lineId())) {
                return true;
            }
        }
        return false;
    }

    private static void says(GenieMoment expected, GenieSays actual) {
        for (int turn = 0; turn < expected.lines(); turn++) {
            if (expected.say(turn).equals(actual)) {
                return;
            }
        }
        throw new AssertionError("expected " + expected + ", but it said " + actual);
    }
}
