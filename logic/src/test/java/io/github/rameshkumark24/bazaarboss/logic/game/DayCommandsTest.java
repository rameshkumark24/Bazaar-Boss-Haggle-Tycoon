package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/** The day's end (PRD F10, F7; Phase 19): the kanakku, the upgrade once, and its card owed across a restart (LC-3). */
class DayCommandsTest {

    private final RecordingSink sink = new RecordingSink();

    @Test
    void theDaysLastCustomer_opensTheKanakku_withTheDaysDeals() {
        Game game = Play.toTheEvening(5, sink, 20);
        assertTrue(game.kanakkuOpen());
        assertTrue(game.stall().current().kanakkuOpen());
        DayStep day = game.day().current();
        assertEquals(1, day.dayNumber());
        assertFalse(day.kanakku().deals().isEmpty());
        assertTrue(Play.state(sink).day().deals().isEmpty(), "today is cleared (TRD §4.8)");
        assertEquals(Play.state(sink).player().reputation(), day.reputation());
    }

    /** APP-FLOW §1.3: a restart comes back to it, the same; Continue leads to the evening, and a restart stays there. */
    @Test
    void aRestartComesBackToIt_untilThePlayerIsDone() {
        Game game = Play.toTheEvening(5, sink, 20);
        DayStep before = game.day().current();

        Game again = Saves.resume(sink.last(), sink);
        assertTrue(again.kanakkuOpen());
        DayStep after = again.day().current();
        assertEquals(before.kanakku().deals().size(), after.kanakku().deals().size());
        assertEquals(before.kanakku().profit(), after.kanakku().profit());
        assertEquals(before.kanakku().teaserLineId(), after.kanakku().teaserLineId());

        StallStep evening = again.day().close(again.turn()).view();
        assertTrue(evening.evening());
        assertFalse(evening.kanakkuOpen());
        assertFalse(Saves.resume(sink.last(), new RecordingSink()).kanakkuOpen());
        assertEquals(Rejected.NOT_AVAILABLE, again.day().close(again.turn()).reason(), "closed already");
        assertTrue(again.stall().startNextDay(again.turn()).isOk());
        assertNull(Play.state(sink).day().kanakku(), "the next morning clears it");
    }

    @Test
    void withoutAFullBar_theresNoUpgrade() {
        Game game = Play.toTheEvening(5, sink, 20);
        assertFalse(game.day().current().canUpgrade());
        int commits = sink.commits();
        assertEquals(Rejected.NOT_AVAILABLE, game.day().upgrade(game.turn()).reason());
        assertEquals(commits, sink.commits(), "nothing is saved");
    }

    /** F7 AC3, F10 AC4: the button is here, it takes no cash, a double tap upgrades once, and the shop shows more. */
    @Test
    void theUpgrade_isFree_andHappensOnce() {
        Play.toTheEvening(5, sink, 20);
        RecordingSink after = new RecordingSink();
        Game game = Play.withTheBarFull(sink, after);
        long cash = game.day().current().cash();
        assertTrue(game.day().current().canUpgrade());
        assertTrue(game.day().current().goal().full());

        TurnRef tapped = game.turn();
        DayStep up = game.day().upgrade(tapped).view();
        assertEquals(Rejected.STALE_TURN, game.day().upgrade(tapped).reason(), "the second tap (IN-1)");
        assertEquals(Rejected.NOT_AVAILABLE, game.day().upgrade(game.turn()).reason(), "once per tier");
        assertEquals(cash, up.cash());
        assertNotNull(up.tierUp());
        assertEquals(4, up.tierUp().slotsBefore());
        assertEquals(6, up.tierUp().slotsNow());
        assertFalse(up.canUpgrade());
        assertEquals(GoalView.Kind.FIND_ALL, up.goal().kind(), "the next goal (Q7)");
        assertEquals(6, game.stall().current().slots().size());
    }

    /** LC-3: a kill with the card up shows it again; dismissed, it never comes back. */
    @Test
    void theTierUpCard_isOwedAcrossARestart_once() {
        Play.toTheEvening(5, sink, 20);
        RecordingSink after = new RecordingSink();
        Game game = Play.withTheBarFull(sink, after);
        game.day().upgrade(game.turn());

        Game again = Saves.resume(after.last(), after);
        assertTrue(again.kanakkuOpen());
        assertNotNull(again.day().current().tierUp(), "it was never seen");
        assertEquals(Rejected.NOT_AVAILABLE, again.day().close(again.turn()).reason(), "the card first");
        assertEquals(Rejected.NOT_AVAILABLE, again.stall().startNextDay(again.turn()).reason(), "the card first");

        Outcome<DayStep> seen = again.day().dismissTierUp(again.turn());
        assertNull(seen.view().tierUp());
        Game third = Saves.resume(after.last(), after);
        assertNull(third.day().current().tierUp(), "not a third time");
        assertEquals(Rejected.NOT_AVAILABLE, third.day().dismissTierUp(third.turn()).reason());
        assertEquals("shop", Play.state(after).player().tierId());
    }

    /** The bar stays full, so the next evening offers it again: nothing is lost by Continue (F7). */
    @Test
    void leavingTheUpgrade_keepsIt() {
        Play.toTheEvening(5, sink, 20);
        RecordingSink after = new RecordingSink();
        Game game = Play.withTheBarFull(sink, after);
        game.day().close(game.turn());
        assertEquals(Rejected.NOT_AVAILABLE, game.day().upgrade(game.turn()).reason(), "the kanakku is closed");
        game.stall().startNextDay(game.turn());
        game.stall().openStall(game.turn());
        game.stall().closeForTheDay(game.turn());
        assertTrue(game.day().current().canUpgrade());
        assertTrue(game.day().upgrade(game.turn()).isOk());
    }

    /** The shop's own slots are real: an item goes in the sixth, and a restart keeps it there (SV-3). */
    @Test
    void theShopsSixthSlot_holdsAnItem_acrossARestart() {
        Play.toTheEvening(5, sink, 20);
        RecordingSink after = new RecordingSink();
        Game game = Play.withTheBarFull(sink, after);
        game.day().upgrade(game.turn());
        game.day().dismissTierUp(game.turn());
        game.day().close(game.turn());
        long item = game.stall().current().slots().get(0).item().itemId();
        assertTrue(game.stall().takeOffDisplay(game.turn(), item).isOk());
        assertTrue(game.stall().putOnDisplay(game.turn(), item, 5).isOk());
        Game again = Saves.resume(after.last(), new RecordingSink());
        assertEquals(item, again.stall().current().slots().get(5).item().itemId());
        assertEquals(6, Packs.slice().tuning().stall().shopDisplaySlots());
    }
}
