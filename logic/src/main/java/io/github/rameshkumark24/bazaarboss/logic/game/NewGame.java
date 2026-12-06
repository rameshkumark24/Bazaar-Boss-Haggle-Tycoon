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
import io.github.rameshkumark24.bazaarboss.logic.stock.Godown;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.Collections;
import java.util.List;

/**
 * A new game, and the customers who keep it going: one after another, buyers and sellers, with cash and stock
 * carried over (decision E). The stall's real queue is Phase 14.
 */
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
                Collections.<DealRecord>emptyList(), null, false);
        GameState state = new GameState(versionCode, pack.contentVersion(), now, 1, Rng.seeded(seed), player,
                Godown.empty(), day, Records.fresh(today), Stats.fresh(today), Collections.<String>emptyList(),
                Collections.<OwedResult>emptyList());
        serveSeller(state, pack, pack.sellers().get(0));
        return state;
    }

    /**
     * The next customer arrives, drawn from the game's own randomness (TRD §4.3). With stock no buyer is
     * haggling for, it's a buyer half the time, for one of those items; otherwise a seller.
     */
    static void serveNext(GameState state, ContentPack pack) {
        List<OwnedItem> stock = state.godown().unreserved();
        if (!stock.isEmpty() && state.rng().nextInt(2) == 0) {
            List<CustomerTypeDef> buyers = pack.buyers();
            serveBuyer(state, pack, buyers.get(state.rng().nextInt(buyers.size())),
                    stock.get(state.rng().nextInt(stock.size())));
        } else {
            List<CustomerTypeDef> sellers = pack.sellers();
            serveSeller(state, pack, sellers.get(state.rng().nextInt(sellers.size())));
        }
    }

    /**
     * This seller arrives, with an item drawn from the game's own randomness. A new game's first is the pack's
     * first seller, the walk-in seller (PRD F1), so every game opens the same way.
     */
    private static void serveSeller(GameState state, ContentPack pack, CustomerTypeDef type) {
        Check.state(state.owed().isEmpty(), "a result is still owed, so it's shown first (LC-3)");
        ItemDef item = pack.items().get(state.rng().nextInt(pack.items().size()));
        Visit visit = VisitFactory.walkInSeller(state.takeId(), type, pack.personality(type.personalityId()), item,
                pack.tuning(), pack.steps(), state.rng(), state.player().reputation());
        state.day().serve(visit, VisitFactory.openHaggle(visit));
        state.stats().noteHaggle();
    }

    /** This buyer arrives for this item, reserved for them while they haggle. Before the day's first sale, bohni. */
    private static void serveBuyer(GameState state, ContentPack pack, CustomerTypeDef type, OwnedItem item) {
        Check.state(state.owed().isEmpty(), "a result is still owed, so it's shown first (LC-3)");
        boolean bohni = !state.day().bohniDone();
        Visit visit = VisitFactory.buyer(state.takeId(), type, pack.personality(type.personalityId()),
                pack.item(item.itemDefId()), item.condition(), item.id(), pack.tuning(), pack.steps(),
                state.player().reputation(), bohni);
        state.godown().reserve(item.id(), visit.id());
        state.day().serve(visit, VisitFactory.openHaggle(visit, bohni));
        state.stats().noteHaggle();
    }
}
