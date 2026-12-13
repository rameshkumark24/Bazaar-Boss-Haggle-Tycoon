package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;

/**
 * The one fixed clock for {@code core}'s tests (Phase 11a): the replays' slice day, 26 Nov 2026 at 10:00 in India
 * (epoch day 20,783), as {@code logic.game.Replay} and logic's {@code FakeClock} give it, so a save written in a
 * test can be compared with a golden replay's. It never moves.
 */
public final class Clocks {

    public static final Clock SLICE_DAY = new Clock() {
        @Override
        public long nowUtcMs() {
            return 20_783L * 86_400_000L + 16_200_000L;
        }

        @Override
        public long monotonicMs() {
            return 0;
        }

        @Override
        public int zoneOffsetMs(long utcMs) {
            return 19_800_000;
        }
    };

    private Clocks() {
    }
}
