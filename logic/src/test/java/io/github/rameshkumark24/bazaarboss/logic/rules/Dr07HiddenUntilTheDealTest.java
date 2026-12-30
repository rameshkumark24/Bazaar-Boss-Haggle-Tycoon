package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.WalkedAway;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.testing.Haggles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/** DR7: during a haggle the walk-away price is never shown; after a deal, the verdict shows it exactly. */
class Dr07HiddenUntilTheDealTest {

    @Test
    void dr07_noViewDuringAHaggleHasAWalkAwayField() {
        for (Class<?> view : Arrays.asList(HaggleView.class, HaggleView.Line.class, HaggleView.Quick.class,
                HaggleStep.class, WalkedAway.class)) {
            for (Method method : view.getMethods()) {
                assertHidden(view, method.getName());
            }
            for (Field field : view.getDeclaredFields()) {
                assertHidden(view, field.getName());
            }
        }
    }

    /** Its lesson, and any reputation change with its reason (F8 AC1): nothing that could hold a price. */
    @Test
    void dr07_aWalkAwayCarriesOnlyItsLessonAndTheirGoodbye() {
        Set<String> methods = new TreeSet<>();
        for (Method method : WalkedAway.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) {
                methods.add(method.getName());
            }
        }
        assertEquals(new TreeSet<>(Arrays.asList("farewellLineId", "lessonLineId", "reputationDelta",
                "reputationReasonId")), methods);
    }

    @Test
    void dr07_theVerdictShowsTheWalkAwayPriceExactly() {
        RecordingSink sink = new RecordingSink();
        Game game = Saves.newGame(42, sink);
        long walkAway = Saves.load(sink.last()).state().day().visits().get(0).walkAway();
        Outcome<HaggleStep> deal = game.haggle().accept(game.turn());
        DealResult result = deal.view().deal();
        assertEquals(walkAway, result.verdictPrice());
        assertEquals(walkAway, Saves.load(sink.last()).state().day().deals().get(0).walkAway());
    }

    /** F2 AC5, selling: the verdict is the buyer's own row, in their personality's words, with their price exactly. */
    @Test
    void dr07_aSaleShowsTheBuyersVerdict() {
        CustomerTypeDef trader = Haggles.PACK.customerType("shrewd_trader");
        DealRecord sale = new DealRecord(1, 1, Packs.BRASS_LAMP, Direction.BUYS, 900, 500, 400L, 0, null, 1_050,
                700L, false, false, 0, 1);
        DealResult result = DealResult.of(sale, Haggles.PACK.item(Packs.BRASS_LAMP), trader,
                Haggles.PACK.personality(trader.personalityId()), 0);
        assertFalse(result.bought());
        assertEquals(1_050, result.verdictPrice());
        assertEquals("verdict_sell_tough.f", result.verdictLineId());
        assertEquals(Long.valueOf(400), result.profit());
    }

    private static void assertHidden(Class<?> view, String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        assertFalse(lower.contains("walkaway") || lower.contains("verdict") || lower.contains("line_price"),
                view.getSimpleName() + "." + name + " could leak the walk-away price");
    }
}
