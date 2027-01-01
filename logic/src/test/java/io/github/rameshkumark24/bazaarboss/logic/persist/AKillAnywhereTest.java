package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.Habit;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import io.github.rameshkumark24.bazaarboss.logic.testing.WholeDays;
import org.junit.jupiter.api.Test;

/**
 * F15 AC1, over whole days (the final check, 2027-01-01): a game killed after every single tap, and opened again from
 * its last save each time, comes to the same save, byte for byte, as the one nobody interrupted. So nothing a player
 * did is lost or done twice, wherever Android stops the app.
 */
class AKillAnywhereTest {

    private static final int SEEDS = 2;
    private static final int DAYS = 14;

    @Test
    void f15_ac1_aGameKilledAfterEveryTap_isTheGameNobodyKilled() {
        int kills = 0;
        for (Habit habit : Habits.ALL) {
            for (long seed = 1; seed <= SEEDS; seed++) {
                RecordingSink quiet = new RecordingSink();
                RecordingSink killed = new RecordingSink();
                WholeDays undisturbed = new WholeDays(seed, habit, quiet);
                WholeDays interrupted = new WholeDays(seed, habit, killed);
                while (undisturbed.days() < DAYS) {
                    undisturbed.tap();
                    kills += interrupted.killAndOpenAgain() ? 1 : 0;
                    interrupted.tap();
                    assertEquals(Saves.json(quiet.last()), Saves.json(killed.last()),
                            habit.id() + ", seed " + seed + ", " + undisturbed.last());
                }
            }
        }
        assertTrue(kills > 2_000, "only " + kills + " kills");
    }
}
