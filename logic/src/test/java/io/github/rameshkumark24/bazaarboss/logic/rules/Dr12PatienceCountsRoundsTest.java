package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.emotional;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.logic.content.SlicePack;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.testing.FakeClock;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/** DR12: patience counts rounds, never seconds. No haggle has a real-time clock. */
class Dr12PatienceCountsRoundsTest {

    @Test
    void dr12_eachOfferIsOneRound_andCostsOnePatience_orTwoForAnInsult() {
        Visit visit = seller(300, 800, 6, 20);
        Haggle haggle = opened(visit);
        HaggleRules.respond(visit, haggle, emotional(), STEPS, 500);
        assertEquals(1, haggle.round());
        assertEquals(5, visit.patience());
        Visit insulted = seller(400, 800, 6, 20);
        Haggle insult = opened(insulted);
        HaggleRules.respond(insulted, insult, emotional(), STEPS, 300);
        assertEquals(1, insult.round());
        assertEquals(4, insulted.patience());
    }

    @Test
    void dr12_hoursPassingBetweenOffersChangeNothing() {
        assertArrayEquals(play(0), play(3 * 3_600_000L));
    }

    /** Up to three offers, each halfway along the slider, with this much time passing before each: the save. */
    private static byte[] play(long pauseMs) {
        RecordingSink sink = new RecordingSink();
        FakeClock clock = FakeClock.sliceDay();
        Game game = Game.newGame(SlicePack.create(), clock, sink, 5, Saves.VERSION_CODE);
        for (int i = 0; i < 3; i++) {
            clock.advance(pauseMs);
            HaggleView view = game.haggle().current().haggle();
            if (view == null || !view.offerAvailable()) {
                break;
            }
            game.haggle().offer(game.turn(), STEPS.floor((view.offerMin() + view.offerMax()) / 2));
        }
        return sink.last();
    }
}
