package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import io.github.rameshkumark24.bazaarboss.logic.testing.FakeClock;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;

import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Share my stats from a game being played (F18), and the play time it counts (MS-4). */
class ShareStatsTest {

    private static final String APP = "0.0.1 (1)";

    private final RecordingSink sink = new RecordingSink();

    /** F18 AC3. The first seller is already haggling (F1), so a new install has met one customer. */
    @Test
    void aNewInstall_showsZeros() {
        Game game = Saves.newGame(42, sink);
        game.comeBack().noteDay(FakeClock.sliceDay());
        assertEquals(String.join("\n",
                "Bazaar Boss stats",
                "First played: 2026-11-26",
                "Last played: 2026-11-26",
                "Days played: 1",
                "Game days started / finished: 1 / 0",
                "Haggles: 1 (1 per day played)",
                "Deals: 0",
                "Best deal: none yet",
                "Tier: stall",
                "Play time to shop: not yet",
                "App 0.0.1 (1), save v1"), text(game));
    }

    /** It's a query: nothing is saved, and the turn on screen stays good. */
    @Test
    void askingForIt_changesNothing() {
        Game game = Saves.newGame(42, sink);
        TurnRef before = game.turn();
        int commits = sink.commits();
        text(game);
        assertEquals(commits, sink.commits());
        assertEquals(before.value(), game.turn().value());
    }

    /** The records wait for the day's end (TRD §4.8); the stats don't: a sale made just now is in the text. */
    @Test
    void aSaleMadeJustNow_isAlreadyTheBestDeal() {
        Game game = afterAProfitableSale();
        DealResult deal = game.haggle().current().deal();
        assertNull(game.state().records().bestDealEver(), "the day hasn't ended");
        assertTrue(text(game).contains("\nBest deal: item_words, bought for "
                + IndianNumberFormat.rupees(deal.costBasis()) + ", sold for "
                + IndianNumberFormat.rupees(deal.price()) + "\n"), text(game));
        assertNull(game.state().records().bestDealEver(), "asking changed nothing");
    }

    /** The first seed whose first buyer pays more than the item cost: its result is on screen. */
    private Game afterAProfitableSale() {
        for (long seed = 1; seed < 200; seed++) {
            Game game = Saves.newGame(seed, sink);
            if (Play.untilABuyer(game, sink, 6) && game.haggle().current().haggle().acceptAvailable()) {
                Play.accept(game);
                if (game.haggle().current().deal().profit() > 0) {
                    return game;
                }
            }
        }
        throw new AssertionError("no seed sells at a profit");
    }

    /** MS-4: taps count time, idling and the background don't, and the next commit writes it. */
    @Test
    void playTime_isTheTimeNearATap_andTheNextCommitWritesIt() {
        Game game = Saves.newGame(42, sink);
        FakeClock clock = FakeClock.sliceDay();
        int commits = sink.commits();
        game.records().noteTap(clock);
        clock.advance(20_000);
        game.records().noteTap(clock);
        clock.advance(10 * 60_000);
        game.records().noteLeft(clock);
        clock.advance(3_600_000);
        game.records().noteTap(clock);
        assertEquals(80_000, game.state().stats().playTimeMs());
        assertEquals(commits, sink.commits(), "nothing is saved by itself");
        assertEquals(0, Play.state(sink).stats().playTimeMs());
        Play.accept(game);
        assertEquals(80_000, Play.state(sink).stats().playTimeMs());
    }

    /** Check 3 reads this one: the play time as the shop opened, whatever is played after. */
    @Test
    void theUpgrade_fixesTheTimeToTheShop() {
        Play.toTheEvening(5, sink, 20);
        RecordingSink after = new RecordingSink();
        Game game = Play.withTheBarFull(sink, after);
        game.state().stats().notePlayTime(41 * 60_000L);
        assertTrue(text(game).contains("Tier: stall\nPlay time to shop: not yet\n"));
        game.day().upgrade(game.turn());
        game.state().stats().notePlayTime(30 * 60_000L);
        assertTrue(text(game).contains("Tier: shop\nPlay time to shop: 41 min\n"), text(game));
        assertEquals(41 * 60_000L, Play.state(after).stats().playTimeToShopMs());
    }

    /** F18 AC2: game numbers and versions only. Nothing in it could tell two phones, or two saves, apart. */
    @Test
    void itHoldsNoIds() {
        Game game = Play.toTheEvening(5, sink, 20);
        String text = text(game);
        assertFalse(text.contains(Long.toString(game.state().createdAtUtcMs())), text);
        assertFalse(Pattern.compile("[0-9]{7,}|[0-9a-fA-F]{8,}|://|@").matcher(text).find(), text);
        assertEquals(11, text.split("\n").length, "no line but TRD §5.3's");
    }

    private static String text(Game game) {
        return game.records().statsText(lineId -> "item_words", APP);
    }
}
