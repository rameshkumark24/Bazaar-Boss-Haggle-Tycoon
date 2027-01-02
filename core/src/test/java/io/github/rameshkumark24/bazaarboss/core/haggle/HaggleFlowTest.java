package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.BazaarSteps;
import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.stall.StallFlow;
import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The haggle screen's flow against a real game: what shows, when, and what back does (TRD §3.2; APP-FLOW
 * §1.7; HO-2, HO-3, IN-1). The writer is played by the test: it says when a commit is on disk.
 */
class HaggleFlowTest {


    private final List<Long> commits = new ArrayList<>();
    private final FakeDisplay display = new FakeDisplay();
    /** The writer's answers, as the launch wires them: to the game once, then each flow. */
    private final SaveResults saves = new SaveResults();
    private HaggleFlow flow;
    private StallFlow stall;
    /** The step Continue handed the stall, once saved. */
    private StallStep backAtStall;

    @BeforeEach
    void startANewGame() {
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> commits.add(seq), 42L, 1);
        flow = new HaggleFlow(game);
        stall = new StallFlow(game);
        saves.connect(game, flow, stall);
        // As the app wires them (BazaarBossGame): serving opens a haggle, and Continue brings the stall back.
        stall.onServe(flow::begin);
        flow.onBackAtStall(step -> {
            backAtStall = step;
            stall.backAtStall(step);
        });
        flow.attach(display);
        saves.committed(lastCommit());
    }

    @Test
    void anOfferShowsOnlyOnceItsCommitIsOnDisk() {
        HaggleStep before = display.rendered;
        flow.offer("offer");
        assertTrue(display.busy);
        assertEquals("offer", display.tapped);
        assertSame(before, display.rendered, "nothing new shows before the commit");
        saves.committed(lastCommit());
        assertFalse(display.busy);
        assertTrue(display.rendered.haggle().offers().size() > before.haggle().offers().size());
    }

    @Test
    void aDoubleTapOnAcceptMakesOneDeal() {
        int before = commits.size();
        flow.accept("accept");
        flow.accept("accept");
        assertEquals(before + 1, commits.size(), "the second tap waits for the first's commit, then is gone");
        saves.committed(lastCommit());
        assertNotNull(display.rendered.deal());
        flow.accept("accept");
        assertEquals(before + 1, commits.size(), "a deal shown is no longer a haggle to accept");
    }

    @Test
    void aFailedCommitStillShowsItsStepAndTheBannerClearsOnTheNextSave() {
        flow.accept("accept");
        saves.commitFailed(lastCommit(), SaveProblem.STORAGE_FULL);
        assertNotNull(display.rendered.deal(), "play goes on (F15 AC4)");
        assertFalse(display.health.isOk());
        assertEquals(SaveProblem.STORAGE_FULL, display.health.problem());
        flow.next("continue");
        saves.committed(lastCommit());
        assertTrue(display.health.isOk());
        toTheNextHaggle();
        assertNotNull(display.rendered.haggle(), "the next customer, served at the stall");
    }

    /** The haggle's row of APP-FLOW §1.7: back pauses, and never walks away; Pause's own back is Resume. */
    @Test
    void backPausesAndNeverWalksAway() {
        int before = commits.size();
        flow.backFromHaggle();
        assertTrue(display.paused);
        assertEquals(before, commits.size());
        flow.offer("offer");
        flow.walkAway("walk");
        assertEquals(before, commits.size(), "paused, every tap rests");
        flow.resume();
        assertFalse(display.paused);
        assertNotNull(display.rendered.haggle());
    }

    /** While a step is saving, back waits like any tap: it doesn't pause over a commit in flight. */
    @Test
    void backWaitsWhileAStepIsSaving() {
        flow.offer("offer");
        flow.backFromHaggle();
        assertFalse(display.paused);
        saves.committed(lastCommit());
        flow.backFromHaggle();
        assertTrue(display.paused);
    }

    /**
     * A result's back is its card's Continue (Cards.finish), which is the flow's next: back to the stall once it's
     * saved, where the player chooses whom to serve (F6 AC3; Phase 14).
     */
    @Test
    void aResultsContinue_goesBackToTheStall_onceSaved_whereTheNextIsServed() {
        flow.accept("accept");
        saves.committed(lastCommit());
        assertNotNull(display.rendered.deal());
        flow.backFromHaggle();
        assertFalse(display.paused, "no Pause over a result");
        flow.next("continue");
        assertTrue(flow.active(), "nothing changes before the commit");
        assertNull(backAtStall);
        saves.committed(lastCommit());
        assertFalse(flow.active(), "at the stall, the haggle shows nothing");
        assertNotNull(backAtStall);
        assertSame(backAtStall, stall.shown());
        assertFalse(backAtStall.haggling());
        int before = commits.size();
        flow.offer("offer");
        flow.walkAway("walk");
        flow.pause();
        assertEquals(before, commits.size(), "a haggle's taps do nothing at the stall");
        assertFalse(display.paused);
        toTheNextHaggle();
        assertNotNull(display.rendered.haggle());
    }

    @Test
    void walkingAwayEndsInALesson() {
        flow.walkAway("walk");
        saves.committed(lastCommit());
        if (display.rendered.haggle() != null) {
            assertTrue(display.rendered.haggle().calledBack(), "still haggling only after a call-back");
            flow.walkAway("walk again");
            saves.committed(lastCommit());
        }
        assertNull(display.rendered.haggle());
        assertTrue(display.rendered.walkedAway().lessonLineId().startsWith("lesson_"));
    }

    /**
     * EF-1 (Phase 22): the first seller left without a deal, so Continue shows the second one's haggle on this same
     * screen, once saved, and the stall opens only after that one, with its one hint.
     */
    @Test
    void afterTheFirstSellersLesson_continueShowsTheSecondSeller_thenTheStallWithItsHint() {
        long first = display.rendered.haggle().visitId();
        leave();
        flow.next("continue");
        assertNull(display.rendered.haggle(), "nothing changes before the commit");
        saves.committed(lastCommit());
        assertTrue(flow.active());
        assertNull(backAtStall, "no stop at the stall");
        assertNotEquals(first, display.rendered.haggle().visitId());
        assertEquals(1, display.rendered.haggle().offers().size(), "from its first round");
        leave();
        flow.next("continue");
        saves.committed(lastCommit());
        assertFalse(flow.active());
        assertEquals(LineId.HINT_NO_DEAL, backAtStall.hintId());
        stall.dismissHint("got it");
        saves.committed(lastCommit());
        assertNull(stall.shown().hintId());
        int before = commits.size();
        stall.dismissHint("got it");
        assertEquals(before, commits.size(), "no hint, nothing committed");
    }

    /** The player walks away for good: a second time, if they were called back. */
    private void leave() {
        while (display.rendered.haggle() != null) {
            flow.walkAway("walk");
            saves.committed(lastCommit());
        }
    }

    @Test
    void aResultThatLandsWhilePausedTakesPauseDown() {
        flow.accept("accept");
        flow.pause();
        assertTrue(display.paused);
        saves.committed(lastCommit());
        assertFalse(display.paused, "never two cards");
        assertNotNull(display.rendered.deal());
    }

    /** F2 AC14: the lower of −25% and the market price first (the bazaar's nearest price under it). */
    @Test
    void theSliderStartsAtAPriceThatIsntALossThenAtYourLastOffer() {
        HaggleView view = display.rendered.haggle();
        long first = display.chosen;
        assertEquals(Math.min(chipPrice(view, -25), Content.pack().steps().floor(view.marketPrice())), first);
        flow.offer("offer");
        saves.committed(lastCommit());
        assertEquals(first, display.chosen, "offers only rise, so the slider starts at your last one");
    }

    @Test
    void shortOfCashTheSliderStartsAtAllYouCanPayNeverAtOneRupee() {
        for (int deal = 0; deal < 10; deal++) {
            HaggleView view = display.rendered.haggle();
            long wanted = Math.min(chipPrice(view, -25), Content.pack().steps().floor(view.marketPrice()));
            if (wanted > view.offerMax()) {
                assertEquals(view.offerMax(), display.chosen);
                return;
            }
            // Not short yet: pay his price, or walk if it's past your cash, and meet the next seller.
            if (view.acceptAvailable()) {
                flow.accept("accept");
            } else {
                flow.walkAway("walk");
            }
            saves.committed(lastCommit());
            flow.next("continue");
            saves.committed(lastCommit());
            toTheNextHaggle();
        }
        fail("cash never ran short in 10 sellers: the test needs another seed");
    }

    /**
     * Selling, the mirror (PRD F2; DESIGN §2.7, 3): first the higher of +25% and the market price, then your last
     * price, since it only comes down.
     * A buyer with patience for one offer starts elsewhere (the next test).
     */
    @Test
    void sellingTheSliderStartsAtMarketOrPlusTwentyFiveThenAtYourLastPrice() {
        until(view -> !view.buying() && view.patience() > 1, "a buyer with patience for more than one offer");
        HaggleView view = display.rendered.haggle();
        long best = Math.max(chipPrice(view, 25), Content.pack().steps().ceil(view.marketPrice()));
        assertEquals(Math.max(view.offerMin(), Math.min(view.offerMax(), best)), display.chosen);
        long asked = display.chosen;
        flow.offer("offer");
        saves.committed(lastCommit());
        if (display.rendered.haggle() != null) {
            assertEquals(asked, display.chosen, "your price only comes down, so the slider starts at your last");
            assertEquals(asked, display.rendered.haggle().offerMax());
        }
    }

    /** F2 AC6: "Last price?" names a firm price, then rests for the rest of the haggle. */
    @Test
    void lastPriceIsAskedOnce_thenItsChipRests() {
        assertTrue(display.rendered.haggle().lastPriceAvailable());
        flow.lastPrice("chip");
        saves.committed(lastCommit());
        HaggleView view = display.rendered.haggle();
        assertNotNull(view, "asking costs no patience, so the haggle goes on");
        assertFalse(view.lastPriceAvailable());
        assertEquals(view.firmPrice(), view.priceOnTable());
        int before = commits.size();
        flow.lastPrice("chip");
        assertEquals(before, commits.size(), "a second ask is refused, and nothing is committed");
        assertFalse(display.busy);
    }

    /** K8: wherever it starts, buying or selling, short of cash or not, the slider starts on the bazaar grid. */
    @Test
    void theSliderAlwaysStartsOnTheGrid() {
        BazaarSteps steps = Content.pack().steps();
        for (int customer = 0; customer < 30; customer++) {
            HaggleView view = display.rendered.haggle();
            if (view.offerAvailable()) {
                assertTrue(steps.isOnGrid(display.chosen), "₹" + display.chosen + " is off the grid");
                assertTrue(steps.isOnGrid(view.offerMax()) && steps.isOnGrid(view.offerMin()));
            }
            if (view.acceptAvailable()) {
                flow.accept("accept");
            } else {
                flow.walkAway("walk");
            }
            saves.committed(lastCommit());
            if (display.rendered.haggle() == null) {
                flow.next("continue");
                saves.committed(lastCommit());
                toTheNextHaggle();
            }
        }
    }

    @Test
    void aRebuiltScreenShowsTheSameStepAndTheSameChoice() {
        flow.choose(500);
        flow.pause();
        FakeDisplay rebuilt = new FakeDisplay();
        flow.attach(rebuilt);
        assertSame(flow.shown(), rebuilt.rendered);
        assertEquals(500, rebuilt.chosen);
        assertTrue(rebuilt.paused, "LC-2: Pause survives a rebuild");
    }

    /**
     * Phase 12a: a customer with patience for one offer (the busy shopper) starts the slider at the stop nearest
     * their price, so Offer straight away closes the deal instead of losing them (DESIGN §2.7, 3).
     */
    @Test
    void aOnePatienceCustomer_startsTheSliderNextToTheirPrice_andOfferStraightAwayCloses() {
        until(view -> view.patience() <= 1 && view.offers().size() == 1, "a customer with patience for one offer");
        HaggleView view = display.rendered.haggle();
        assertEquals(view.buying() ? view.offerMax() : view.offerMin(), display.chosen);
        flow.offer("offer");
        saves.committed(lastCommit());
        assertNull(display.rendered.haggle(), "their one offer ends the haggle");
        assertNotNull(display.rendered.deal(), "and it's a deal, at the offer");
        assertEquals(view.buying() ? view.offerMax() : view.offerMin(), display.rendered.deal().price());
    }

    /** F1: "Got it" saves the hint as seen and the next one shows; with none showing, it does nothing. */
    @Test
    void gotItOnAHint_showsTheNext_andWithNoneShowingDoesNothing() {
        String first = display.rendered.hintId();
        assertNotNull(first, "the first haggle has a hint");
        flow.dismissHint("got it");
        assertTrue(display.busy, "it waits for its commit, as every command does");
        saves.committed(lastCommit());
        assertNotEquals(first, display.rendered.hintId());
        while (display.rendered.hintId() != null) {
            flow.dismissHint("got it");
            saves.committed(lastCommit());
        }
        int before = commits.size();
        flow.dismissHint("got it");
        assertEquals(before, commits.size(), "no hint, nothing committed");
        assertFalse(display.busy);
    }

    /** Plays on, buying what's affordable and selling at the price, until {@code wanted} is haggling. */
    private void until(Predicate<HaggleView> wanted, String what) {
        for (int customer = 0; customer < 60; customer++) {
            HaggleView view = display.rendered.haggle();
            if (wanted.test(view)) {
                return;
            }
            if (view.acceptAvailable()) {
                flow.accept("accept");
            } else {
                flow.walkAway("walk");
            }
            saves.committed(lastCommit());
            if (display.rendered.haggle() == null) {
                flow.next("continue");
                saves.committed(lastCommit());
                toTheNextHaggle();
            }
        }
        fail("no " + what + " in 60 customers: the test needs another seed");
    }

    private static long chipPrice(HaggleView view, int percent) {
        for (HaggleView.Quick chip : view.quick()) {
            if (chip.percent() == percent) {
                return chip.price();
            }
        }
        throw new AssertionError("no " + percent + "% chip");
    }

    /**
     * At the stall, as a player would be: the first customer waiting is served; after the day's last, the next
     * day starts and the stall opens. Each step waits for its commit, as the stall's taps do.
     */
    private void toTheNextHaggle() {
        for (int step = 0; step < 6 && !flow.active(); step++) {
            StallStep at = stall.shown();
            if (at.evening()) {
                stall.startNextDay("start");
            } else if (at.morning()) {
                stall.open("open");
            } else {
                stall.serve(at.waiting().get(0).visitId(), "serve");
            }
            saves.committed(lastCommit());
        }
        assertTrue(flow.active(), "a customer is served");
    }

    private long lastCommit() {
        return commits.get(commits.size() - 1);
    }

    private static final class FakeDisplay implements HaggleDisplay {
        HaggleStep rendered;
        long chosen;
        boolean busy;
        Object tapped;
        boolean paused;
        SaveHealth health = SaveHealth.OK;

        @Override
        public void render(HaggleStep step, long chosenOffer) {
            rendered = step;
            chosen = chosenOffer;
        }

        @Override
        public void busy(boolean busy, Object tapped) {
            this.busy = busy;
            this.tapped = tapped;
        }

        @Override
        public void showPause(boolean paused) {
            this.paused = paused;
        }

        @Override
        public void saveHealth(SaveHealth health) {
            this.health = health;
        }
    }

    /**
     * "Earlier offers", once opened, stays open for the rest of that haggle, through a screen built again on a
     * font or display-size change (DV-2; DESIGN §6; code review 2026-12-10, finding 3). The next customer's starts
     * collapsed.
     */
    @Test
    void earlierOffersOpened_staysOpenForThatHaggle_whateverScreenShowsIt() {
        long visit = display.rendered.haggle().visitId();
        assertFalse(flow.historyOpened(visit));
        flow.openHistory(visit);
        flow.attach(new FakeDisplay());
        assertTrue(flow.historyOpened(visit), "a rebuilt screen asks the flow");
        assertFalse(flow.historyOpened(visit + 1), "another customer's history starts collapsed");
    }
}
