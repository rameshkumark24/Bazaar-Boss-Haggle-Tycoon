package io.github.rameshkumark24.bazaarboss.logic.rules;

import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.STEPS;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.buyer;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.opened;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.personalityOf;
import static io.github.rameshkumark24.bazaarboss.logic.testing.Haggles.seller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Response;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * DR14: after the player walks away, the customer calls back at most once, with a better price, and the haggle
 * goes on (F2 AC7). Its chance falls with the patience used, and the rushed buyer never calls back (HE-3).
 */
class Dr14OneCallBackTest {

    private static final int SEEDS = 1_000;

    /** The emotional seller gives up half the gap: ₹800 on the table, ₹400 their line, so ₹600, and it goes on. */
    @Test
    void dr14_aCallBackBringsABetterPrice_andTheHaggleGoesOn() {
        int calls = 0;
        for (long seed = 1; seed <= SEEDS; seed++) {
            Visit visit = seller(400, 800, 4, 20);
            Haggle haggle = opened(visit);
            Response answer = walkAway(visit, haggle, seed);
            if (answer.kind() == Response.Kind.COUNTER) {
                calls++;
                assertEquals(600, answer.price());
                assertEquals(600, haggle.tablePrice());
                assertEquals(LineId.REASON_CALL_BACK, haggle.offers().get(haggle.offers().size() - 1).reasonId());
                assertTrue(visit.calledBack());
                assertEquals(VisitStatus.HAGGLING, visit.status());
                assertEquals(600, HaggleRules.accept(visit, haggle).price());
            } else {
                assertEquals(LineId.LESSON_YOU_WALKED, answer.lessonLineId());
                assertEquals(VisitStatus.LEFT, visit.status());
            }
        }
        // 60% with full patience (content/customers.json): well inside 500–700 of 1,000.
        assertTrue(calls > 500 && calls < 700, calls + " call-backs in " + SEEDS);
    }

    @Test
    void dr14_atMostOnce() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            Visit visit = seller(400, 800, 4, 20);
            Haggle haggle = opened(visit);
            Rng rng = Rng.seeded(seed);
            Response first = HaggleRules.playerWalksAway(visit, haggle, personalityOf(visit), STEPS, rng);
            if (first.kind() == Response.Kind.COUNTER) {
                Response second = HaggleRules.playerWalksAway(visit, haggle, personalityOf(visit), STEPS, rng);
                assertEquals(Response.Kind.WALK, second.kind(), "seed " + seed + " called back twice");
            }
        }
    }

    /** The rushed buyer never calls back, so walking away first never pays against them (HE-3). */
    @Test
    void dr14_theRushedBuyerNeverCallsBack() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            Visit visit = buyer("busy_shopper", 1_000, 600, 2, 10);
            Response answer = walkAway(visit, opened(visit), seed);
            assertEquals(Response.Kind.WALK, answer.kind());
            assertEquals(LineId.LESSON_YOU_WALKED_SELLING, answer.lessonLineId());
        }
    }

    /** With a quarter of their patience left, a quarter of the chance: 15% for the emotional seller. */
    @Test
    void dr14_theChanceFallsWithThePatienceUsed() {
        int full = callBacks(4);
        int quarter = callBacks(1);
        assertTrue(quarter > 100 && quarter < 200, quarter + " call-backs with 1 patience of 4");
        assertTrue(full > 3 * quarter, full + " with full patience against " + quarter);
    }

    /** No better price to give, no call-back: the table is already at their line. */
    @Test
    void dr14_nothingBetterToGive_noCallBack() {
        for (long seed = 1; seed <= SEEDS; seed++) {
            Visit visit = seller(400, 400, 4, 20);
            assertEquals(Response.Kind.WALK, walkAway(visit, opened(visit), seed).kind());
        }
    }

    /** Selling: a buyer calls back offering more, toward their line. */
    @Test
    void dr14_aBuyerCallsBackOfferingMore() {
        boolean seen = false;
        for (long seed = 1; seed <= SEEDS && !seen; seed++) {
            Visit visit = buyer("shrewd_trader", 1_000, 600, 5, 0);
            Response answer = walkAway(visit, opened(visit), seed);
            if (answer.kind() == Response.Kind.COUNTER) {
                seen = true;
                assertEquals(720, answer.price());
            }
        }
        assertTrue(seen, "the tough bargainer calls back 30% of the time with full patience");
    }

    /**
     * Through the game: walking away either brings a call-back, still haggling, or a Lesson; a second walk-away
     * after a call-back always ends it. A customer who has left can't be walked away from again.
     */
    @Test
    void dr14_throughTheGame() {
        boolean calledBack = false;
        boolean left = false;
        for (long seed = 1; seed <= 40 && !(calledBack && left); seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            Outcome<HaggleStep> first = game.haggle().walkAway(game.turn());
            HaggleView haggle = first.view().haggle();
            if (haggle != null) {
                calledBack = true;
                assertTrue(haggle.calledBack());
                List<HaggleView.Line> lines = haggle.offers();
                assertEquals(LineId.REASON_CALL_BACK, lines.get(lines.size() - 1).reasonId());
                assertTrue(Saves.load(sink.last()).state().day().visits().get(0).calledBack());
                Outcome<HaggleStep> second = game.haggle().walkAway(game.turn());
                assertNotNull(second.view().walkedAway());
            } else {
                left = true;
                assertNotNull(first.view().walkedAway());
                assertEquals(Rejected.NOT_AVAILABLE, game.haggle().walkAway(game.turn()).reason());
            }
        }
        assertTrue(calledBack && left, "40 new games show both a call-back and a walk-away");
    }

    private static Response walkAway(Visit visit, Haggle haggle, long seed) {
        return HaggleRules.playerWalksAway(visit, haggle, personalityOf(visit), STEPS, Rng.seeded(seed));
    }

    private static int callBacks(int patience) {
        int calls = 0;
        for (long seed = 1; seed <= SEEDS; seed++) {
            Visit visit = seller(400, 800, patience, 4, 20);
            if (walkAway(visit, opened(visit), seed).kind() == Response.Kind.COUNTER) {
                calls++;
            }
        }
        return calls;
    }
}
