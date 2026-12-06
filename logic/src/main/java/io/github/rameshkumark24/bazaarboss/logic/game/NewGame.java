package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.records.Records;
import io.github.rameshkumark24.bazaarboss.logic.records.Stats;
import java.util.Collections;
import java.util.List;

/** A new game, and the walk-in sellers who keep the slice going (decision E). */
final class NewGame {

    static final String FIRST_TIER = "stall";

    private NewGame() {
    }

    /** Day 1, the starting cash, and the first walk-in seller already haggling. Its dates set here (TC-2). */
    static GameState create(ContentPack pack, Clock clock, long seed, int versionCode) {
        long now = clock.nowUtcMs();
        long today = Dates.localEpochDay(now, clock.zoneOffsetMs(now));
        PlayerState player = new PlayerState(pack.tuning().startingCash(), pack.tuning().reputation().start(),
                FIRST_TIER, 1, 0, false);
        DayState day = new DayState(DayPhase.TRADING, Collections.<Visit>emptyList(), null,
                Collections.<DealRecord>emptyList(), null);
        GameState state = new GameState(versionCode, pack.contentVersion(), now, 1, Rng.seeded(seed), player, day,
                Records.fresh(today), Stats.fresh(today), Collections.<String>emptyList(),
                Collections.<OwedResult>emptyList());
        serve(state, pack, pack.sellers().get(0));
        return state;
    }

    /** The next walk-in seller arrives: who, and with what, drawn from the game's own randomness (TRD §4.3). */
    static void serveNextSeller(GameState state, ContentPack pack) {
        List<CustomerTypeDef> sellers = pack.sellers();
        serve(state, pack, sellers.get(state.rng().nextInt(sellers.size())));
    }

    /**
     * This seller arrives, with an item drawn from the game's own randomness. A new game's first is the pack's
     * first seller, the walk-in seller (PRD F1), so every game opens the same way.
     */
    private static void serve(GameState state, ContentPack pack, CustomerTypeDef type) {
        Check.state(state.owed().isEmpty(), "a result is still owed, so it's shown first (LC-3)");
        ItemDef item = pack.items().get(state.rng().nextInt(pack.items().size()));
        Visit visit = VisitFactory.walkInSeller(state.takeId(), type, pack.personality(type.personalityId()), item,
                pack.tuning(), pack.steps(), state.rng());
        state.day().serve(visit, VisitFactory.openHaggle(visit));
        state.stats().noteHaggle();
    }
}
