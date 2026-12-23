package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.SpecialDef;
import io.github.rameshkumark24.bazaarboss.logic.day.SpecialView;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionCommands;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.game.TurnRef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Days;
import io.github.rameshkumark24.bazaarboss.logic.testing.FakeClock;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** DR26: Today's special follows the phone's calendar date (PRD F6 AC4; EDGE-CASES HE-13, LC-7). */
class Dr26TodaysSpecialTest {

    private static final ContentPack PACK = Packs.slice();

    private final RecordingSink sink = new RecordingSink();

    /** Every calendar day has its special, played the day before or not, and ten days bring ten different ones. */
    @Test
    void dr26_everyCalendarDayHasOne_whetherOrNotYesterdayWasPlayed() {
        FakeClock clock = FakeClock.sliceDay();
        Game game = Days.morning(1, clock, sink);
        Set<String> seen = new HashSet<>();
        for (int day = 0; day < PACK.specials().size(); day++) {
            SpecialView special = special(game);
            assertTrue(special.canClaim(), "day " + day);
            assertEquals(Days.special(clock).lineId(), special.lineId());
            seen.add(special.lineId());
            game.comeBack().noteDay(Days.forward(clock, 1));
        }
        assertEquals(PACK.specials().size(), seen.size());
        // Two days away, the day after claiming nothing: still exactly one, today's.
        game.comeBack().noteDay(Days.forward(clock, 2));
        assertTrue(special(game).canClaim());
    }

    @Test
    void dr26_itCantBeClaimedTwiceInADay_andTheNextDayBringsAnother() {
        FakeClock clock = Days.whoseSpecialIs(false);
        Game game = Days.morning(2, clock, sink);
        assertTrue(game.comeBack().meetVisitor(game.turn()).isOk());
        Play.leave(game);
        game.haggle().continueToNext(game.turn());
        assertEquals(SpecialView.When.BACK_TOMORROW, special(game).when());
        assertEquals(Rejected.NOT_AVAILABLE, game.comeBack().meetVisitor(game.turn()).reason());
        // The same day after a restart, and in the next in-game day: still claimed.
        Game again = Saves.resume(sink.last(), sink);
        again.comeBack().noteDay(clock);
        assertEquals(SpecialView.When.BACK_TOMORROW, special(again).when());
        again.stall().openStall(again.turn());
        again.stall().closeForTheDay(again.turn());
        again.stall().startNextDay(again.turn());
        assertEquals(SpecialView.When.BACK_TOMORROW, special(again).when(), "a new in-game day isn't a new date");
        again.comeBack().noteDay(Days.forward(clock, 1));
        assertTrue(special(again).canClaim(), "a new date is");
    }

    /** The date a day or two back: nothing new until it's where it was, whether the special was claimed or not. */
    @Test
    void dr26_backADayOrTwo_nothingNewComes_untilTheDateIsBack() {
        for (int back = 1; back <= 2; back++) {
            FakeClock clock = FakeClock.sliceDay();
            Game game = Days.morning(3, clock, sink);
            game.comeBack().noteDay(Days.forward(clock, -back));
            assertEquals(SpecialView.When.BACK_TOMORROW, special(game).when(), back + " back");
            assertEquals(Rejected.NOT_AVAILABLE, game.comeBack().openLot(game.turn()).reason());
            assertEquals(Rejected.NOT_AVAILABLE, game.comeBack().meetVisitor(game.turn()).reason());
            for (int day = 1; day < back; day++) {
                game.comeBack().noteDay(Days.forward(clock, 1));
                assertEquals(SpecialView.When.BACK_TOMORROW, special(game).when(), "still before the last day seen");
            }
            game.comeBack().noteDay(Days.forward(clock, 1));
            assertTrue(special(game).canClaim(), "the day it was: its own special, not claimed yet");
        }
    }

    /** More than two days back is a clock put right: today has its special, even with a later day's claimed. */
    @Test
    void dr26_backMoreThanTwoDays_isACorrection_andTheSpecialResetsToToday() {
        FakeClock clock = Days.whoseSpecialIs(false);
        Game game = Days.morning(4, clock, sink);
        game.comeBack().meetVisitor(game.turn());
        Play.leave(game);
        game.haggle().continueToNext(game.turn());
        game.comeBack().noteDay(Days.forward(clock, -3));
        assertTrue(special(game).canClaim(), "today's, three days back");
        assertEquals(Days.special(clock).lineId(), special(game).lineId());
        game.comeBack().noteDay(Days.forward(clock, 1));
        assertTrue(special(game).canClaim(), "and the days go on from there");
        assertNull(game.stall().current().starterLot(), "a corrected clock isn't a return");
    }

    /** A visitor comes in the morning or while trading, with a genuine item, and their haggle opens at once. */
    @Test
    void dr26_aVisitor_isMetInTheMorningOrWhileTrading_andBringsAGenuineItem() {
        FakeClock clock = Days.whoseSpecialIs(false);
        for (long seed = 1; seed <= 20; seed++) {
            for (boolean trading : new boolean[] {false, true}) {
                Game game = Days.morning(seed, clock, sink);
                if (trading) {
                    game.stall().openStall(game.turn());
                }
                int waiting = game.stall().current().waiting().size();
                assertTrue(game.comeBack().meetVisitor(game.turn()).isOk());
                Visit visitor = Play.haggling(sink);
                SpecialDef special = Days.special(clock);
                assertEquals(special.bringsItemId(), visitor.itemDefId());
                assertEquals(special.customerTypeId(), visitor.customerTypeId());
                assertFalse(visitor.brings().fake(), "everything special is genuine");
                assertNull(visitor.regularId(), "a visitor, not a regular");
                assertEquals(waiting, Play.state(sink).day().waiting().size(), "nobody waiting lost their place");
                Play.leave(game);
                assertEquals(trading && waiting == 0, game.haggle().current().lastToday(),
                        "in the morning, the day hasn't begun");
                assertTrue(game.haggle().continueToNext(game.turn()).isOk());
                assertEquals(!trading, game.stall().current().morning(), "back in the same part of the day");
            }
        }
    }

    /** Bought in the morning, the visitor's item is in stock and the deal is one of the day's, for the kanakku. */
    @Test
    void dr26_aMorningPurchase_isPartOfTheDay() {
        FakeClock clock = Days.whoseSpecialIs(false);
        for (long seed = 1; seed <= 30; seed++) {
            Game game = Days.morning(seed, clock, sink);
            game.comeBack().meetVisitor(game.turn());
            if (!game.haggle().current().haggle().acceptAvailable()) {
                continue;
            }
            Play.accept(game);
            game.haggle().continueToNext(game.turn());
            assertEquals(1, Play.state(sink).day().deals().size());
            game.stall().openStall(game.turn());
            game.stall().closeForTheDay(game.turn());
            assertEquals(1, Play.state(sink).day().kanakku().deals().size(), "seed " + seed);
            return;
        }
        throw new AssertionError("no seed in 30 could pay the visitor");
    }

    /** "Cheap today": a visitor's line is lower than the same customer's on any day, and never at or below scrap. */
    @Test
    void dr26_aVisitorAsksLessThanTheirTypeUsually_andNeverLessThanScrap() {
        for (SpecialDef special : PACK.specials()) {
            if (special.lot()) {
                continue;
            }
            ItemDef item = PACK.item(special.bringsItemId());
            long usual = 0;
            long today = 0;
            for (long seed = 1; seed <= 400; seed++) {
                Visit visitor = VisitFactory.specialVisitor(1, PACK.customerType(special.customerTypeId()),
                        PACK.personality(PACK.customerType(special.customerTypeId()).personalityId()), item,
                        PACK.tuning(), PACK.steps(), Rng.seeded(seed), 50);
                assertTrue(visitor.walkAway() > item.scrapValue(), special.id());
                today += visitor.walkAway();
                usual += VisitFactory.walkInSeller(1, PACK.customerType(special.customerTypeId()),
                        PACK.personality(PACK.customerType(special.customerTypeId()).personalityId()), item,
                        PACK.tuning(), PACK.steps(), Rng.seeded(seed), 50).walkAway();
            }
            assertTrue(today * 100 < usual * 90, special.id() + ": " + today + " against " + usual);
        }
    }

    /** A lot is one more auction in the morning, all of its category and all genuine; the usual one still comes. */
    @Test
    void dr26_aLot_isAnAuctionBesideTheMornings_inEitherOrder() {
        FakeClock clock = Days.whoseSpecialIs(true);
        for (boolean specialFirst : new boolean[] {true, false}) {
            Game game = Days.morning(5, clock, sink);
            if (!specialFirst) {
                assertTrue(game.auction().open(game.turn()).isOk());
                game.auction().leave(game.turn());
            }
            Outcome<AuctionStep> opened = game.comeBack().openLot(game.turn());
            assertTrue(opened.isOk(), "special first: " + specialFirst);
            assertTrue(opened.view().auction().special(), "leaving it says what it loses (HE-13)");
            for (OfferedItem item : Play.state(sink).day().auction().lot().items()) {
                assertFalse(item.fake());
                assertEquals(Days.special(clock).lotCategoryId(), PACK.item(item.itemDefId()).categoryId());
            }
            game.auction().leave(game.turn());
            assertEquals(SpecialView.When.BACK_TOMORROW, special(game).when(), "left, and gone for the day");
            assertEquals(specialFirst, game.stall().current().auctionAvailable());
            assertEquals(!specialFirst, game.stall().current().auctionDone());
            if (specialFirst) {
                Outcome<AuctionStep> usual = game.auction().open(game.turn());
                assertTrue(usual.isOk(), "the morning's own is still to come");
                assertFalse(usual.view().auction().special());
                game.auction().leave(game.turn());
            }
            assertEquals(Rejected.NOT_AVAILABLE, game.auction().open(game.turn()).reason(), "and it comes once");
            assertTrue(game.stall().openStall(game.turn()).isOk());
        }
    }

    /** Once the stall has opened, a lot waits for the next morning: it isn't lost, and it isn't claimed. */
    @Test
    void dr26_aLot_waitsForTheMorning() {
        FakeClock clock = Days.whoseSpecialIs(true);
        Game game = Days.morning(6, clock, sink);
        game.stall().openStall(game.turn());
        assertEquals(SpecialView.When.IN_THE_MORNING, special(game).when());
        assertEquals(Rejected.NOT_AVAILABLE, game.comeBack().openLot(game.turn()).reason());
        game.stall().closeForTheDay(game.turn());
        assertEquals(SpecialView.When.IN_THE_MORNING, special(game).when());
        game.stall().startNextDay(game.turn());
        assertTrue(game.comeBack().openLot(game.turn()).isOk());
    }

    /** A won special lot is revealed and sorted before anything else, like any other (F5 AC5, AC6). */
    @Test
    void dr26_aWonLot_isRevealedAndSorted_thenTheMorningGoesOn() {
        FakeClock clock = Days.whoseSpecialIs(true);
        for (long seed = 1; seed <= 60; seed++) {
            Game game = Days.morning(seed, clock, sink);
            game.comeBack().openLot(game.turn());
            for (int i = 0; i < 100_000 && game.auction().current().result() == null; i++) {
                if (!game.auction().current().auction().peeking()
                        && game.auction().current().auction().bids().get(0).refusal() == null) {
                    game.auction().bid(game.turn(), game.auction().current().auction().bids().get(0).amount());
                }
                game.auction().tick(game.turn(), AuctionCommands.MAX_TICK_MS);
            }
            if (!game.auction().current().result().playerWon()) {
                continue;
            }
            game.auction().continueToStall(game.turn());
            assertEquals(Rejected.NOT_AVAILABLE, game.auction().open(game.turn()).reason(), "sort first");
            game.reveal().all(game.turn());
            game.reveal().sort(game.turn(), new ArrayList<Long>());
            assertTrue(game.auction().open(game.turn()).isOk(), "then the morning's own");
            return;
        }
        throw new AssertionError("no seed in 60 let the player win");
    }

    /** With the godown full it would be wasted: it says to make room, and stays to be claimed (HE-8). */
    @Test
    void dr26_withTheGodownFull_itWaits() {
        FakeClock clock = Days.whoseSpecialIs(false);
        Days.morning(7, clock, sink);
        byte[] full = Saves.withStockOf(sink.last(), PACK.tuning().godownLimit());
        Game game = Saves.resume(full, sink);
        game.comeBack().noteDay(clock);
        assertEquals(SpecialView.When.NO_ROOM, special(game).when());
        assertEquals(Rejected.NOT_AVAILABLE, game.comeBack().meetVisitor(game.turn()).reason());
    }

    /** A second tap, or one from an old screen, claims nothing twice (IN-1). */
    @Test
    void dr26_aSecondTap_isRefused() {
        FakeClock clock = Days.whoseSpecialIs(false);
        Game game = Days.morning(8, clock, sink);
        TurnRef before = game.turn();
        assertTrue(game.comeBack().meetVisitor(before).isOk());
        int commits = sink.commits();
        assertEquals(Rejected.STALE_TURN, game.comeBack().meetVisitor(before).reason());
        assertEquals(Rejected.NOT_AVAILABLE, game.comeBack().meetVisitor(game.turn()).reason());
        assertEquals(commits, sink.commits());
        GameState state = Play.state(sink);
        assertNotNull(state.day().haggle());
        assertEquals(1, state.day().visits().size());
    }

    private static SpecialView special(Game game) {
        return game.stall().current().special();
    }
}
