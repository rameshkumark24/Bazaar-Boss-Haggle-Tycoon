package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.WholeDays;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * DR1, over whole days (the final check, 2027-01-01): cash only ever moves by what the screen said the tap would do.
 * The other DR1 tests try one command at a time; this one plays every kind of day in a row, so a rupee that appears or
 * goes missing between two screens is caught at the tap that did it.
 */
class Dr01EveryRupeeIsAccountedForTest {

    private static final int SEEDS = 3;
    private static final int DAYS = 30;
    /** Too little for any deal, every third day: Periyappa's loan, and its repayment, are tried too. */
    private static final long LEFT = 100;

    @Test
    void dr01_everyTapOfWholeDays_movesCashByExactlyWhatItsScreenSaid() {
        Map<WholeDays.Money, Integer> seen = new EnumMap<>(WholeDays.Money.class);
        boolean shop = false;
        for (Habit habit : Habits.ALL) {
            for (long seed = 1; seed <= SEEDS; seed++) {
                RecordingSink sink = new RecordingSink();
                WholeDays play = new WholeDays(seed, habit, sink);
                int poorFrom = 3;
                while (play.days() < DAYS) {
                    if (play.days() == poorFrom && play.game().atStall() && !play.game().revealing()) {
                        play.emptyThePurse(LEFT);
                        poorFrom += 3;
                    }
                    play.tap();
                    assertEquals(play.cash(), Play.state(sink).player().cash(),
                            habit.id() + ", seed " + seed + ", " + play.last());
                }
                play.seen().forEach((kind, times) -> seen.merge(kind, times, Integer::sum));
                shop |= play.shop();
            }
        }
        for (WholeDays.Money kind : WholeDays.Money.values()) {
            assertTrue(seen.getOrDefault(kind, 0) >= 5, kind + " was only tried " + seen.get(kind) + " times: " + seen);
        }
        assertTrue(shop, "a stall became a shop, which takes no cash (F7 AC3)");
    }
}
