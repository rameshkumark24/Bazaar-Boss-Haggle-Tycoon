package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import io.github.rameshkumark24.bazaarboss.logic.testing.WholeDays;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

/** The light's hours (PRD F23 AC10; Phase 30h): they follow the day's customers, in order, and never go back. */
class TimeOfDayTest {

    /** The first customer of a new game is met in the morning, and the evening, whenever it's closed, is dusk. */
    @Test
    void aNewGameOpensInTheMorning_andTheDayEndsAtDusk() {
        RecordingSink sink = new RecordingSink();
        assertEquals(TimeOfDay.MORNING, Saves.newGame(1, sink).timeOfDay());
        Game evening = Play.toTheEvening(1, sink, 1);
        assertEquals(TimeOfDay.DUSK, evening.timeOfDay(), "closed after its first customer");
        evening.day().close(evening.turn());
        assertTrue(evening.stall().startNextDay(evening.turn()).isOk());
        assertEquals(TimeOfDay.MORNING, evening.timeOfDay(), "the next day");
    }

    /**
     * Whole market days, tap by tap, with their auctions, and the specials' visitors, who come unplanned: each hour is
     * the one the customers gone make it, none comes before its turn, and a game closed there opens in the same light.
     */
    @Test
    void theHoursFollowTheDaysCustomers_andNeverGoBack() {
        int whole = 0;
        int days = 0;
        for (long seed = 1; seed <= 8; seed++) {
            RecordingSink sink = new RecordingSink();
            WholeDays play = new WholeDays(seed, Habits.ALL.get((int) seed % Habits.ALL.size()), sink);
            EnumSet<TimeOfDay> seen = EnumSet.noneOf(TimeOfDay.class);
            TimeOfDay before = TimeOfDay.MORNING;
            while (play.days() < 12) {
                int day = play.days();
                play.tap();
                TimeOfDay now = play.game().timeOfDay();
                String when = "seed " + seed + ", " + play.last();
                if (play.days() > day) {
                    assertEquals(TimeOfDay.DUSK, before, when + ": the day before it ended");
                    assertEquals(TimeOfDay.MORNING, now, when);
                    days++;
                    whole += seen.size() == TimeOfDay.values().length ? 1 : 0;
                    seen.clear();
                } else {
                    assertTrue(now.compareTo(before) >= 0, when + ": from " + before + " to " + now);
                }
                assertEquals(byTheCustomers(Play.state(sink).day()), now, when);
                assertEquals(now, Saves.resume(sink.last(), new RecordingSink()).timeOfDay(), when + ": opened again");
                seen.add(now);
                before = now;
            }
        }
        assertEquals(96, days);
        assertTrue(whole > 80, "the whole day's light on " + whole + " of " + days + " days");
    }

    /** PRD F23's own words: whoever is haggling counts once they've gone. */
    private static TimeOfDay byTheCustomers(DayState day) {
        if (day.phase() != DayPhase.TRADING) {
            return day.phase() == DayPhase.MORNING ? TimeOfDay.MORNING : TimeOfDay.DUSK;
        }
        double gone = 0;
        double toServe = day.toCome().size();
        for (Visit visit : day.visits()) {
            gone += visit.status() == VisitStatus.DONE || visit.status() == VisitStatus.LEFT ? 1 : 0;
            toServe += visit.status() == VisitStatus.WAITING ? 1 : 0;
        }
        double share = gone == 0 ? 0 : gone / (gone + toServe);
        return share < 0.25 ? TimeOfDay.MORNING : share < 0.5 ? TimeOfDay.DAY
                : share < 0.75 ? TimeOfDay.AFTERNOON : TimeOfDay.DUSK;
    }
}
