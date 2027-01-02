package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.game.AuctionCommands;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * The save a real game leaves at each place it can be killed (APP-FLOW §1.3; Phase 23): each is its last commit's
 * document, as it reaches the disk.
 */
public final class Saves {

    /** Every first-time hint, as a save lists the ones dismissed. */
    public static final List<String> HINTS = Collections.unmodifiableList(Arrays.asList(LineId.HINT_AUCTION,
            LineId.HINT_BUYING, LineId.HINT_DAY_DONE, LineId.HINT_GOAL, LineId.HINT_INSPECT, LineId.HINT_LAST_PRICE,
            LineId.HINT_NO_DEAL, LineId.HINT_OFFER, LineId.HINT_PATIENCE, LineId.HINT_SELLING, LineId.HINT_STALL));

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

    /** The end of a day that went badly, a loss or a fake found out: its kanakku has the Lesson (F10). */
    public static byte[] kanakkuWithALesson() {
        for (long seed = 1; seed <= 40; seed++) {
            Saves saves = new Saves();
            Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, saves.sink, seed, 1);
            for (int step = 0; step < 400; step++) {
                if (game.kanakkuOpen() && !game.day().current().kanakku().lessonLineIds().isEmpty()) {
                    return saves.last;
                }
                onward(game);
            }
        }
        throw new AssertionError("no day went badly in 40 games");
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

    /** The evening's stall with ₹320 and nothing to sell: broke, Periyappa's help a tap away (F11). */
    public static byte[] broke(File dir) {
        Saves saves = new Saves();
        Evenings.broke(dir, 320, saves.sink);
        return saves.last;
    }

    /** A sale whose share paid back the last rupee of Periyappa's loan, its result still to dismiss (F11 AC2). */
    public static byte[] loanPaidBack(File dir) {
        byte[] owing = edited(stall(), "\"loan\":null",
                "\"loan\":{\"principal\":1000,\"repaid\":999,\"repayShareBp\":2000,\"takenOnDay\":1}");
        Saves saves = new Saves();
        Game game = Evenings.resumed(dir, owing, saves.sink);
        for (int step = 0; step < 400; step++) {
            HaggleStep now = game.haggling() ? game.haggle().current() : null;
            if (now != null && now.deal() != null && now.deal().loanRepaid() > 0) {
                return saves.last;
            }
            onward(game);
        }
        throw new AssertionError("nobody bought anything");
    }

    /** The stall, last played five days before this phone's date: the welcome-back lot is due (F6 AC6). */
    public static byte[] afterDaysAway() {
        long lastDay = Clocks.SLICE_DAY.nowUtcMs() / 86_400_000L - 5;
        return edited(edited(edited(stall(), "\"firstPlayedEpochDay\":\\d+", "\"firstPlayedEpochDay\":" + lastDay),
                "\"lastPlayedEpochDay\":\\d+", "\"lastPlayedEpochDay\":" + lastDay),
                "\"maxEpochDaySeen\":\\d+", "\"maxEpochDaySeen\":" + lastDay);
    }

    /** A regular the player has dealt with before, haggling: their first line is about that deal (F3 AC2). */
    public static byte[] regularReturns() {
        for (long seed = 1; seed <= 40; seed++) {
            Saves saves = new Saves();
            Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, saves.sink, seed, 1);
            for (int step = 0; step < 400; step++) {
                HaggleView view = game.haggling() ? game.haggle().current().haggle() : null;
                if (view != null && view.rememberedItemLineId() != null) {
                    return saves.last;
                }
                onward(game);
            }
        }
        throw new AssertionError("no regular came back in 40 games");
    }

    /** Every place and card where a line of the voices shows, each a save that opens on it or one tap from it. */
    public static List<byte[]> withLines(File dir) {
        return Arrays.asList(firstHaggle(), dealResult(), lesson(), stall(), haggle(), regularReturns(), peek(),
                bidding(), lostLot(), wonLot(), halfRevealed(), sort(), kanakku(), kanakkuWithALesson(), barFull(),
                tierUp(dir), broke(dir), loanPaidBack(dir), secondMorning(), afterDaysAway());
    }

    /**
     * Where this first-time hint shows, the player having dismissed every other one (F1).
     *
     * @param hintId such as {@link LineId#HINT_BUYING}
     */
    public static byte[] onlyHint(String hintId) {
        List<String> seen = new ArrayList<>(HINTS);
        if (!seen.remove(hintId)) {
            throw new AssertionError("not a hint: " + hintId);
        }
        return edited(whereItShows(hintId), "\"hintsSeen\":\\[.*?\\]",
                "\"hintsSeen\":[\"" + String.join("\",\"", seen) + "\"]");
    }

    private static byte[] whereItShows(String hintId) {
        switch (hintId) {
            case LineId.HINT_SELLING:
                return buyerHaggling();
            case LineId.HINT_GOAL:
                return dealResult();
            case LineId.HINT_STALL:
                return stall();
            case LineId.HINT_NO_DEAL:
                return stallWithoutADeal();
            case LineId.HINT_AUCTION:
                return secondMorning();
            case LineId.HINT_OFFER:
                return firstHaggle();
            case LineId.HINT_LAST_PRICE:
                return firstOfferMade();
            case LineId.HINT_DAY_DONE:
                return evening();
            default:
                return haggle();
        }
    }

    /** The first haggle, an offer made and nothing agreed (F22). */
    public static byte[] firstOfferMade() {
        return from(game -> game.haggle().quick(game.turn(), game.haggle().current().haggle().quick().get(0)));
    }

    /** The stall once the kanakku is done with, "Start Day 2" on its panel. */
    public static byte[] evening() {
        return from(game -> {
            toTheStall(game);
            game.stall().closeForTheDay(game.turn());
            game.day().close(game.turn());
        });
    }

    /** Two sellers walked away from, and nothing bought: the stall opens with its own hint (EF-1). */
    private static byte[] stallWithoutADeal() {
        return from(game -> {
            while (game.haggling()) {
                walkAway(game);
                game.haggle().continueToNext(game.turn());
            }
        });
    }

    /** A first customer who calls the player back if they walk away now (DR14). */
    public static byte[] callsBack() {
        for (long seed = 1; seed <= 200; seed++) {
            Saves saves = new Saves();
            Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, saves.sink, seed, 1);
            byte[] before = saves.last;
            game.haggle().walkAway(game.turn());
            HaggleView view = game.haggle().current().haggle();
            if (view != null && view.calledBack()) {
                return before;
            }
        }
        throw new AssertionError("no customer called back in 200 games");
    }

    /** A buyer haggling: the player sells. */
    private static byte[] buyerHaggling() {
        return buyerHaggling(stall -> true);
    }

    private static byte[] buyerHaggling(Predicate<StallStep> when) {
        Saves saves = new Saves();
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, saves.sink, 42L, 1);
        for (int step = 0; step < 400; step++) {
            HaggleView view = game.haggling() ? game.haggle().current().haggle() : null;
            if (view != null && !view.buying() && when.test(game.stall().current())) {
                return saves.last;
            }
            onward(game);
        }
        throw new AssertionError("nobody came to buy");
    }

    /**
     * A buyer haggling, and everything in the godown cost next to nothing: any sale is a profit.
     *
     * @param last whether they're the day's last customer
     */
    public static byte[] sellingWhatCostNothing(boolean last) {
        return edited(buyerHaggling(stall -> stall.waiting().isEmpty() == last), "\"paid\":\\d+", "\"paid\":1");
    }

    /** One step of a plain game: every price it can pay or take is taken, and the next customer or day comes. */
    private static void onward(Game game) {
        if (game.haggling()) {
            HaggleView view = game.haggle().current().haggle();
            if (view == null) {
                game.haggle().continueToNext(game.turn());
            } else if (!view.acceptAvailable() || !game.haggle().accept(game.turn()).isOk()) {
                game.haggle().walkAway(game.turn());
            }
        } else if (game.kanakkuOpen()) {
            game.day().close(game.turn());
        } else if (game.stall().current().evening()) {
            game.stall().startNextDay(game.turn());
        } else if (game.stall().current().morning()) {
            game.stall().openStall(game.turn());
        } else {
            game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
        }
    }

    /** The save with one thing in its JSON changed, everywhere it stands. */
    private static byte[] edited(byte[] save, String regex, String with) {
        String document = new String(save, StandardCharsets.UTF_8);
        String json = document.substring(document.indexOf('\n') + 1);
        String changed = json.replaceAll(regex, with);
        if (changed.equals(json)) {
            throw new AssertionError("nothing in the save matches " + regex);
        }
        return Evenings.withHeader(changed);
    }

    /** The same game, written by a later version of the app (F15 AC7). */
    public static byte[] fromANewerApp() {
        return edited(stall(), "\"formatVersion\":1", "\"formatVersion\":2");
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
