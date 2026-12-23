package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.StallTuning;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPlanner;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.Goal;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.player.Tier;
import io.github.rameshkumark24.bazaarboss.logic.records.Records;
import io.github.rameshkumark24.bazaarboss.logic.records.Stats;
import io.github.rameshkumark24.bazaarboss.logic.stock.Godown;
import java.util.Collections;

/** A new game: Day 1, already trading, its first customer the walk-in seller (PRD F1). */
final class NewGame {

    static final String FIRST_TIER = Tier.STALL.id();

    private NewGame() {
    }

    /**
     * Day 1, the starting cash, Periyappa's gift on the goal bar (F7 AC1), and the stall open with Day 1's
     * customers planned (DR40): the first, a walk-in seller, already haggling, so play starts at once (F1). Its
     * dates set here (TC-2).
     */
    static GameState create(ContentPack pack, Clock clock, long seed, int versionCode) {
        long now = clock.nowUtcMs();
        long today = Dates.localEpochDay(now, clock.zoneOffsetMs(now));
        PlayerState player = new PlayerState(pack.tuning().startingCash(), pack.tuning().reputation().start(),
                FIRST_TIER, 1, 0, false);
        Goal.giveGift(player, pack.tuning().goal());
        DayState day = new DayState(DayPhase.MORNING, null, false, null, Collections.<Visit>emptyList(), null,
                Collections.<DealRecord>emptyList(), false, Collections.<String>emptyList(), null, false, false,
                null);
        GameState state = new GameState(versionCode, pack.contentVersion(), now, 1, Rng.seeded(seed), player,
                Godown.empty(), day, Records.fresh(today), Stats.fresh(today), Collections.<String>emptyList(),
                Collections.<OwedResult>emptyList());
        StallTuning stall = pack.tuning().stall();
        String first = pack.sellers().get(0).id();
        day.open(DayPlanner.plan(state.rng(), Customers.typeIds(pack), stall.customersMin(), stall.customersMax(),
                first));
        Visit seller = Customers.firstSeller(state, pack, pack.customerType(day.takeNextToCome()));
        day.queue(seller);
        Customers.serve(state, pack, seller);
        return state;
    }
}
