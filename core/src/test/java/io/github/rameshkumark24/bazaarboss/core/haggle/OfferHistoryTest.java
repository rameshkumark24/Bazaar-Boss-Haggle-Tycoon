package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Which rounds the offer history shows (DV-2): every one, whole or once the player taps "Earlier offers"; the
 * last two when the haggle's middle can't hold them all. A round is one of your offers and the answer to it; the
 * opening price is a round of its own. Played through a real game.
 */
class OfferHistoryTest {

    private static final Clock CLOCK = new Clock() {
        @Override
        public long nowUtcMs() {
            return 1_795_000_000_000L;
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

    @Test
    void whole_everyLineShows() {
        Game game = newGame(42);
        for (int offers = 0; offers <= 3; offers++) {
            List<HaggleView.Line> lines = view(game).offers();
            assertEquals(0, OfferHistory.firstShown(lines, false), offers + " offers");
            if (offers < 3) {
                haggleOn(game);
            }
        }
    }

    @Test
    void twoRoundsOrFewer_haveNothingToHide() {
        Game game = newGame(42);
        assertEquals(1, view(game).offers().size(), "the opening price alone");
        assertEquals(0, OfferHistory.firstShown(view(game).offers(), true));
        haggleOn(game);
        assertEquals(0, OfferHistory.firstShown(view(game).offers(), true), "the opening and one exchange");
    }

    @Test
    void collapsed_keepsTheLastTwoRounds_fromYourOffer() {
        Game game = newGame(42);
        haggleOn(game);
        haggleOn(game);
        for (int offers = 2; offers <= 3; offers++) {
            List<HaggleView.Line> lines = view(game).offers();
            int first = OfferHistory.firstShown(lines, true);
            assertTrue(lines.get(first).byPlayer(), offers + " offers: a round starts with your offer");
            assertEquals(OfferHistory.KEPT_ROUNDS, yours(lines.subList(first, lines.size())));
            assertEquals(lines.size() - 4, first, offers + " offers: your last two and their answers");
            if (offers < 3) {
                haggleOn(game);
            }
        }
    }

    /** "Okay okay, come back!" answers your walking away: it stays in the round it belongs to. */
    @Test
    void aCallBack_staysInItsRound() {
        for (long seed = 1; seed <= 200; seed++) {
            Game game = newGame(seed);
            if (!stillHaggling(game) || !offered(game) || !offered(game)) {
                continue;
            }
            game.haggle().walkAway(game.turn());
            HaggleView view = view(game);
            if (view == null || !view.calledBack()) {
                continue;
            }
            List<HaggleView.Line> lines = view.offers();
            assertFalse(lines.get(lines.size() - 1).byPlayer(), "the call-back is theirs");
            int first = OfferHistory.firstShown(lines, true);
            assertEquals(1, first, "seed " + seed + ": only the opening is hidden");
            assertEquals(OfferHistory.KEPT_ROUNDS, yours(lines.subList(first, lines.size())));
            return;
        }
        fail("no customer called back in 200 seeds");
    }

    private static Game newGame(long seed) {
        return Game.newGame(Content.pack(), CLOCK, (seq, document) -> { }, seed, 1);
    }

    private static HaggleView view(Game game) {
        return game.haggle().current().haggle();
    }

    private static boolean stillHaggling(Game game) {
        return view(game) != null;
    }

    /** Makes the deepest quick offer still allowed; whether the customer answered and the haggle goes on. */
    private static boolean offered(Game game) {
        HaggleView before = view(game);
        if (before == null) {
            return false;
        }
        HaggleView.Quick deepest = null;
        for (HaggleView.Quick chip : before.quick()) {
            if (chip.enabled() && (deepest == null || chip.price() < deepest.price())) {
                deepest = chip;
            }
        }
        HaggleStep step = deepest != null ? game.haggle().quick(game.turn(), deepest).view()
                : game.haggle().offer(game.turn(), before.offerMin()).view();
        return step.haggle() != null;
    }

    /** As {@link #offered}, when the haggle must go on: a round more, your offer and their answer. */
    private static void haggleOn(Game game) {
        HaggleView before = view(game);
        assertNotNull(before, "still haggling");
        assertTrue(offered(game), "the customer answered instead of leaving");
        assertEquals(before.offers().size() + 2, view(game).offers().size(), "your offer and their answer");
    }

    private static int yours(List<HaggleView.Line> lines) {
        int count = 0;
        for (HaggleView.Line line : lines) {
            if (line.byPlayer()) {
                count++;
            }
        }
        return count;
    }
}
