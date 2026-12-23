package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.content.SpecialDef;
import io.github.rameshkumark24.bazaarboss.logic.day.Specials;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;

/** Tests that live by the phone's calendar (DR26, DR28): a clock on the day whose special is wanted. */
public final class Days {

    private Days() {
    }

    /** The calendar day this clock says it is, where the phone is. */
    public static long today(FakeClock clock) {
        return Dates.localEpochDay(clock.nowUtcMs(), clock.zoneOffsetMs(clock.nowUtcMs()));
    }

    /** That day's special. */
    public static SpecialDef special(FakeClock clock) {
        return Specials.of(today(clock), Packs.slice().specials());
    }

    /** The clock on the first day, from the slice's, whose special is a lot, or is a visitor. */
    public static FakeClock whoseSpecialIs(boolean lot) {
        FakeClock clock = FakeClock.sliceDay();
        while (special(clock).lot() != lot) {
            forward(clock, 1);
        }
        return clock;
    }

    /** The clock moves this many days on, or back. */
    public static FakeClock forward(FakeClock clock, int days) {
        clock.advance(days * Dates.MS_PER_DAY);
        return clock;
    }

    /** A new game on this clock and seed, its first day closed, and the next morning at the stall, the day noted. */
    public static Game morning(long seed, FakeClock clock, RecordingSink sink) {
        Game game = Game.newGame(Packs.slice(), clock, sink, seed, Saves.VERSION_CODE);
        Play.accept(game);
        game.haggle().continueToNext(game.turn());
        if (!game.stall().closeForTheDay(game.turn()).isOk() || !game.stall().startNextDay(game.turn()).isOk()) {
            throw new AssertionError("seed " + seed + ": the first day ends, and the next morning comes");
        }
        game.comeBack().noteDay(clock);
        return game;
    }
}
