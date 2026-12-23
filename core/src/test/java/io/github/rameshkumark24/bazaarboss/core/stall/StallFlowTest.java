package io.github.rameshkumark24.bazaarboss.core.stall;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The stall's flow against a real game (PRD F6; DR40; TRD §3.2; IN-1): what shows, when, and what it asks of
 * the app. The writer is played by the test: it says when a commit is on disk. The haggle's flow is wired as the
 * app wires it, so a customer can be served and their result continued back to the stall.
 */
class StallFlowTest {

    private final List<Long> commits = new ArrayList<>();
    private final FakeDisplay display = new FakeDisplay();
    /** The writer's answers, as the launch wires them: to the game once, then each flow. */
    private final SaveResults saves = new SaveResults();
    private HaggleFlow haggle;
    private StallFlow stall;
    private int haggles;
    private int daysEnded;

    @BeforeEach
    void startANewGame() {
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> commits.add(seq), 42L, 1);
        haggle = new HaggleFlow(game);
        stall = new StallFlow(game);
        saves.connect(game, haggle, stall);
        stall.onServe(() -> {
            haggles++;
            haggle.begin();
        });
        stall.onDayEnded(() -> daysEnded++);
        haggle.onBackAtStall(stall::backAtStall);
        stall.attach(display);
        committed();
    }

    /** A new game opens on its first haggle, with the stall under it (APP-FLOW §1.2: first launch). */
    @Test
    void aNewGame_isHaggling_andTheStallUnderItIsTrading() {
        assertTrue(haggle.active());
        assertTrue(display.rendered.trading());
        assertTrue(display.rendered.haggling());
        assertFalse(display.rendered.canClose(), "no Close for the day over a haggle");
    }

    /** Continue's step comes to the stall once saved; serving the next waits for its own commit (HO-2). */
    @Test
    void servingWaitsForItsCommit_thenOpensTheHaggle() {
        toTheStall();
        StallStep at = display.rendered;
        assertTrue(at.trading());
        assertFalse(at.waiting().isEmpty(), "the line fills as each haggle ends (DR40)");
        int before = haggles;
        stall.serve(at.waiting().get(0).visitId(), "row");
        assertTrue(display.busy);
        assertEquals(before, haggles, "nothing opens before the commit");
        stall.serve(at.waiting().get(0).visitId(), "row");
        int afterTaps = commits.size();
        committed();
        assertFalse(display.busy);
        assertEquals(before + 1, haggles, "one haggle, however many taps");
        assertTrue(haggle.active());
        assertEquals(afterTaps, commits.size());
    }

    /** IN-1: a tap the stall no longer allows commits nothing, and the stall shows what's true now. */
    @Test
    void aStaleTap_commitsNothing_andShowsTheStallAsItIs() {
        toTheStall();
        int before = commits.size();
        stall.serve(-1, "row");
        stall.startNextDay("start");
        stall.open("open");
        assertEquals(before, commits.size());
        assertFalse(display.busy);
        assertTrue(display.rendered.trading());
    }

    /**
     * "Close for the day" (DR40): anyone waiting leaves quietly, the evening shows "Day 1 done", and the backups
     * rotate once, after the day's last commit (SV-8). Start Day 2 is a new morning; Open the stall, trading.
     */
    @Test
    void closeForTheDay_endsTheDay_rotatesOnce_andTheNextDayOpens() {
        toTheStall();
        assertTrue(display.rendered.canClose());
        stall.closeForTheDay("close");
        assertEquals(0, daysEnded, "not before its commit is on disk");
        committed();
        assertTrue(display.rendered.evening());
        assertTrue(display.rendered.waiting().isEmpty(), "those waiting left quietly");
        assertEquals(1, daysEnded);
        assertEquals(1, display.rendered.dayNumber());
        stall.startNextDay("start");
        committed();
        assertTrue(display.rendered.morning());
        assertEquals(2, display.rendered.dayNumber());
        stall.open("open");
        committed();
        assertTrue(display.rendered.trading());
        assertFalse(display.rendered.waiting().isEmpty(), "the day's first customers arrive");
        assertEquals(1, daysEnded, "a morning and an opening end no day");
    }

    /** F6 AC7: the day's last result, continued, ends the day: the stall's evening, and one rotation. */
    @Test
    void theDaysLastCustomer_continued_bringsTheEvening() {
        for (int customer = 0; customer < 12 && !display.rendered.evening(); customer++) {
            finishTheHaggle();
            if (!display.rendered.evening()) {
                StallStep at = display.rendered;
                stall.serve(at.waiting().get(0).visitId(), "row");
                committed();
            }
        }
        assertTrue(display.rendered.evening(), "a day is 5–8 customers (DR40)");
        assertFalse(haggle.active());
        assertEquals(1, daysEnded);
    }

    /**
     * F6 AC2: an item off display, then back on, each once saved. A displayed item's tap needs no question. While
     * trading, a waiting buyer may hold the one item (DR40), so this is the next morning's, when nobody waits.
     */
    @Test
    void anItem_comesOffDisplay_andGoesBackOn() {
        toTheStall();
        stall.closeForTheDay("close");
        committed();
        stall.startNextDay("start");
        committed();
        assertTrue(display.rendered.morning());
        StallStep.Item item = null;
        for (StallStep.Slot slot : display.rendered.slots()) {
            if (slot.item() != null) {
                assertFalse(slot.item().spokenFor(), "nobody holds anything in the morning");
                item = slot.item();
            }
        }
        assertNotNull(item, "the first deal bought something, and it went on display (F6 AC8)");
        stall.takeOffDisplay(item.itemId(), null);
        committed();
        assertEquals(1, display.rendered.offDisplay().size());
        int empty = -1;
        for (StallStep.Slot slot : display.rendered.slots()) {
            if (slot.item() == null && empty < 0) {
                empty = slot.slot();
            }
        }
        stall.putOnDisplay(item.itemId(), empty, null);
        committed();
        assertTrue(display.rendered.offDisplay().isEmpty());
        assertEquals(item.itemId(), display.rendered.slots().get(empty).item().itemId());
    }

    /** F15 AC4 at the stall: a failed commit still shows its step, and the banner says so until the next save. */
    @Test
    void aFailedCommit_stillShowsItsStep_andTheBannerGoesOnTheNextSave() {
        toTheStall();
        stall.closeForTheDay("close");
        saves.commitFailed(lastCommit(), SaveProblem.STORAGE_FULL);
        assertTrue(display.rendered.evening(), "play goes on");
        assertEquals(SaveProblem.STORAGE_FULL, display.health.problem());
        stall.startNextDay("start");
        committed();
        assertTrue(display.health.isOk());
    }

    /** LC-2: a rebuilt screen shows the same step, still busy if a commit is running. */
    @Test
    void aRebuiltScreen_showsTheSameStep() {
        toTheStall();
        stall.closeForTheDay("close");
        FakeDisplay rebuilt = new FakeDisplay();
        stall.attach(rebuilt);
        assertSame(stall.shown(), rebuilt.rendered);
        assertTrue(rebuilt.busy);
    }

    /** The first haggle accepted or walked, its result continued: the stall, between customers. */
    private void toTheStall() {
        finishTheHaggle();
        assertFalse(haggle.active());
        assertNull(display.rendered.noticeLineId());
    }

    /** The haggle open ends: its price taken if the cash allows, else walked from; then Continue, once saved. */
    private void finishTheHaggle() {
        for (int round = 0; round < 3 && haggle.shown().haggle() != null; round++) {
            if (haggle.shown().haggle().acceptAvailable()) {
                haggle.accept("accept");
            } else {
                haggle.walkAway("walk");
            }
            committed();
        }
        haggle.next("continue");
        committed();
    }

    /** The writer: everything queued so far is on disk, told to the game and both flows as the launch tells them. */
    private void committed() {
        saves.committed(lastCommit());
    }

    private long lastCommit() {
        return commits.get(commits.size() - 1);
    }

    private static final class FakeDisplay implements StallDisplay {
        StallStep rendered;
        boolean busy;
        SaveHealth health = SaveHealth.OK;

        @Override
        public void render(StallStep step) {
            rendered = step;
        }

        @Override
        public void showCard(StallCardFlow.Card card) {
            assertNull(card, "nobody in these games is broke");
        }

        @Override
        public void busy(boolean busy, Object tapped) {
            this.busy = busy;
        }

        @Override
        public void saveHealth(SaveHealth health) {
            this.health = health;
        }
    }
}
