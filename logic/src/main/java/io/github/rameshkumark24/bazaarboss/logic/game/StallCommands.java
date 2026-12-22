package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPlanner;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.day.Teasers;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitStatus;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.player.Reputation;
import io.github.rameshkumark24.bazaarboss.logic.stock.Display;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;

/**
 * The stall's commands (PRD F6; TRD §5.2): open the stall, serve a customer, the display, close for the day,
 * and start the next. Each takes the turn the screen last saw: an older one returns {@link Rejected#STALE_TURN}
 * and changes nothing (IN-1). Each that goes through makes one commit. None works while a haggle is open or a
 * result is owed: the stall isn't on screen then.
 */
public final class StallCommands {

    private final Game game;

    StallCommands(Game game) {
        this.game = game;
    }

    /** What the stall shows now. A query: it commits nothing. */
    public StallStep current() {
        return game.steps().stall(null);
    }

    /** "Open the stall" (F6 AC3): trading begins, today's customers are planned, and the first arrive (DR40). */
    public Outcome<StallStep> openStall(TurnRef turn) {
        Rejected refused = refuse(turn, DayPhase.MORNING);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        GameState state = game.state();
        Tuning.Stall stall = game.pack().tuning().stall();
        // What the last kanakku promised comes first, so it happens whatever the player does next (DR27).
        TeaserDef teaser = game.pack().teaser(state.records().pendingTeaserId());
        state.records().keepTeaser();
        state.day().open(DayPlanner.plan(state.rng(), Customers.typeIds(game.pack()), stall.customersMin(),
                stall.customersMax(), teaser == null ? null : teaser.customerTypeId()));
        if (teaser != null) {
            Customers.arriveTeased(state, game.pack(), teaser);
        }
        Customers.arrive(state, game.pack());
        endIfOver(state, game.pack());
        return commit(null);
    }

    /**
     * The player chooses whom to serve (F6 AC3), and their haggle opens. A buyer whose item has gone asks for
     * another, or leaves quietly, and the stall says so (HE-7).
     */
    public Outcome<StallStep> serve(TurnRef turn, long visitId) {
        Rejected refused = refuse(turn, DayPhase.TRADING);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        GameState state = game.state();
        Visit visit = state.day().find(visitId);
        if (visit == null || visit.status() != VisitStatus.WAITING) {
            return Outcome.rejected(Rejected.NOT_AVAILABLE);
        }
        if (Customers.serve(state, game.pack(), visit)) {
            return commit(null);
        }
        Customers.arrive(state, game.pack());
        endIfOver(state, game.pack());
        return commit(LineId.STALL_CUSTOMER_LEFT);
    }

    /** An item from the godown into an empty slot, or a displayed one moved there (F6 AC2, AC8). */
    public Outcome<StallStep> putOnDisplay(TurnRef turn, long itemId, int slot) {
        Rejected refused = refuse(turn, null);
        if (refused == null) {
            refused = display().putOn(itemId, slot);
        }
        return refused != null ? Outcome.<StallStep>rejected(refused) : commit(null);
    }

    /** A displayed item back into the godown (F6 AC2). */
    public Outcome<StallStep> takeOffDisplay(TurnRef turn, long itemId) {
        Rejected refused = refuse(turn, null);
        if (refused == null) {
            refused = display().takeOff(itemId);
        }
        return refused != null ? Outcome.<StallStep>rejected(refused) : commit(null);
    }

    /**
     * "Close for the day" (DR40): anyone still waiting leaves quietly, with no reputation change, nobody else
     * comes today, and the day ends.
     */
    public Outcome<StallStep> closeForTheDay(TurnRef turn) {
        Rejected refused = refuse(turn, DayPhase.TRADING);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        endDay(game.state(), game.pack());
        return commit(null);
    }

    /** "Start Day N+1" (F6 AC7): a new morning. */
    public Outcome<StallStep> startNextDay(TurnRef turn) {
        Rejected refused = refuse(turn, DayPhase.EVENING);
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        GameState state = game.state();
        state.day().startNext();
        state.player().nextDay();
        state.stats().noteDayStarted();
        return commit(null);
    }

    /** The day ends when its last customer has gone: nobody waits, and nobody else is to come (DR40). */
    static void endIfOver(GameState state, ContentPack pack) {
        DayState day = state.day();
        if (day.phase() == DayPhase.TRADING && day.haggle() == null && state.owed().isEmpty()
                && day.waiting().isEmpty() && day.toCome().isEmpty()) {
            endDay(state, pack);
        }
    }

    /**
     * The day ends (F6 AC5; TRD §4.8): anyone waiting leaves quietly and lets go of their item, the day's deals
     * feed the best deal ever, the buyers of fakes the player missed find out (Q5), and tomorrow's teaser is drawn
     * (DR27). Today is cleared, and its kanakku opens (F10). The backups rotate once this commit is on disk (core's).
     */
    private static void endDay(GameState state, ContentPack pack) {
        DayState day = state.day();
        for (Visit visit : day.waiting()) {
            if (visit.direction() == Direction.BUYS) {
                OwnedItem wanted = state.godown().find(visit.wantsItemId());
                if (wanted != null && wanted.reservedByVisit() != null && wanted.reservedByVisit() == visit.id()) {
                    state.godown().release(wanted.id());
                }
            }
            visit.leaveQuietly();
        }
        state.records().noteDayDeals(day.deals());
        int foundOut = 0;
        for (DealRecord deal : day.deals()) {
            if (deal.unknownFake()) {
                foundOut += Reputation.change(state.player(), pack.tuning().reputation().foundOut());
            }
        }
        day.end(foundOut);
        state.records().tease(Teasers.pick(pack.teasers(), Customers.sellableCategories(state, pack), state.rng()).id());
        state.stats().noteDayFinished();
    }

    /** The turn, the stall on screen, and the day's phase, when one is needed. */
    private Rejected refuse(TurnRef turn, DayPhase phase) {
        if (!game.isCurrent(turn)) {
            return Rejected.STALE_TURN;
        }
        GameState state = game.state();
        if (!game.atStall() || (phase != null && state.day().phase() != phase)) {
            return Rejected.NOT_AVAILABLE;
        }
        return null;
    }

    private Display display() {
        ContentPack pack = game.pack();
        return new Display(game.state().godown(), game.state().displaySlots(pack));
    }

    private Outcome<StallStep> commit(String noticeLineId) {
        game.commit();
        return Outcome.ok(game.steps().stall(noticeLineId));
    }
}
