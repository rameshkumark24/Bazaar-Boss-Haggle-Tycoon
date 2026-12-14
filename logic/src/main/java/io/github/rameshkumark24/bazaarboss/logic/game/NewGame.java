package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rng;
import io.github.rameshkumark24.bazaarboss.logic.player.Goal;
import io.github.rameshkumark24.bazaarboss.logic.player.PlayerState;
import io.github.rameshkumark24.bazaarboss.logic.records.Records;
import io.github.rameshkumark24.bazaarboss.logic.records.Stats;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.Godown;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import java.util.Collections;
import java.util.List;

/**
 * A new game, and the customers who keep it going: one after another, buyers and sellers, with cash and stock
 * carried over (decision E). The next one is drawn as a haggle ends, and waits while its result shows, so the
 * result can say who comes next (PRD F2, Phase 12a). The stall's real queue is Phase 14.
 */
final class NewGame {

    static final String FIRST_TIER = "stall";

    private NewGame() {
    }

    /**
     * Day 1, the starting cash, Periyappa's gift on the goal bar (F7 AC1), and the first walk-in seller already
     * haggling. Its dates set here (TC-2).
     */
    static GameState create(ContentPack pack, Clock clock, long seed, int versionCode) {
        long now = clock.nowUtcMs();
        long today = Dates.localEpochDay(now, clock.zoneOffsetMs(now));
        PlayerState player = new PlayerState(pack.tuning().startingCash(), pack.tuning().reputation().start(),
                FIRST_TIER, 1, 0, false);
        Goal.giveGift(player, pack.tuning().goal());
        DayState day = new DayState(DayPhase.TRADING, Collections.<Visit>emptyList(), null,
                Collections.<DealRecord>emptyList(), null, false);
        GameState state = new GameState(versionCode, pack.contentVersion(), now, 1, Rng.seeded(seed), player,
                Godown.empty(), day, Records.fresh(today), Stats.fresh(today), Collections.<String>emptyList(),
                Collections.<OwedResult>emptyList());
        serve(state, sellerFor(state, pack, pack.sellers().get(0)));
        return state;
    }

    /**
     * As a haggle ends, the next customer arrives and waits, drawn from the game's own randomness (TRD §4.3).
     * With stock on display that no buyer is haggling for, it's a buyer half the time, for one of those items,
     * reserved for them from now (buyers ask only for what's on display, F6 AC2); otherwise a seller. They read reputation now, as it stands after the haggle that ended (DR23).
     */
    static void queueNext(GameState state, ContentPack pack) {
        List<OwnedItem> stock = new Display(state.godown(), pack.tuning().stall().displaySlots()).forBuyers();
        Visit next;
        if (!stock.isEmpty() && state.rng().nextInt(2) == 0) {
            List<CustomerTypeDef> buyers = pack.buyers();
            next = buyerFor(state, pack, buyers.get(state.rng().nextInt(buyers.size())),
                    stock.get(state.rng().nextInt(stock.size())));
        } else {
            List<CustomerTypeDef> sellers = pack.sellers();
            next = sellerFor(state, pack, sellers.get(state.rng().nextInt(sellers.size())));
        }
        state.day().queue(next);
    }

    /**
     * Continue: the customer who waits is served, and their haggle opens. They were drawn as the last haggle ended
     * ({@link #queueNext}), so the result could say who comes next (F2 AC13).
     */
    static void serveNext(GameState state) {
        Visit waiting = state.day().waiting();
        Check.state(waiting != null, "a customer waits whenever a result shows");
        serve(state, waiting);
    }

    /** This customer's haggle opens: a buyer before the day's first sale says it's bohni (PRD F2). */
    private static void serve(GameState state, Visit visit) {
        Check.state(state.owed().isEmpty(), "a result is still owed, so it's shown first (LC-3)");
        boolean bohni = visit.direction() == Direction.BUYS && !state.day().bohniDone();
        state.day().serve(visit, VisitFactory.openHaggle(visit, bohni));
        state.stats().noteHaggle();
    }

    /**
     * This seller, with an item drawn from the game's own randomness. A new game's first is the pack's first
     * seller, the walk-in seller (PRD F1), so every game opens the same way.
     */
    private static Visit sellerFor(GameState state, ContentPack pack, CustomerTypeDef type) {
        ItemDef item = pack.items().get(state.rng().nextInt(pack.items().size()));
        return VisitFactory.walkInSeller(state.takeId(), type, pack.personality(type.personalityId()), item,
                pack.tuning(), pack.steps(), state.rng(), state.player().reputation());
    }

    /**
     * This buyer, for this item, which is theirs to haggle for from now. Before the day's first sale, they take
     * bohni off their walk-away price; nothing can make that sale before they're served.
     */
    private static Visit buyerFor(GameState state, ContentPack pack, CustomerTypeDef type, OwnedItem item) {
        boolean bohni = !state.day().bohniDone();
        Visit visit = VisitFactory.buyer(state.takeId(), type, pack.personality(type.personalityId()),
                pack.item(item.itemDefId()), item.condition(), item.id(), pack.tuning(), pack.steps(), state.rng(),
                state.player().reputation(), bohni);
        state.godown().reserve(item.id(), visit.id());
        return visit;
    }
}
