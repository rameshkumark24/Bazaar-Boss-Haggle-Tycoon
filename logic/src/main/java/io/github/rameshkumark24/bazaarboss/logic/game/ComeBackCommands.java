package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionRules;
import io.github.rameshkumark24.bazaarboss.logic.auction.Lot;
import io.github.rameshkumark24.bazaarboss.logic.auction.LotFactory;
import io.github.rameshkumark24.bazaarboss.logic.auction.RevealRules;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.SpecialDef;
import io.github.rameshkumark24.bazaarboss.logic.day.SpecialView;
import io.github.rameshkumark24.bazaarboss.logic.day.Specials;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLot;
import io.github.rameshkumark24.bazaarboss.logic.day.StarterLotView;
import io.github.rameshkumark24.bazaarboss.logic.day.WelcomeBack;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.records.Records;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;

/**
 * The reasons to come back (PRD F6 AC4, AC6; TRD §5.2; Phase 20a): the phone's calendar day, Today's special and the
 * welcome-back lot. Each command takes the turn the screen last saw: an older one returns {@link Rejected#STALE_TURN}
 * and changes nothing (IN-1). Each that goes through makes one commit.
 */
public final class ComeBackCommands {

    private final Game game;
    private long today;

    ComeBackCommands(Game game) {
        this.game = game;
        this.today = game.state().records().maxEpochDaySeen();
    }

    /**
     * What day it is, by the phone: at each launch, each time the game comes back on screen (LC-7), and as an in-game
     * day starts. It counts the days played (F18), puts the dates right after a correction (DR26), and after a gap sets
     * the welcome-back lot out (DR28). Nothing is committed: the next commit writes it (TRD §4.10 step 5), and a kill
     * before that finds the same again, since the lot is drawn from the save's own randomness.
     */
    public void noteDay(Clock clock) {
        long now = clock.nowUtcMs();
        today = Dates.localEpochDay(now, clock.zoneOffsetMs(now));
        GameState state = game.state();
        Records records = state.records();
        state.stats().notePlayedOn(today);
        if (Specials.corrected(today, records.maxEpochDaySeen())) {
            records.restartDatesAt(today);
        } else if (state.day().starterLot() == null && WelcomeBack.due(today, records.maxEpochDaySeen(),
                game.pack().tuning().comeBack().welcomeGapDays())) {
            state.day().offerStarterLot(WelcomeBack.lot(game.pack(), state.rng()));
        }
        records.see(today);
    }

    /** Today's special visitor is met, and their haggle opens at once (F6 AC4): once a calendar day. */
    public Outcome<StallStep> meetVisitor(TurnRef turn) {
        Rejected refused = refuseSpecial(turn, false);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        Customers.meetSpecial(game.state(), game.pack(), special());
        game.state().records().noteSpecial(today);
        return commit(null);
    }

    /** Today's special lot goes under the hammer, beside the morning's own auction (F6 AC4): once a calendar day. */
    public Outcome<AuctionStep> openLot(TurnRef turn) {
        Rejected refused = refuseSpecial(turn, true);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        GameState state = game.state();
        long lotSeq = state.takeId();
        Lot lot = LotFactory.themed(game.pack(), special().lotCategoryId(), state.player().cash(),
                state.rng());
        state.day().startAuction(AuctionRules.openSpecial(lotSeq, lot, game.pack(), state.rng()));
        state.records().noteSpecial(today);
        game.commit();
        return Outcome.ok(game.auction().step());
    }

    /** "Take it" (F6 AC6): the welcome-back lot is paid for, and is in the godown at once, on display where it fits. */
    public Outcome<StallStep> takeStarterLot(TurnRef turn) {
        Rejected refused = refuseStarterLot(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        GameState state = game.state();
        ContentPack pack = game.pack();
        StarterLot lot = state.day().starterLot();
        if (pack.tuning().godownFull(state.godown().items().size())) {
            return Outcome.rejected(Rejected.GODOWN_FULL);
        }
        Outcome<Long> paid = game.wallet().payForPurchase(lot.price());
        if (!paid.isOk()) {
            return Outcome.rejected(paid.reason());
        }
        long[] costs = RevealRules.shares(lot.items(), lot.price(), pack);
        Display display = new Display(state.godown(), state.displaySlots(pack));
        for (int i = 0; i < costs.length; i++) {
            OwnedItem owned = OwnedItem.bought(state.takeId(), lot.items().get(i), costs[i],
                    state.player().dayNumber());
            state.godown().add(owned);
            state.records().discover(owned.itemDefId());
            display.autoDisplay(owned.id());
        }
        state.day().takeStarterLot();
        return commit(LineId.STALL_STARTER_LOT_TAKEN);
    }

    /** "Not now": the lot waits at the stall for as long as the player likes, and never opens by itself again. */
    public Outcome<StallStep> putOffStarterLot(TurnRef turn) {
        Rejected refused = refuseStarterLot(turn);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        game.state().day().starterLot().putOff();
        return commit(null);
    }

    /** The phone's calendar day, as last noted. */
    long today() {
        return today;
    }

    /** Today's special, as the stall shows it now. */
    SpecialView specialView() {
        GameState state = game.state();
        ContentPack pack = game.pack();
        Records records = state.records();
        return SpecialView.of(special(), Specials.open(today, records.lastSpecialEpochDay(),
                records.maxEpochDaySeen()), state.day().phase(), pack,
                pack.tuning().godownFull(state.godown().items().size()));
    }

    /** The welcome-back lot, as the stall shows it now, or null: none waits. */
    StarterLotView starterLotView() {
        GameState state = game.state();
        ContentPack pack = game.pack();
        return StarterLotView.of(state.day().starterLot(), pack, state.player().cash(),
                pack.tuning().godownFull(state.godown().items().size()));
    }

    private SpecialDef special() {
        return Specials.of(today, game.pack().specials());
    }

    private Rejected refuseSpecial(TurnRef turn, boolean lot) {
        Rejected refused = game.refuseAtStall(turn);
        if (refused != null) {
            return refused;
        }
        SpecialView view = specialView();
        return view.canClaim() && view.lot() == lot ? null : Rejected.NOT_AVAILABLE;
    }

    private Rejected refuseStarterLot(TurnRef turn) {
        Rejected refused = game.refuseAtStall(turn);
        return refused == null && game.state().day().starterLot() == null ? Rejected.NOT_AVAILABLE : refused;
    }

    private Outcome<StallStep> commit(String noticeLineId) {
        game.commit();
        return Outcome.ok(game.steps().stall(noticeLineId));
    }
}
