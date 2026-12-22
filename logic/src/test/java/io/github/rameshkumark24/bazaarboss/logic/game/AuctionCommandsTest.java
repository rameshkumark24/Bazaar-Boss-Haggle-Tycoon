package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.auction.Auction;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionResult;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionStatus;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * The morning auction through the game (PRD F5; Phase 17): one a morning, from the stall; a won lot paid for once
 * and into the godown (AC5); a lost or skipped one, or one left, leaving the cash as it was (AC7, DR18); its result
 * owed across a restart (LC-3); and a restart mid-auction resuming it paused, with its bids (AC8, HE-6). Every
 * state here goes through the save and its invariants.
 */
class AuctionCommandsTest {

    private static final int TICK = 100;

    private RecordingSink sink = new RecordingSink();

    @Test
    void oneAuctionAMorning_fromTheStall_andNotWhileItRuns() {
        Game game = toMorning(1);
        StallStep morning = game.stall().current();
        assertTrue(morning.auctionAvailable());
        assertFalse(morning.auctionDone());
        AuctionStep peek = game.auction().open(game.turn()).view();
        assertTrue(peek.auction().peeking());
        assertTrue(game.inAuction());
        assertFalse(game.atStall());
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().openStall(game.turn()).reason(), "not under the auction");
        assertEquals(Rejected.NOT_AVAILABLE, game.auction().open(game.turn()).reason(), "one at a time");
        game.auction().leave(game.turn());
        StallStep after = game.stall().current();
        assertFalse(after.auctionAvailable());
        assertTrue(after.auctionDone(), "\"Next auction: tomorrow morning\"");
        assertEquals(Rejected.NOT_AVAILABLE, game.auction().open(game.turn()).reason(), "one a morning (§7.6)");
        assertTrue(game.stall().openStall(game.turn()).isOk(), "the stall opens after it");
    }

    @Test
    void aStaleTap_isRefused_andChangesNothing() {
        Game game = toMorning(2);
        TurnRef seen = game.turn();
        game.auction().open(seen);
        int commits = sink.commits();
        assertEquals(Rejected.STALE_TURN, game.auction().leave(seen).reason());
        assertEquals(Rejected.STALE_TURN, game.auction().tick(seen, TICK).reason());
        assertEquals(commits, sink.commits());
        assertTrue(game.inAuction());
    }

    /** TRD §4.5: a tick that moves only the clock saves nothing; the peek's end, a bid and the hammer do. */
    @Test
    void onlyAChange_isCommitted_neverTheClockAlone() {
        Game game = toMorning(3);
        game.auction().open(game.turn());
        int commits = sink.commits();
        game.auction().tick(game.turn(), TICK);
        assertEquals(commits, sink.commits(), "the peek's clock");
        while (game.auction().current().auction().peeking()) {
            game.auction().tick(game.turn(), TICK);
        }
        assertEquals(commits + 1, sink.commits(), "bidding opened: one commit");
        assertEquals(AuctionStatus.BIDDING, Play.state(sink).day().auction().status());
    }

    /** F5 AC5: the price is paid once, at the hammer, and the lot waits in its bag until the result is dismissed. */
    @Test
    void aWonLot_isPaidForOnce_andWaitsInItsBag() {
        Game game = Play.wonAuction(1, sink);
        AuctionResult result = game.auction().current().result();
        GameState state = Play.state(sink);
        long cash = state.player().cash();
        int stock = state.godown().items().size();
        assertFalse(game.revealing(), "the result shows first (LC-3)");
        assertNull(game.reveal().current());
        assertEquals(Rejected.NOT_AVAILABLE, game.reveal().next(game.turn()).reason(), "and nothing comes out under it");
        assertTrue(game.auction().continueToStall(game.turn()).isOk());
        assertEquals(cash, Play.state(sink).player().cash(), "paid at the hammer, and never again");
        assertEquals(stock, Play.state(sink).godown().items().size(), "nothing is out yet");
        assertTrue(game.revealing());
        assertFalse(game.atStall(), "the lot comes out before anything else");
        assertEquals(result.lotSize(), game.reveal().current().left());
        assertEquals(Rejected.NOT_AVAILABLE, game.stall().openStall(game.turn()).reason(), "not over a full bag");
    }

    /** F5 AC5: what the player pays at the hammer is the last bid. */
    @Test
    void theHammer_takesThePrice() {
        for (long seed = 1; seed <= 60; seed++) {
            sink = new RecordingSink();
            Game game = toMorning(seed);
            long cashBefore = Play.state(sink).player().cash();
            AuctionResult result = playToHammer(game, true);
            if (result.playerWon()) {
                assertEquals(cashBefore - result.price(), Play.state(sink).player().cash());
                return;
            }
        }
        throw new AssertionError("no seed from 1 to 60 let the player win");
    }

    /** F5 AC7: a lot the player didn't win leaves the cash as it was, and the day's customers come as any day. */
    @Test
    void aLostLot_leavesTheCashAsItWas_andTheDayGoesOn() {
        Game game = toMorning(5);
        long cash = Play.state(sink).player().cash();
        int stock = Play.state(sink).godown().items().size();
        AuctionResult result = playToHammer(game, false);
        assertFalse(result.playerWon());
        assertEquals(cash, Play.state(sink).player().cash());
        assertEquals(stock, Play.state(sink).godown().items().size());
        game.auction().continueToStall(game.turn());
        assertTrue(game.stall().openStall(game.turn()).isOk());
        assertTrue(Play.state(sink).day().toCome().contains("walk_in_seller")
                || !game.stall().current().waiting().isEmpty(), "the walk-in seller comes, as every day (DR40)");
    }

    /** DR18, through the game: leaving while leading pays nothing, and the stall's morning shows. */
    @Test
    void leavingWhileLeading_paysNothing() {
        Game game = toMorning(6);
        long cash = Play.state(sink).player().cash();
        game.auction().open(game.turn());
        toBidding(game);
        AuctionView view = game.auction().current().auction();
        assertTrue(game.auction().bid(game.turn(), view.bids().get(0).amount()).isOk());
        StallStep stall = game.auction().leave(game.turn()).view();
        assertTrue(stall.morning());
        assertEquals(cash, Play.state(sink).player().cash());
        assertEquals(AuctionStatus.LEFT, Play.state(sink).day().auction().status());
        assertTrue(Play.state(sink).owed().isEmpty(), "nothing is owed: the hammer never fell");
    }

    /** LC-3: the result, with every rival's estimate, survives a restart and shows first. */
    @Test
    void theResult_isOwedAcrossARestart() {
        Game game = toMorning(7);
        AuctionResult result = playToHammer(game, false);
        Game restarted = Saves.resume(sink.last(), sink);
        assertTrue(restarted.inAuction());
        AuctionResult again = restarted.auction().current().result();
        assertNotNull(again);
        assertEquals(result.price(), again.price());
        assertEquals(result.winner(), again.winner());
        for (int r = 0; r < result.estimates().size(); r++) {
            assertEquals(result.estimates().get(r).estimate(), again.estimates().get(r).estimate());
        }
    }

    /**
     * F5 AC8 and HE-6: killed mid-bidding, the game comes back with the auction paused, its bids as they were, and
     * nobody bidding; resumed, its countdown starts again in full.
     */
    @Test
    void aRestartMidBidding_resumesPaused_withItsBids_andAFullCountdown() {
        Game game = toMorning(8);
        game.auction().open(game.turn());
        toBidding(game);
        long bid = game.auction().current().auction().bids().get(0).amount();
        assertTrue(game.auction().bid(game.turn(), bid).isOk());
        for (int i = 0; i < 40 && game.auction().current().auction() != null
                && game.auction().current().auction().countdownMs() > 300; i++) {
            game.auction().tick(game.turn(), TICK);
        }
        Auction saved = Play.state(sink).day().auction();
        Game restarted = Saves.resume(sink.last(), sink);
        AuctionView view = restarted.auction().current().auction();
        assertNotNull(view, "the auction, not a result");
        assertTrue(view.paused(), "paused, as it comes back (AC8)");
        assertEquals(saved.currentBid(), view.price(), "its bids kept");
        int commits = sink.commits();
        for (int i = 0; i < 100; i++) {
            restarted.auction().tick(restarted.turn(), TICK);
        }
        assertEquals(commits, sink.commits(), "nobody bid while it was paused (DR16)");
        assertEquals(saved.currentBid(), restarted.auction().current().auction().price());
        AuctionView resumed = restarted.auction().resume(restarted.turn()).view().auction();
        assertFalse(resumed.paused());
        assertEquals(resumed.countdownFullMs(), resumed.countdownMs(), "the countdown again in full (HE-6)");
    }

    @Test
    void pausedAndResumed_isSaved() {
        Game game = toMorning(9);
        game.auction().open(game.turn());
        game.auction().pause(game.turn());
        assertTrue(Play.state(sink).day().auction().paused());
        assertTrue(game.auction().current().auction().paused());
        game.auction().resume(game.turn());
        assertFalse(Play.state(sink).day().auction().paused());
    }

    /** A new game on this seed, its first day played out, and the next morning at the stall. */
    private Game toMorning(long seed) {
        Game game = Play.atTheStall(seed, sink);
        assertTrue(game.stall().closeForTheDay(game.turn()).isOk());
        assertTrue(game.stall().startNextDay(game.turn()).isOk());
        assertTrue(game.stall().current().morning());
        return game;
    }

    private static void toBidding(Game game) {
        for (int i = 0; i < 200 && game.auction().current().auction().peeking(); i++) {
            game.auction().tick(game.turn(), TICK);
        }
    }

    /** Opens the auction and plays it to the hammer, the player bidding the least whenever they can, or never. */
    private AuctionResult playToHammer(Game game, boolean bids) {
        assertTrue(game.auction().open(game.turn()).isOk());
        for (int i = 0; i < 100_000; i++) {
            AuctionStep step = game.auction().current();
            if (step.result() != null) {
                return step.result();
            }
            AuctionView view = step.auction();
            if (bids && !view.peeking() && view.bids().get(0).refusal() == null) {
                assertTrue(game.auction().bid(game.turn(), view.bids().get(0).amount()).isOk());
            }
            game.auction().tick(game.turn(), TICK);
        }
        throw new AssertionError("the hammer never fell");
    }
}
