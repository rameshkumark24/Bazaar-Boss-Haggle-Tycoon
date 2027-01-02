package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.WholeDays;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * F23 AC11, over whole days (Phase 30i): what the haggle says the customer's price would gain or lose, before Accept,
 * is what the result says it did. The same holds of an offer on the slider, which the customer then takes.
 */
class F23Ac11AcceptSaysWhatItDoesTest {

    private static final int SEEDS = 6;
    private static final int DAYS = 20;

    @Test
    void f23_ac11_whatAcceptSaysBeforeTheTap_isWhatTheResultSaysAfterIt() {
        Map<String, Integer> seen = new TreeMap<>();
        for (Habit habit : Habits.ALL) {
            for (long seed = 1; seed <= SEEDS; seed++) {
                WholeDays play = new WholeDays(seed, habit, new RecordingSink());
                while (play.days() < DAYS) {
                    HaggleView before = lookedOver(play.game(), seed % 2 == 0);
                    play.tap();
                    DealResult deal = before == null ? null : play.game().haggle().current().deal();
                    if (deal != null) {
                        long said = before.gain(deal.price());
                        long did = deal.bought() ? deal.marketGain() : deal.profit();
                        assertEquals(said, did, habit.id() + ", seed " + seed + ", " + play.last());
                        seen.merge(kind(before, deal, said), 1, Integer::sum);
                    }
                }
            }
        }
        for (String kind : new String[] {"accepted, bought at a loss", "accepted, bought at a gain",
                "accepted, sold at a loss", "accepted, sold at a gain", "accepted, a known fake, bought at a loss"}) {
            assertTrue(seen.getOrDefault(kind, 0) >= 5, kind + " hardly came up: " + seen);
        }
    }

    /** The haggle as the player sees it before the tap, or null outside one; a careful one has found every clue. */
    private static HaggleView lookedOver(Game game, boolean careful) {
        if (!game.haggling()) {
            return null;
        }
        HaggleView view = game.haggle().current().haggle();
        while (careful && view != null && view.inspectAvailable() && !view.lookEndsHaggle()) {
            view = game.haggle().inspect(game.turn()).view().haggle();
        }
        return view;
    }

    private static String kind(HaggleView before, DealResult deal, long gain) {
        return (deal.price() == before.priceOnTable() ? "accepted, " : "offered, ")
                + (before.knownFake() ? "a known fake, " : "") + (deal.bought() ? "bought" : "sold")
                + (gain == 0 ? " even" : gain > 0 ? " at a gain" : " at a loss");
    }
}
