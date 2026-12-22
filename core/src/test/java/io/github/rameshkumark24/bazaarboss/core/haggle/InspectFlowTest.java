package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Inspect over the haggle, through {@link HaggleFlow} against a real game (PRD F4; Q4; APP-FLOW row 4 and §1.7;
 * Phase 15): opening it is free; each "Look closer" shows once it's saved, for a point of patience; back waits
 * while a look saves; a rebuilt stack opens it again; and the look that takes the last point closes it, so the
 * haggle shows its Lesson (HE-12). The app's router is played by the test: opening Inspect attaches its display,
 * and closing it attaches the haggle's again, as {@code ScreenRouter.pop} and the haggle's {@code shown} do.
 */
class InspectFlowTest {

    private final List<Long> commits = new ArrayList<>();
    private final FakeDisplay haggle = new FakeDisplay();
    private final FakeDisplay inspect = new FakeDisplay();
    private int opened;
    private int closed;
    /** The writer's answers, as the launch wires them: to the game once, then the flow. */
    private final SaveResults saves = new SaveResults();
    private HaggleFlow flow;

    @Test
    void openingInspect_isFree_andEachLookShowsOnceItsCommitIsOnDisk() {
        atTheFirstSeller();
        int saved = commits.size();
        flow.openInspect("inspect");
        assertTrue(flow.inspecting());
        assertEquals(1, opened);
        assertEquals(saved, commits.size(), "opening Inspect commits nothing: only a look costs (Q4)");
        HaggleView before = inspect.rendered.haggle();
        assertEquals(0, before.inspect().found());
        assertEquals(before.aboutCustomer(Strings.LOOK_COSTS), InspectScreen.costLineId(before),
                "the panel says what a look costs");

        flow.inspect("look");
        assertTrue(inspect.busy);
        assertEquals("look", inspect.tapped);
        assertSame(before, inspect.rendered.haggle(), "nothing new shows before the commit");
        saves.committed(lastCommit());
        assertFalse(inspect.busy);
        HaggleView after = inspect.rendered.haggle();
        assertEquals(1, after.inspect().found(), "one clue a look");
        assertNotNull(after.inspect().rows().get(0).lineId(), "the first clue, in the item's order, in words");
        assertEquals(before.patience() - 1, after.patience(), "a point of patience a look");
        assertEquals(before.offers().size(), after.offers().size(), "a look isn't an offer");
    }

    @Test
    void backOnInspect_waitsWhileALookSaves_thenGoesBackToTheHaggle() {
        atTheFirstSeller();
        flow.openInspect("inspect");
        flow.inspect("look");
        flow.closeInspect();
        assertTrue(flow.inspecting(), "back waits while a look saves, like any tap");
        assertEquals(0, closed);
        saves.committed(lastCommit());
        flow.closeInspect();
        assertFalse(flow.inspecting());
        assertEquals(1, closed);
        assertEquals(1, haggle.rendered.haggle().inspect().found(), "the haggle shows what was found");
    }

    @Test
    void inspectWaitsForPause_andForASaveInFlight() {
        atTheFirstSeller();
        flow.pause();
        flow.openInspect("inspect");
        assertFalse(flow.inspecting(), "nothing opens behind the Pause card");
        flow.resume();
        flow.offer("offer");
        flow.openInspect("inspect");
        assertFalse(flow.inspecting(), "nor while an offer is saving");
        saves.committed(lastCommit());
        flow.openInspect("inspect");
        assertTrue(flow.inspecting());
        flow.pause();
        assertTrue(inspect.paused, "Pause shows over Inspect");
        int saved = commits.size();
        flow.inspect("look");
        flow.closeInspect();
        assertEquals(saved, commits.size(), "no look behind the Pause card");
        assertTrue(flow.inspecting(), "and back takes Resume, the card's, not Inspect's");
    }

    /** LC-2: a font-size change builds the screens again; Inspect opens again, showing the same step. */
    @Test
    void aRebuiltStack_opensInspectAgain_atTheSameStep() {
        atTheFirstSeller();
        flow.openInspect("inspect");
        flow.inspect("look");
        saves.committed(lastCommit());
        FakeDisplay rebuilt = new FakeDisplay();
        flow.attach(rebuilt);
        assertTrue(flow.inspecting(), "the app asks the flow whether to open Inspect");
        assertSame(inspect.rendered, rebuilt.rendered);
    }

    /**
     * HE-12: a customer with one point of patience left; the look takes it, the haggle ends as a walk-away with
     * Inspect's own Lesson, and Inspect closes so the haggle shows it. Inspect never draws the result.
     */
    @Test
    void he12_theLookThatTakesTheLastPoint_closesInspect_andTheHaggleShowsTheLesson() {
        atACustomerWithOnePointOfPatience();
        flow.openInspect("inspect");
        HaggleStep beforeLook = inspect.rendered;
        assertEquals(1, beforeLook.haggle().patience());
        assertEquals(beforeLook.haggle().aboutCustomer(Strings.LOOK_LAST), InspectScreen.costLineId(beforeLook.haggle()),
                "the panel warns that this look is the customer's last point");
        flow.inspect("look");
        assertEquals(0, closed, "nothing closes before the commit");
        saves.committed(lastCommit());
        assertFalse(flow.inspecting());
        assertEquals(1, closed, "Inspect closes");
        assertSame(beforeLook, inspect.rendered, "Inspect never draws the result");
        assertNull(haggle.rendered.haggle());
        assertNotNull(haggle.rendered.walkedAway(), "the haggle shows the walk-away");
        assertEquals(beforeLook.haggle().aboutCustomer(LineId.LESSON_INSPECTED),
                haggle.rendered.walkedAway().lessonLineId(), "Inspect's own Lesson, about this customer");
        assertFalse(haggle.busy);
    }

    /** A new game's first seller, the walk-in seller with the brass lamp: their haggle, on the haggle display. */
    private void atTheFirstSeller() {
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> commits.add(seq), 42L, 1);
        wire(game);
    }

    /**
     * A customer with one point of patience left whose item has a clue to find: the busy shopper, who buys the
     * lamp the player has just bought. Some seed's first customer after the first deal is one.
     */
    private void atACustomerWithOnePointOfPatience() {
        for (long seed = 1; seed <= 200; seed++) {
            commits.clear();
            Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> commits.add(seq), seed, 1);
            game.haggle().accept(game.turn());
            game.haggle().continueToNext(game.turn());
            List<StallStep.Waiting> waiting = game.stall().current().waiting();
            if (waiting.isEmpty()) {
                continue;
            }
            game.stall().serve(game.turn(), waiting.get(0).visitId());
            HaggleView view = game.haggle().current().haggle();
            if (view.patience() == 1 && view.inspectAvailable()) {
                wire(game);
                return;
            }
        }
        throw new AssertionError("no seed from 1 to 200 serves a customer with one point of patience first");
    }

    /** As the app wires it: Inspect's display on top once opened, the haggle's again once closed. */
    private void wire(Game game) {
        flow = new HaggleFlow(game);
        saves.connect(game, flow);
        flow.onInspect(() -> {
            opened++;
            flow.attach(inspect);
        }, () -> {
            closed++;
            flow.attach(haggle);
        });
        flow.attach(haggle);
        saves.committed(lastCommit());
    }

    private long lastCommit() {
        return commits.get(commits.size() - 1);
    }

    private static final class FakeDisplay implements HaggleDisplay {
        HaggleStep rendered;
        boolean busy;
        Object tapped;
        boolean paused;

        @Override
        public void render(HaggleStep step, long chosenOffer) {
            rendered = step;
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
        }
    }
}
