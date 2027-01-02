package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;

/**
 * The hour the bazaar is in, for the light behind every screen (PRD F23; DESIGN §2.3; Phase 30h): morning before the
 * stall opens, dusk once the day is over, and between them by how many of the day's customers have gone. No clock moves
 * it: it waits for the player, and it's never the phone's own hour. Nothing else in the game asks for it.
 */
public enum TimeOfDay {
    MORNING,
    DAY,
    AFTERNOON,
    DUSK;

    /** Asked at every frame, so nothing is made each time. */
    private static final TimeOfDay[] HOURS = values();

    static TimeOfDay of(DayState day) {
        return day.phase() == DayPhase.MORNING ? MORNING : day.phase() == DayPhase.EVENING ? DUSK
                : HOURS[day.quartersGone()];
    }
}
