package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;

/** Real games on their second morning, the auction waiting. */
public final class Mornings {

    private Mornings() {
    }

    /**
     * A new game's first two sellers left without a deal, which opens the stall (EF-1), and Day 1 closed: the next
     * morning, with nothing bought and the cash all there.
     */
    public static void withNothingBought(Game game) {
        while (game.haggling()) {
            if (game.haggle().current().haggle() != null) {
                game.haggle().walkAway(game.turn());
            } else {
                game.haggle().continueToNext(game.turn());
            }
        }
        game.stall().closeForTheDay(game.turn());
        game.stall().startNextDay(game.turn());
    }
}
