package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.Tuning;
import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.day.DayState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.AffordableSeller;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Outcome;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.player.Floor;
import io.github.rameshkumark24.bazaarboss.logic.player.Loan;
import io.github.rameshkumark24.bazaarboss.logic.player.LowCashView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;

/**
 * The ways out when the player is broke (PRD F11; TRD §5.2; Phase 20): Periyappa's loan, and a cheap-seller day. The
 * third, scrap, is the godown's ({@link StockCommands}). Each command takes the turn the screen last saw: an older one
 * returns {@link Rejected#STALE_TURN} and changes nothing (IN-1), so a double tap borrows once.
 */
public final class PlayerCommands {

    /** The stall's notice once a cheap-seller day is chosen: strings.csv's line. */
    static final String CHEAP_TODAY = "ui_cheap_notice_today";
    static final String CHEAP_TOMORROW = "ui_cheap_notice_tomorrow";

    private final Game game;

    PlayerCommands(Game game) {
        this.game = game;
    }

    /**
     * Periyappa's loan (F11 AC2): its cash arrives at once, and a share of each sale pays it back. Only while broke,
     * one at a time; with nothing else left, he adds to the one that's open (DR4; K10).
     */
    public Outcome<StallStep> takeLoan(TurnRef turn) {
        Rejected refused = refuse(turn);
        if (refused == null) {
            refused = Floor.refuseLoan(game.state().player(), broke(), stuck());
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        game.wallet().receiveLoan(game.pack().tuning().floor());
        game.commit();
        return Outcome.ok(game.steps().stall(null));
    }

    /**
     * A cheap-seller day (F11 AC3), the next day to open: today while it's still morning, tomorrow after. Every seller
     * that day asks what the player can pay.
     */
    public Outcome<StallStep> cheapSellerDay(TurnRef turn) {
        Rejected refused = refuse(turn);
        if (refused == null && !broke()) {
            refused = Rejected.NOT_BROKE;
        }
        if (refused == null && !view().canSendSellers()) {
            refused = Rejected.NOT_AVAILABLE;
        }
        if (refused != null) {
            return Outcome.rejected(refused);
        }
        DayState day = game.state().day();
        day.sendCheapSellers();
        game.commit();
        return Outcome.ok(game.steps().stall(day.phase() == DayPhase.MORNING ? CHEAP_TODAY : CHEAP_TOMORROW));
    }

    /**
     * The low-cash card, or null: the player isn't broke (F11 AC1, AC5). A won lot still in its sack isn't stock yet,
     * so nobody is called broke before it's sorted. A query: it commits nothing.
     */
    LowCashView lowCash() {
        return broke() && game.state().day().reveal() == null ? view() : null;
    }

    private LowCashView view() {
        GameState state = game.state();
        Tuning.Floor numbers = game.pack().tuning().floor();
        Loan open = state.player().loan();
        boolean canScrap = false;
        for (OwnedItem item : state.godown().items()) {
            canScrap |= !item.reserved();
        }
        long least = AffordableSeller.leastPrice(game.pack());
        // An open loan keeps the share it was taken on, and adding to it keeps that too.
        int shareBp = open == null ? numbers.repayShareBp() : open.repayShareBp();
        return new LowCashView(numbers.loan(), shareBp / 100, open == null ? 0 : open.left(),
                Floor.refuseLoan(state.player(), broke(), stuck()) == null, canScrap, state.day().cheapSellersComing(),
                state.day().phase() == DayPhase.MORNING, least, state.player().cash() >= least);
    }

    /** Whether the player is broke (Q9): the cash and what the stock is worth, as they know it. */
    private boolean broke() {
        GameState state = game.state();
        ContentPack pack = game.pack();
        long stock = 0;
        for (OwnedItem item : state.godown().items()) {
            stock = Money.add(stock, VisitFactory.knownWorth(pack.item(item.itemDefId()), item.condition(),
                    item.knownFake(), pack.tuning()));
        }
        return Floor.isBroke(state.player().cash(), stock, pack.tuning().floor());
    }

    /** Whether nothing but Periyappa is left (K10): nothing to sell or scrap, and too little cash for any seller. */
    private boolean stuck() {
        GameState state = game.state();
        return state.godown().items().isEmpty()
                && state.player().cash() < AffordableSeller.leastPrice(game.pack());
    }

    private Rejected refuse(TurnRef turn) {
        if (!game.isCurrent(turn)) {
            return Rejected.STALE_TURN;
        }
        return game.atStall() ? null : Rejected.NOT_AVAILABLE;
    }
}
