package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Evenings;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.io.File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The one next goal in words, from a new game to a shop's (PRD F7 AC1, AC4; Q7; Phase 19). */
class GoalWordsTest {

    @TempDir
    File dir;

    @BeforeEach
    void english() {
        Content.useVoice(Voice.ENGLISH);
    }

    /** F7 AC1: the bar is 20% full in a new game, and says whose gift that is. */
    @Test
    void aNewGamesBar_isLabelledAsPeriyappasGift() {
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> { }, 42L, 1);
        assertEquals("Shop: ₹1,600 of ₹8,000, Periyappa’s gift", GoalBar.words(game.stall().current().goal()));
    }

    /** F7 AC4, Q7: after the shop, the items to find; a full bar before it is just the bar. */
    @Test
    void afterTheShop_itCountsTheItemsFound() {
        Game game = Evenings.withTheBarFull(dir, (seq, document) -> { });
        assertEquals("Shop: ₹8,000 of ₹8,000", GoalBar.words(game.day().current().goal()));
        game.day().upgrade(game.turn());
        int found = game.stall().current().found();
        assertEquals("Find all 40 items: " + found + " found", GoalBar.words(game.day().current().goal()));
        assertEquals("Showroom: coming in an update", Strings.text(UiLine.SHOWROOM));
    }
}
