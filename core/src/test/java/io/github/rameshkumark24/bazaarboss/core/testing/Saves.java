package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.logic.game.AuctionCommands;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * The save a real game leaves at each place it can be killed (APP-FLOW §1.3; Phase 23): each is its last commit's
 * document, as it reaches the disk.
 */
public final class Saves {

    private byte[] last;
    private final SaveSink sink = (seq, document) -> last = document;

    private Saves() {
    }

    /** A new game, its first seller haggling. */
    public static byte[] firstHaggle() {
        return from(game -> { });
    }

    /** That seller's price taken, the deal result still to dismiss. */
    public static byte[] dealResult() {
        return from(game -> game.haggle().accept(game.turn()));
    }

    /** That seller walked away from, and didn't call back or was refused again: the Lesson still to dismiss. */
    public static byte[] lesson() {
        return from(Saves::walkAway);
    }

    /** Trading, customers waiting. */
    public static byte[] stall() {
        return from(Saves::toTheStall);
    }

    /** The second morning, nothing bought: the auction and Today's special wait at the stall. */
    public static byte[] secondMorning() {
        return from(Mornings::withNothingBought);
    }

    /** A customer served from the stall, haggling. */
    public static byte[] haggle() {
        return from(game -> {
            toTheStall(game);
            game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
        });
    }

    /** The morning's auction, at its peek. */
    public static byte[] peek() {
        return from(Saves::toTheAuction);
    }

    /** The same, once bidding is open. */
    public static byte[] bidding() {
        return from(game -> {
            toTheAuction(game);
            while (game.auction().current().auction().peeking()) {
                game.auction().advance(game.turn(), AuctionCommands.MAX_TICK_MS);
            }
            game.auction().pause(game.turn());
        });
    }

    /** The lot gone to a rival, the result still to dismiss. */
    public static byte[] lostLot() {
        return from(game -> {
            toTheAuction(game);
            while (game.auction().current().result() == null) {
                game.auction().advance(game.turn(), AuctionCommands.MAX_TICK_MS);
            }
        });
    }

    /** The lot won, the result still to dismiss. */
    public static byte[] wonLot() {
        Saves saves = new Saves();
        WonLot.game(saves.sink);
        return saves.last;
    }

    /** The won lot with one item out of its bag. */
    public static byte[] halfRevealed() {
        Saves saves = new Saves();
        Game game = WonLot.unopened(saves.sink);
        game.reveal().next(game.turn());
        return saves.last;
    }

    /** The won lot all out of its bag, to sort. */
    public static byte[] sort() {
        Saves saves = new Saves();
        Game game = WonLot.unopened(saves.sink);
        game.reveal().all(game.turn());
        return saves.last;
    }

    /** Day 1's end, its kanakku open. */
    public static byte[] kanakku() {
        Saves saves = new Saves();
        Evenings.first(saves.sink);
        return saves.last;
    }

    /** A day's end with the goal reached, Upgrade not tapped yet. */
    public static byte[] barFull() {
        return Evenings.barFull();
    }

    /** The stall just became a shop, its card still to dismiss. */
    public static byte[] tierUp(File dir) {
        Saves saves = new Saves();
        Game game = Evenings.withTheBarFull(dir, saves.sink);
        game.day().upgrade(game.turn());
        return saves.last;
    }

    /** The same game, written by a later version of the app (F15 AC7). */
    public static byte[] fromANewerApp() {
        String document = new String(stall(), StandardCharsets.UTF_8);
        String json = document.substring(document.indexOf('\n') + 1);
        return Evenings.withHeader(json.replaceFirst("\"formatVersion\":1", "\"formatVersion\":2"));
    }

    private static byte[] from(Consumer<Game> played) {
        Saves saves = new Saves();
        played.accept(Game.newGame(Content.pack(), Clocks.SLICE_DAY, saves.sink, 42L, 1));
        return saves.last;
    }

    private static void toTheStall(Game game) {
        game.haggle().accept(game.turn());
        game.haggle().continueToNext(game.turn());
    }

    private static void walkAway(Game game) {
        while (game.haggle().current().haggle() != null) {
            game.haggle().walkAway(game.turn());
        }
    }

    private static void toTheAuction(Game game) {
        Mornings.withNothingBought(game);
        game.auction().open(game.turn());
    }
}
