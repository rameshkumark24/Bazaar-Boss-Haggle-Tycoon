package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.RegularDef;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.records.RegularMemory;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** F3 AC2: a regular the player has dealt with before opens with their last deal, and keeps their face (Phase 20a). */
class F03RegularsRememberTest {

    private static final ContentPack PACK = Packs.slice();

    /** Over many games and days, each regular comes back, and each time says what happened last time. */
    @Test
    void f03_aRegularsFirstLine_isAboutTheLastDealWithThem() {
        Set<String> lines = new HashSet<>();
        Set<String> met = new HashSet<>();
        for (long seed = 1; seed <= 40; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            Map<String, Long> faces = new HashMap<>();
            for (int served = 0; served < 60; served++) {
                GameState state = Play.state(sink);
                Visit visit = Play.haggling(sink);
                HaggleView view = game.haggle().current().haggle();
                RegularMemory last = state.records().regular(visit.regularId());
                String opening = view.offers().get(0).reasonId();
                if (last == null) {
                    assertNull(view.rememberedItemLineId());
                    assertEquals(PACK.customerType(visit.customerTypeId()).nameLineId(), view.customerLineId());
                    assertTrue(!opening.startsWith("reason_regular"), opening);
                } else {
                    RegularDef regular = PACK.regular(visit.regularId());
                    assertEquals(regular.nameLineId(), view.customerLineId());
                    assertEquals(PACK.item(last.itemDefId()).nameLineId(), view.rememberedItemLineId());
                    assertEquals(!last.theyBought() ? LineId.REASON_REGULAR_SOLD : last.soldFake()
                            ? LineId.REASON_REGULAR_FOUND_OUT : LineId.REASON_REGULAR_BOUGHT, opening);
                    lines.add(opening);
                    met.add(regular.id());
                }
                if (visit.regularId() != null) {
                    Long before = faces.put(visit.regularId(), view.lookSeed());
                    assertTrue(before == null || before == view.lookSeed(), "the same face each time");
                }
                if (view.acceptAvailable()) {
                    Play.accept(game);
                    if (visit.regularId() != null) {
                        RegularMemory now = Play.state(sink).records().regular(visit.regularId());
                        assertNotNull(now, "a deal is remembered");
                        assertEquals(visit.direction() == Direction.BUYS, now.theyBought());
                        assertEquals(view.priceOnTable(), now.price());
                        assertEquals(view.itemLineId(), PACK.item(now.itemDefId()).nameLineId());
                    }
                } else {
                    Play.leave(game);
                    assertEquals(last == null ? null : last.price(), priceOf(sink, visit), "no deal, nothing new");
                }
                Play.next(game);
            }
        }
        assertEquals(PACK.regulars().size(), met.size(), "every regular came back to somebody: " + met);
        assertEquals(3, lines.size(), "each of the three lines came up: " + lines);
    }

    /** A regular is one of the day's customers, never one more, and comes at most once a day (DR40). */
    @Test
    void f03_aRegular_comesAtMostOnceADay_andNotEveryDay() {
        for (long seed = 1; seed <= 20; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            Map<String, Set<Integer>> days = new HashMap<>();
            for (int served = 0; served < 60; served++) {
                GameState state = Play.state(sink);
                Set<String> today = new HashSet<>();
                for (Visit visit : state.day().visits()) {
                    if (visit.regularId() != null) {
                        assertTrue(today.add(visit.regularId()), "twice in one day");
                        assertEquals(PACK.regular(visit.regularId()).customerTypeId(), visit.customerTypeId());
                        days.computeIfAbsent(visit.regularId(), id -> new HashSet<>())
                                .add(state.player().dayNumber());
                    }
                }
                Play.leave(game);
                Play.next(game);
            }
            int last = Play.state(sink).player().dayNumber();
            for (Map.Entry<String, Set<Integer>> regular : days.entrySet()) {
                assertTrue(regular.getValue().size() <= last / PACK.tuning().comeBack().regularEveryDays() + 1,
                        regular + " in " + last + " days");
            }
        }
    }

    private static Long priceOf(RecordingSink sink, Visit visit) {
        RegularMemory now = Play.state(sink).records().regular(visit.regularId());
        return now == null ? null : now.price();
    }
}
