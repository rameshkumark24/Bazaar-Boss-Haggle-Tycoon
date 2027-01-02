package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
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
                                PACK.personality(type.personalityId()), type.loves(item.categoryId()), VisitFactory.worth(item,
                                        HabitMatch.condition(item, seed), PACK.tuning()),
                                PACK.steps(),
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

    /**
     * F3 AC3, K16: every week of the game's own market days meets every personality, and women as well as men. Each
     * day plans every customer type at least once (DR40), so the busy shopper, the only rushed buyer, comes too.
     */
    @Test
    void everyWeek_meetsEveryPersonality_andWomenAsWellAsMen() {
        for (long seed = 1; seed <= 100; seed++) {
            HaggleLab.Week week = HaggleLab.week(PACK, seed);
            assertTrue(week.customers() >= HaggleLab.DAYS * 5 - HaggleLab.DAYS && week.customers() <= HaggleLab.DAYS * 8,
                    "seed " + seed + ": " + week.customers() + " customers in " + HaggleLab.DAYS + " days of 5–8");
            assertTrue(week.metEveryone(), "seed " + seed + ": " + week.byPersonality() + ", " + week.women()
                    + " women, " + week.men() + " men");
        }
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
