package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionCommands;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;

/** A real game that has just won the morning's auction: the hammer has fallen, and the result is still to dismiss. */
public final class WonLot {

    private WonLot() {
    }

    /** From day 1's first haggle to a won lot, bidding the least each time, on the first seed that wins one. */
    public static Game game(SaveSink sink) {
        for (long seed = 1; seed < 60; seed++) {
            Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, sink, seed, 1);
            game.haggle().walkAway(game.turn());
            if (game.haggle().current().haggle() != null) {
                game.haggle().walkAway(game.turn());
            }
            game.haggle().continueToNext(game.turn());
            game.stall().closeForTheDay(game.turn());
            game.stall().startNextDay(game.turn());
            game.auction().open(game.turn());
            for (int i = 0; i < 100_000 && game.auction().current().result() == null; i++) {
                AuctionView view = game.auction().current().auction();
                if (!view.peeking() && view.bids().get(0).refusal() == null) {
                    game.auction().bid(game.turn(), view.bids().get(0).amount());
                }
                game.auction().advance(game.turn(), AuctionCommands.MAX_TICK_MS);
            }
            if (game.auction().current().result().playerWon()) {
                return game;
            }
        }
        throw new AssertionError("no seed under 60 won a lot");
    }

    /** The same, its result dismissed: the bag is full and waits to be emptied. */
    public static Game unopened(SaveSink sink) {
        Game game = game(sink);
        game.auction().continueToStall(game.turn());
        return game;
    }
}
