package io.github.rameshkumark24.bazaarboss.core.kanakku;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.SaveResults;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.stall.StallFlow;
import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Evenings;
import io.github.rameshkumark24.bazaarboss.logic.game.DayStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.player.TierUpView;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The day end's flow against a real game (PRD F10, F7; LC-3; Phase 19): it opens once the day's last commit is on
 * disk, whoever ended the day; the upgrade happens once and shows its card once; and Continue leads to the stall's
 * evening. The writer is played by the test, through {@link SaveResults} as the launch wires it.
 */
class KanakkuFlowTest {

    @TempDir
    File dir;

    private final List<Long> commits = new ArrayList<>();
    private final List<byte[]> documents = new ArrayList<>();
    private SaveResults saves = new SaveResults();
    private final FakeDisplay display = new FakeDisplay();
    private StallStep evening;
    private KanakkuFlow kanakku;

    /** "Close for the day" ends the day at the stall: the kanakku opens once that's saved, never before. */
    @Test
    void closingTheDay_opensTheKanakku_onlyOnceSaved() {
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, this::committed, 42L, 1);
        HaggleFlow haggle = new HaggleFlow(game);
        StallFlow stall = new StallFlow(game);
        KanakkuFlow flow = new KanakkuFlow(game);
        saves.connect(game, haggle, stall, flow);
        int[] opened = {0};
        stall.onKanakku(() -> {
            assertTrue(flow.begin());
            opened[0]++;
        });
        haggle.onBackAtStall(stall::backAtStall);
        assertFalse(flow.active(), "the day is still on");

        haggle.accept(null);
        saved();
        haggle.next(null);
        saved();
        assertEquals(0, opened[0]);
        stall.closeForTheDay(null);
        assertEquals(0, opened[0], "not before it's on disk");
        saved();
        assertEquals(1, opened[0]);
        assertTrue(flow.active());
        assertEquals(1, flow.shown().dayNumber());
        assertEquals(1, flow.shown().kanakku().deals().size());
    }

    /** Continue, and back: the stall's evening, once saved, and the day stays finished (PRD §7.7). */
    @Test
    void continueLeadsToTheEvening_once_andTheDayStaysDone() {
        start(Evenings.first(this::committed));
        int before = commits.size();
        kanakku.next("next");
        kanakku.next("next");
        assertEquals(before + 1, commits.size(), "a double tap saves once (IN-1)");
        assertNull(evening, "not before it's on disk");
        assertTrue(display.busy);
        saved();
        assertTrue(evening.evening());
        assertFalse(evening.kanakkuOpen());
        assertFalse(kanakku.active());
    }

    @Test
    void withoutAFullBar_theUpgradeDoesNothing() {
        start(Evenings.first(this::committed));
        int before = commits.size();
        assertFalse(display.step.canUpgrade());
        kanakku.upgrade("upgrade");
        kanakku.dismissTierUp("continue");
        assertEquals(before, commits.size());
        assertFalse(kanakku.isBusy());
    }

    /** F7 AC3: one tap, one upgrade, its card once, and no cash taken; then Continue works again. */
    @Test
    void theUpgrade_showsItsCardOnce_andTheDayGoesOn() {
        start(Evenings.withTheBarFull(dir, this::committed));
        long cash = display.step.cash();
        assertTrue(display.step.canUpgrade());
        kanakku.upgrade("upgrade");
        kanakku.upgrade("upgrade");
        assertEquals(1, commits.size());
        assertNull(display.card, "not before it's on disk");
        saved();
        assertNotNull(display.card);
        assertEquals(cash, display.step.cash());
        assertFalse(display.step.canUpgrade());

        kanakku.next("next");
        assertEquals(1, commits.size(), "the card first");
        kanakku.dismissTierUp("continue");
        saved();
        assertNull(display.card);
        kanakku.next("next");
        saved();
        assertTrue(evening.shop());
        assertEquals(6, evening.slots().size());
    }

    /** LC-3, through the flow: killed with the card up, the next launch shows it; dismissed, never again. */
    @Test
    void theCard_isBackAfterARestart_andNotAThirdTime() {
        start(Evenings.withTheBarFull(dir, this::committed));
        kanakku.upgrade("upgrade");
        saved();

        start(Evenings.resumed(dir, documents.get(documents.size() - 1), this::committed));
        assertTrue(kanakku.active(), "the launch opens on the kanakku");
        assertNotNull(display.card);
        kanakku.dismissTierUp("continue");
        saved();

        start(Evenings.resumed(dir, documents.get(documents.size() - 1), this::committed));
        assertTrue(kanakku.active());
        assertNull(display.card);
    }

    /** F15 AC4: with the storage full the upgrade still shows, and the banner says why. */
    @Test
    void aFailedSave_stillShowsTheUpgrade_andTheBanner() {
        start(Evenings.withTheBarFull(dir, this::committed));
        kanakku.upgrade("upgrade");
        saves.commitFailed(commits.get(commits.size() - 1), SaveProblem.STORAGE_FULL);
        assertNotNull(display.card, "play goes on");
        assertEquals(SaveProblem.STORAGE_FULL, display.health.problem());
        kanakku.dismissTierUp("continue");
        saved();
        assertTrue(display.health.isOk());
    }

    /** LC-2: a rebuilt screen shows the same day and card, still busy if a commit is running. */
    @Test
    void aRebuiltScreen_showsTheSame() {
        start(Evenings.withTheBarFull(dir, this::committed));
        kanakku.upgrade("upgrade");
        saved();
        kanakku.dismissTierUp("continue");
        FakeDisplay rebuilt = new FakeDisplay();
        kanakku.attach(rebuilt);
        assertSame(kanakku.shown(), rebuilt.step);
        assertNotNull(rebuilt.card);
        assertTrue(rebuilt.busy);
    }

    /** A launch on this game: its own answers from the writer, its flow and its screen. */
    private void start(Game game) {
        saves = new SaveResults();
        kanakku = new KanakkuFlow(game);
        saves.connect(game, kanakku);
        kanakku.onBackAtStall(step -> evening = step);
        kanakku.attach(display);
        if (!commits.isEmpty()) {
            saved();
        }
        commits.clear();
    }

    private void committed(long seq, byte[] document) {
        commits.add(seq);
        documents.add(document);
    }

    /** The writer: everything queued so far is on disk. */
    private void saved() {
        saves.committed(commits.get(commits.size() - 1));
    }

    private static final class FakeDisplay implements KanakkuDisplay {
        DayStep step;
        TierUpView card;
        boolean busy;
        SaveHealth health;

        @Override
        public void render(DayStep next) {
            step = next;
        }

        @Override
        public void showTierUp(TierUpView tierUp) {
            card = tierUp;
        }

        @Override
        public void busy(boolean now, Object tapped) {
            busy = now;
        }

        @Override
        public void saveHealth(SaveHealth now) {
            health = now;
        }
    }
}
