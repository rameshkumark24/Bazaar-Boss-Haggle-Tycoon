package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The haggle screen's flow against a real game: what shows, when, and what back does (TRD §3.2; APP-FLOW
 * §1.7; HO-2, HO-3, IN-1). The writer is played by the test: it says when a commit is on disk.
 */
class HaggleFlowTest {

    private static final Clock CLOCK = new Clock() {
        @Override
        public long nowUtcMs() {
            return 1_795_000_000_000L;
        }

        @Override
        public long monotonicMs() {
            return 0;
        }

        @Override
        public int zoneOffsetMs(long utcMs) {
            return 19_800_000;
        }
    };

    private final List<Long> commits = new ArrayList<>();
    private final FakeDisplay display = new FakeDisplay();
    private HaggleFlow flow;

    @BeforeEach
    void startANewGame() {
        Game game = Game.newGame(ContentPackReader.slice(), CLOCK, (seq, document) -> commits.add(seq), 42L, 1);
        flow = new HaggleFlow(game);
        flow.attach(display);
        flow.committed(lastCommit());
    }

    @Test
    void anOfferShowsOnlyOnceItsCommitIsOnDisk() {
        HaggleStep before = display.rendered;
        flow.offer("offer");
        assertTrue(display.busy);
        assertEquals("offer", display.tapped);
        assertSame(before, display.rendered, "nothing new shows before the commit");
        flow.committed(lastCommit());
        assertFalse(display.busy);
        assertTrue(display.rendered.haggle().offers().size() > before.haggle().offers().size());
    }

    @Test
    void aDoubleTapOnAcceptMakesOneDeal() {
        int before = commits.size();
        flow.accept("accept");
        flow.accept("accept");
        assertEquals(before + 1, commits.size(), "the second tap waits for the first's commit, then is gone");
        flow.committed(lastCommit());
        assertNotNull(display.rendered.deal());
        flow.accept("accept");
        assertEquals(before + 1, commits.size(), "a deal shown is no longer a haggle to accept");
    }

    @Test
    void aFailedCommitStillShowsItsStepAndTheBannerClearsOnTheNextSave() {
        flow.accept("accept");
        flow.commitFailed(lastCommit(), SaveProblem.STORAGE_FULL);
        assertNotNull(display.rendered.deal(), "play goes on (F15 AC4)");
        assertFalse(display.health.isOk());
        assertEquals(SaveProblem.STORAGE_FULL, display.health.problem());
        flow.next("continue");
        flow.committed(lastCommit());
        assertTrue(display.health.isOk());
        assertNotNull(display.rendered.haggle(), "the next walk-in seller");
    }

    @Test
    void backPausesAndNeverWalksAway() {
        int before = commits.size();
        flow.back();
        assertTrue(display.paused);
        assertEquals(before, commits.size());
        flow.offer("offer");
        flow.walkAway("walk");
        assertEquals(before, commits.size(), "paused, every tap rests");
        flow.back();
        assertFalse(display.paused);
        assertNotNull(display.rendered.haggle());
    }

    @Test
    void backOnAResultTakesItsSafeChoiceContinue() {
        flow.accept("accept");
        flow.committed(lastCommit());
        assertNotNull(display.rendered.deal());
        flow.back();
        flow.committed(lastCommit());
        assertNotNull(display.rendered.haggle());
    }

    @Test
    void walkingAwayEndsInALesson() {
        flow.walkAway("walk");
        flow.committed(lastCommit());
        assertNull(display.rendered.haggle());
        assertTrue(display.rendered.walkedAway().lessonLineId().startsWith("lesson_"));
    }

    @Test
    void aResultThatLandsWhilePausedTakesPauseDown() {
        flow.accept("accept");
        flow.pause();
        assertTrue(display.paused);
        flow.committed(lastCommit());
        assertFalse(display.paused, "never two cards");
        assertNotNull(display.rendered.deal());
    }

    @Test
    void theSliderStartsAtMinusTwentyFiveThenAtYourLastOffer() {
        long minus25 = 0;
        for (HaggleView.Quick chip : display.rendered.haggle().quick()) {
            if (chip.percent() == -25) {
                minus25 = chip.price();
            }
        }
        assertEquals(minus25, display.chosen);
        flow.choose(minus25);
        flow.offer("offer");
        flow.committed(lastCommit());
        assertEquals(minus25, display.chosen, "offers only rise, so the slider starts at your last one");
    }

    @Test
    void shortOfCashTheSliderStartsAtAllYouCanPayNeverAtOneRupee() {
        for (int deal = 0; deal < 10; deal++) {
            HaggleView view = display.rendered.haggle();
            long minus25 = 0;
            for (HaggleView.Quick chip : view.quick()) {
                if (chip.percent() == -25) {
                    minus25 = chip.price();
                }
            }
            if (minus25 > view.offerMax()) {
                assertEquals(view.offerMax(), display.chosen);
                return;
            }
            // Not short yet: pay his price, or walk if it's past your cash, and meet the next seller.
            if (view.acceptAvailable()) {
                flow.accept("accept");
            } else {
                flow.walkAway("walk");
            }
            flow.committed(lastCommit());
            flow.next("continue");
            flow.committed(lastCommit());
        }
        fail("cash never ran short in 10 sellers: the test needs another seed");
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
}
