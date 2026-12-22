package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionResult;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * What the auction screen shows now (LLD §3.1; Phase 17): exactly one of the auction running, its peek or its
 * bidding, or its result after the hammer, which is owed until it's dismissed (LC-3). It carries the turn it
 * answers, which the screen sends with its next command (IN-1), and the player's cash for the top bar.
 */
public final class AuctionStep {

    private final TurnRef turn;
    private final long cash;
    private final AuctionView auction;
    private final AuctionResult result;

    AuctionStep(TurnRef turn, long cash, AuctionView auction, AuctionResult result) {
        Check.arg((auction == null) != (result == null), "a step is the auction running or its result, not both");
        this.turn = turn;
        this.cash = cash;
        this.auction = auction;
        this.result = result;
    }

    public TurnRef turn() {
        return turn;
    }

    public long cash() {
        return cash;
    }

    /** The auction running: its peek or its bidding; null once the hammer has fallen. */
    public AuctionView auction() {
        return auction;
    }

    /** The result after the hammer; null while it runs. */
    public AuctionResult result() {
        return result;
    }
}
