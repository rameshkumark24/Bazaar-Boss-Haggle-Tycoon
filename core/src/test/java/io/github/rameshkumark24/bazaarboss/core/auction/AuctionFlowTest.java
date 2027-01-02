package io.github.rameshkumark24.bazaarboss.core.auction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.stall.StallFlow;
import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Mornings;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The auction through {@link AuctionFlow} against a real game (PRD F5; Phase 17): the frame drives the clock, each
 * frame clamped to 100 ms (HE-5); Pause pauses the auction itself, so nothing moves under it (F5 AC8, HE-11); back
 * asks before leaving, with the auction paused under the question (DR18); Leave and the result's Continue go back to
 * the stall's morning. The writer is played by the test, through {@link SaveResults} as the launch wires it.
 */
class AuctionFlowTest {

    private final List<Long> commits = new ArrayList<>();
    private final SaveResults saves = new SaveResults();
    private final FakeDisplay display = new FakeDisplay();
    private Game game;
    private StallFlow stall;
    private AuctionFlow auction;
    private StallStep backAt;

    @Test
    void aStalledFrame_movesTheClockAtMost100ms() {
        assertEquals(100, AuctionFlow.clampMs(2f), "a 2 s stall is one 100 ms step (HE-5)");
        assertEquals(17, AuctionFlow.clampMs(1 / 60f));
        assertEquals(0, AuctionFlow.clampMs(-1f));
    }

    @Test
    void theFrameRunsThePeek_thenBiddingOpens_onceSaved() {
        atTheAuction();
        assertTrue(auction.running());
        int before = display.clockCalls;
        auction.frame(0.1f);
        assertTrue(display.clockCalls > before, "a frame that only moves the clock shows it at once");
        for (int i = 0; i < 200 && display.rendered.auction().peeking(); i++) {
            auction.frame(0.1f);
            saves.committed(lastCommit());
        }
        assertFalse(display.rendered.auction().peeking(), "bidding opened");
    }

    /** F5, Phase 30j: the player ends the peek, and the tap that did it can't also be a bid, which would be final. */
    @Test
    void startBidding_endsThePeek_andASecondTapInTheSamePlaceIsNotABid() {
        atTheAuction();
        auction.startBidding(null);
        saves.committed(lastCommit());
        assertFalse(display.rendered.auction().peeking());
        auction.bid(0, null);
        assertEquals(AuctionView.Leader.NOBODY, game.auction().current().auction().leader(), "a tap that came too soon");
        while (game.auction().countdownMs() > display.rendered.auction().countdownFullMs() - AuctionFlow.SETTLE_MS) {
            auction.frame(0.1f);
        }
        auction.bid(0, null);
        saves.committed(lastCommit());
        assertEquals(AuctionView.Leader.PLAYER, display.rendered.auction().leader());
    }

    @Test
    void pause_pausesTheAuctionItself_andNothingMovesUnderIt() {
        atTheAuction();
        auction.pause();
        saves.committed(lastCommit());
        assertTrue(display.pauseUp);
        assertTrue(display.rendered.auction().paused());
        assertFalse(auction.running());
        int peek = game.auction().peekRemainingMs();
        for (int i = 0; i < 50; i++) {
            auction.frame(0.1f);
        }
        assertEquals(peek, game.auction().peekRemainingMs(), "the peek can't be studied under Pause (HE-11)");
        auction.resume();
        saves.committed(lastCommit());
        assertFalse(display.pauseUp);
        assertTrue(auction.running());
    }

    @Test
    void back_asksBeforeLeaving_theAuctionPausedUnderTheQuestion_andStayGoesOn() {
        atTheAuction();
        auction.back();
        saves.committed(lastCommit());
        assertTrue(display.leaveUp);
        assertTrue(game.auction().current().auction().paused(), "nobody bids while the player decides");
        auction.stay();
        saves.committed(lastCommit());
        assertFalse(display.leaveUp);
        assertTrue(auction.running());
    }

    @Test
    void leave_goesBackToTheStallsMorning_withNothingPaid() {
        atTheAuction();
        long cash = game.stall().current().cash();
        auction.askLeave();
        saves.committed(lastCommit());
        auction.leave(null);
        saves.committed(lastCommit());
        assertNotNull(backAt);
        assertTrue(backAt.morning());
        assertTrue(backAt.auctionDone());
        assertEquals(cash, backAt.cash(), "DR18");
        assertFalse(auction.active());
    }

    @Test
    void theResult_thenContinue_goesBackToTheStall() {
        atTheAuction();
        for (int i = 0; i < 100_000 && display.rendered.result() == null; i++) {
            auction.frame(0.1f);
            saves.committed(lastCommit());
        }
        assertNotNull(display.rendered.result(), "the hammer fell");
        auction.back();
        saves.committed(lastCommit());
        assertNotNull(backAt, "back on the result is Continue (APP-FLOW §1.7)");
        assertTrue(backAt.auctionDone());
    }

    /** K27: the hammer has fallen and its commit is on its way when the game loses focus (LC-6, LC-3). */
    @Test
    void aPauseWhileTheHammersCommitIsSaving_endsOnTheResult_notUnderPause() {
        atTheAuction();
        for (int i = 0; i < 100_000 && game.auction().current().result() == null; i++) {
            saves.committed(lastCommit());
            auction.frame(0.1f);
        }
        assertNotNull(game.auction().current().result(), "the hammer fell");
        assertTrue(auction.isBusy(), "its commit isn't on disk yet");
        auction.pause();
        assertTrue(display.pauseUp);
        saves.committed(lastCommit());
        assertNotNull(display.rendered.result(), "the result shows once it's saved");
        assertFalse(display.pauseUp, "a result outranks Pause, as in the haggle: one card, never two");
        auction.next(null);
        saves.committed(lastCommit());
        assertNotNull(backAt, "Continue works");
    }

    /** K27's second half: the shade comes down between the tap on "Go to the auction" and its commit (LC-6). */
    @Test
    void focusLostWhileTheAuctionIsOpening_bringsThePeekUpPaused() {
        atTheMorning();
        stall.goToAuction(null);
        auction.pause();
        saves.committed(lastCommit());
        assertTrue(auction.active());
        assertTrue(display.pauseUp, "it comes up paused");
        assertFalse(auction.running());
        int peek = game.auction().peekRemainingMs();
        for (int i = 0; i < 50; i++) {
            auction.frame(0.1f);
        }
        assertEquals(peek, game.auction().peekRemainingMs(), "the peek doesn't run under the shade");
        auction.resume();
        saves.committed(lastCommit());
        assertFalse(display.pauseUp);
        assertTrue(auction.running());
    }

    /** A new game played to its second morning, then the auction opened from the stall, as the app wires it. */
    private void atTheAuction() {
        atTheMorning();
        stall.goToAuction(null);
        saves.committed(lastCommit());
        assertTrue(auction.active());
    }

    /** A new game played to its second morning, at the stall, the auction waiting. */
    private void atTheMorning() {
        game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> commits.add(seq), 42L, 1);
        HaggleFlow haggle = new HaggleFlow(game);
        stall = new StallFlow(game);
        auction = new AuctionFlow(game);
        saves.connect(game, haggle, stall, auction);
        haggle.onBackAtStall(stall::backAtStall);
        stall.onAuction(() -> {
            auction.begin();
            auction.attach(display);
        });
        auction.onBackAtStall(step -> backAt = step);
        saves.committed(lastCommit());
        Mornings.withNothingBought(game);
        saves.committed(lastCommit());
        stall.backAtStall(game.stall().current());
        assertTrue(stall.shown().auctionAvailable());
    }

    private long lastCommit() {
        return commits.get(commits.size() - 1);
    }

    private static final class FakeDisplay implements AuctionDisplay {
        AuctionStep rendered;
        int clockCalls;
        boolean pauseUp;
        boolean leaveUp;

        @Override
        public void render(AuctionStep step) {
            rendered = step;
        }

        @Override
        public void clock(int peekRemainingMs, int countdownMs) {
            clockCalls++;
        }

        @Override
        public void showPause(boolean paused) {
            pauseUp = paused;
        }

        @Override
        public void askLeave(boolean asking) {
            leaveUp = asking;
        }

        @Override
        public void saveHealth(SaveHealth health) {
        }

        @Override
        public void busy(boolean busy, Object tapped) {
        }
    }
}
