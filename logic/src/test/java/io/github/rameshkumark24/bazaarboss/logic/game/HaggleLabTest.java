package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The haggle lab (PRD F2 AC9, F3 AC3): its rounds are the tournament's match, move for move, so what it shows
 * is what DR11 scored; each round shows the haggle as the answer left it; and a week meets every personality,
 * women as well as men.
 */
class HaggleLabTest {

    private static final ContentPack PACK = Packs.slice();
    private static final int SEEDS = 25;

    @Test
    void theLabsRounds_areTheTournamentsMatch() {
        for (CustomerTypeDef type : PACK.customerTypes()) {
            for (boolean theySell : ways(type)) {
                for (long seed = 1; seed <= SEEDS; seed++) {
                    ItemDef item = PACK.items().get((int) ((seed - 1) % PACK.items().size()));
                    for (Habit habit : Habits.ALL) {
                        HaggleLab.Run run = HaggleLab.play(PACK, type.id(), theySell, item.id(), habit.id(), seed);
                        HabitMatch.Result match = HabitMatch.play(habit, HabitMatch.customer(PACK, type,
                                theySell ? Direction.SELLS : Direction.BUYS, item, seed),
                                PACK.personality(type.personalityId()), type.loves(item.categoryId()), PACK.steps(),
                                HabitMatch.callBack(seed));
                        String where = type.id() + (theySell ? " selling, " : " buying, ") + habit.id() + ", seed "
                                + seed;
                        assertEquals(match.price(), run.dealPrice(), where);
                        assertEquals(match.badFaith(), run.badFaith(), where);
                        assertEquals(match.moves(), run.rounds().size(), where);
                    }
                }
            }
        }
    }

    @Test
    void eachRound_showsTheHaggleAsTheAnswerLeftIt() {
        for (CustomerTypeDef type : PACK.customerTypes()) {
            for (boolean theySell : ways(type)) {
                for (String habit : HaggleLab.habitIds()) {
                    HaggleLab.Run run = HaggleLab.play(PACK, type.id(), theySell, Packs.BRASS_LAMP, habit, 7);
                    String where = type.id() + ", " + habit;
                    assertEquals(type.personalityId(), run.personalityId());
                    assertEquals(1, run.opening().offers().size(), where + ": the opening price alone");
                    List<HaggleLab.Round> rounds = run.rounds();
                    int lines = run.opening().offers().size();
                    for (int i = 0; i < rounds.size(); i++) {
                        HaggleLab.Round round = rounds.get(i);
                        HaggleView after = round.after();
                        boolean last = i == rounds.size() - 1;
                        assertEquals(last, round.answer() != HaggleLab.Answer.COUNTER, where + ": only the end ends");
                        assertTrue(after.offers().size() >= lines, where + ": lines are only ever added");
                        lines = after.offers().size();
                        if (round.answer() == HaggleLab.Answer.WALK) {
                            assertEquals(-1, round.price());
                            assertTrue(round.lessonLineId() != null, where + ": a walk-away has its Lesson");
                            assertTrue(round.lessonLineId().endsWith("." + (after.customerIsWoman() ? "f" : "m")),
                                    where + ": the Lesson is the customer's variant, as the game shows it");
                        } else {
                            assertNull(round.lessonLineId());
                        }
                    }
                    if (run.deal()) {
                        // DR8: no deal past the walk-away line, whichever way it goes.
                        assertTrue(theySell ? run.dealPrice() >= run.walkAway() : run.dealPrice() <= run.walkAway(),
                                where + ": " + run.dealPrice() + " against " + run.walkAway());
                    }
                }
            }
        }
    }

    /** F3 AC3's women and men: every week of the game's own customers has both. */
    @Test
    void everyWeek_meetsWomenAsWellAsMen() {
        for (long seed = 1; seed <= 100; seed++) {
            HaggleLab.Week week = HaggleLab.week(PACK, seed);
            assertEquals(HaggleLab.WEEK, week.customers());
            assertTrue(week.women() > 0 && week.men() > 0, "seed " + seed + ": " + week.women() + " women, "
                    + week.men() + " men");
        }
    }

    /**
     * F3 AC3's five personalities don't always hold: the busy shopper, the only rushed buyer, only buys, and
     * buyers come only with stock (BUILD-PLAN K16). The lab names who's missing, as in this seed's week.
     */
    @Test
    void aWeekWithoutTheRushedBuyer_namesThem() {
        // Seed 10's week since Phase 12a's six items (seed 3's with the lamp alone, seed 16's before Phase 12a's
        // draws): 11 of the first 200 weeks miss them.
        HaggleLab.Week week = HaggleLab.week(PACK, 10);
        assertEquals(Collections.singletonList("rushed_buyer"), week.missing());
        assertEquals(0, (int) week.byPersonality().get("rushed_buyer"));
        assertTrue(!week.metEveryone());
        HaggleLab.Week full = HaggleLab.week(PACK, 1);
        assertTrue(full.missing().isEmpty() && full.metEveryone(), "seed 1 meets everyone: " + full.byPersonality());
    }

    private static List<Boolean> ways(CustomerTypeDef type) {
        List<Boolean> ways = new ArrayList<>();
        if (type.sells()) {
            ways.add(true);
        }
        if (type.buys()) {
            ways.add(false);
        }
        return ways;
    }
}
