package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.day.DayPhase;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Haggle;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;

/**
 * Plays the game through its public commands, and reads what it saved: for tests of the customer chain. The
 * sink's last save is the game's state after each command.
 */
public final class Play {

    private Play() {
    }

    /** The game's state, as it was just saved. */
    public static GameState state(RecordingSink sink) {
        return Saves.load(sink.last()).state();
    }

    /** The visit of the haggle under way, or null after it ends. */
    public static Visit haggling(RecordingSink sink) {
        GameState state = state(sink);
        Haggle haggle = state.day().haggle();
        return haggle == null ? null : state.day().visit(haggle.visitId());
    }

    /** The player walks away, and again if the customer called them back: the haggle ends. */
    public static void leave(Game game) {
        game.haggle().walkAway(game.turn());
        if (game.haggle().current().haggle() != null) {
            game.haggle().walkAway(game.turn());
        }
    }

    /**
     * The result is dismissed, and back at the stall the first customer waiting is served; after the day's last,
     * the next day starts and the stall opens first (DR40).
     */
    public static void next(Game game) {
        game.haggle().continueToNext(game.turn());
        toTheNextHaggle(game);
    }

    /** At the stall: on to the next haggle, through the evening and the morning if need be. */
    public static void toTheNextHaggle(Game game) {
        for (int step = 0; step < 10 && game.atStall(); step++) {
            StallStep stall = game.stall().current();
            if (stall.phase() == DayPhase.EVENING) {
                game.stall().startNextDay(game.turn());
            } else if (stall.phase() == DayPhase.MORNING) {
                game.stall().openStall(game.turn());
            } else {
                game.stall().serve(game.turn(), stall.waiting().get(0).visitId());
            }
        }
    }

    /** A new game on this seed, its first customer bought from, and back at the stall. */
    public static Game atTheStall(long seed, RecordingSink sink) {
        Game game = Saves.newGame(seed, sink);
        if (game.haggle().current().haggle().acceptAvailable()) {
            accept(game);
        } else {
            leave(game);
        }
        if (!game.haggle().continueToNext(game.turn()).isOk() || !game.atStall()) {
            throw new AssertionError("seed " + seed + ": back at the stall after the first customer");
        }
        return game;
    }

    /** The first buyer waiting at the stall, or null. */
    public static Visit waitingBuyer(GameState state) {
        for (Visit visit : state.day().waiting()) {
            if (visit.direction() == Direction.BUYS) {
                return visit;
            }
        }
        return null;
    }

    /** Takes the price on the table: a deal. */
    public static void accept(Game game) {
        game.haggle().accept(game.turn());
    }

    /**
     * Plays on until a buyer is haggling, or gives up after {@code customers}: each seller's item is bought when
     * the cash covers it, and left otherwise. Returns whether a buyer came.
     */
    public static boolean untilABuyer(Game game, RecordingSink sink, int customers) {
        for (int i = 0; i < customers; i++) {
            Visit visit = haggling(sink);
            if (visit != null && visit.direction() == Direction.BUYS) {
                return true;
            }
            if (visit != null) {
                HaggleView view = game.haggle().current().haggle();
                if (view.acceptAvailable()) {
                    accept(game);
                } else {
                    leave(game);
                }
            }
            next(game);
        }
        Visit visit = haggling(sink);
        return visit != null && visit.direction() == Direction.BUYS;
    }
}
