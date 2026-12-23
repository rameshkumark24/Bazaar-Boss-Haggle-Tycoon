package io.github.rameshkumark24.bazaarboss.logic.records;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.player.Tier;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Share my stats, line for line (F18; TRD §5.3). The owner reads these side by side, so not a character may drift. */
class StatsTextTest {

    private static final long TODAY = 20_810L;
    private static final String APP = "0.0.1 (1)";

    private final Locale original = Locale.getDefault();

    @AfterEach
    void restoreTheLocale() {
        Locale.setDefault(original);
    }

    /** CL-3, DV-1: the same text on a phone in any language. */
    @ParameterizedTest(name = "under {0}")
    @ValueSource(strings = {"mr-IN", "bn-IN", "ur-IN", "ar-EG", "tr-TR"})
    void theExactLines_inEveryPhoneLanguage(String tag) {
        Locale.setDefault(Locale.forLanguageTag(tag));
        Stats stats = new Stats(20_783, TODAY, 12, 31, 30, 212, 140, 5_400_000L, 2_460_000L);
        assertEquals(String.join("\n",
                "Bazaar Boss stats",
                "First played: 2026-11-26",
                "Last played: 2026-12-23",
                "Days played: 12",
                "Game days started / finished: 31 / 30",
                "Haggles: 212 (17.7 per day played)",
                "Deals: 140",
                "Best deal: Brass lamp, bought for ₹200, sold for ₹1,25,000",
                "Tier: shop",
                "Play time to shop: 41 min",
                "App 0.0.1 (1), save v1"),
                StatsText.of(stats, sold(200, 125_000), "Brass lamp", Tier.SHOP, TODAY, APP, 1));
    }

    /** F18 AC3: a new install shows zeros, not an error. */
    @Test
    void aNewGame_showsZeros() {
        assertEquals(String.join("\n",
                "Bazaar Boss stats",
                "First played: 2026-12-23",
                "Last played: 2026-12-23",
                "Days played: 1",
                "Game days started / finished: 1 / 0",
                "Haggles: 0 (0 per day played)",
                "Deals: 0",
                "Best deal: none yet",
                "Tier: stall",
                "Play time to shop: not yet",
                "App 0.0.1 (1), save v1"),
                StatsText.of(Stats.fresh(TODAY), null, null, Tier.STALL, TODAY, APP, 1));
    }

    /** TC-1: a new phone's 1970, and a date set ahead and put right. A flight west is a day behind, and stays. */
    @Test
    void aDateThatCantBeRight_readsUnknown() {
        assertDates(0, 0, 0, "unknown", "unknown");
        assertDates(TODAY - 2, TODAY + 300, TODAY, "2026-12-21", "unknown");
        assertDates(TODAY + 300, TODAY + 300, TODAY, "unknown", "unknown");
        assertDates(20_780, 20_781, TODAY, "unknown", "2026-11-24");
        assertDates(TODAY, TODAY + 1, TODAY, "2026-12-23", "2026-12-24");
    }

    private static void assertDates(long first, long last, long today, String firstShown, String lastShown) {
        String text = StatsText.of(new Stats(first, last, 1, 1, 0, 0, 0, 0, null), null, null, Tier.STALL, today,
                APP, 1);
        assertTrue(text.contains("\nFirst played: " + firstShown + "\nLast played: " + lastShown + "\n"), text);
    }

    @ParameterizedTest(name = "{0} haggles in {1} days: {2}")
    @CsvSource({"0, 1, 0", "6, 2, 3", "5, 2, 2.5", "10, 3, 3.3", "11, 3, 3.7", "0, 0, 0", "1, 20, 0.1", "1, 40, 0"})
    void hagglesPerDay_toTheNearestTenth(int haggles, int days, String shown) {
        String text = StatsText.of(new Stats(TODAY, TODAY, days, 1, 0, haggles, 0, 0, null), null, null, Tier.STALL,
                TODAY, APP, 1);
        assertTrue(text.contains("\nHaggles: " + haggles + " (" + shown + " per day played)\n"), text);
    }

    @ParameterizedTest(name = "{0} ms is {1}")
    @CsvSource({"0, 0 min", "29999, 0 min", "30000, 1 min", "2460000, 41 min", "2489999, 41 min"})
    void theTimeToTheShop_toTheNearestMinute(long ms, String shown) {
        assertTrue(shop(ms).contains("\nPlay time to shop: " + shown + "\n"));
    }

    /** A shop from a build before this one: its time was never counted, and the text doesn't invent one. */
    @Test
    void aShopFromBeforeItWasCounted_isUnknown() {
        assertTrue(shop(null).contains("\nTier: shop\nPlay time to shop: unknown\n"));
    }

    /** DR29: a first sale at a loss is the best so far, and no best deal. */
    @Test
    void aLoss_isNoBestDeal() {
        String text = StatsText.of(Stats.fresh(TODAY), sold(900, 400), "Brass lamp", Tier.STALL, TODAY, APP, 1);
        assertTrue(text.contains("\nBest deal: none yet\n"), text);
    }

    private static String shop(Long ms) {
        return StatsText.of(new Stats(TODAY, TODAY, 1, 1, 0, 0, 0, 9_000_000L, ms), null, null, Tier.SHOP, TODAY,
                APP, 1);
    }

    private static DealRecord sold(long cost, long price) {
        return new DealRecord(1, 1, Packs.BRASS_LAMP, Direction.BUYS, price, cost, price - cost, 0, null, price, 700,
                false, false, 0, 1);
    }
}
