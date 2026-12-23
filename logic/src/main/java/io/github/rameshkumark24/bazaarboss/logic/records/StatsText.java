package io.github.rameshkumark24.bazaarboss.logic.records;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import io.github.rameshkumark24.bazaarboss.logic.player.Tier;

/**
 * Share my stats, word for word (PRD F18; TRD §5.3): the player's own game numbers and the versions, and nothing that
 * says whose phone it is: no name, and no device, account or advertising ID. It's the same English in every voice and
 * phone language, with ISO dates (CL-3), so the reports testers send can be read side by side (PRD §12.2).
 */
public final class StatsText {

    private static final String UNKNOWN = "unknown";

    private StatsText() {
    }

    /**
     * @param best the sale with the highest profit so far, or null; one at a loss is no best deal (DR29)
     * @param bestItem the best deal's item in words; read only when there is one
     * @param today the phone's calendar day: a date after it can't be right either
     * @param app this build's version, as Settings shows it: "0.0.1 (1)"
     */
    public static String of(Stats stats, DealRecord best, String bestItem, Tier tier, long today, String app,
            int saveFormat) {
        String text = "Bazaar Boss stats"
                + "\nFirst played: " + date(stats.firstPlayedEpochDay(), today)
                + "\nLast played: " + date(stats.lastPlayedEpochDay(), today)
                + "\nDays played: " + stats.daysPlayed()
                + "\nGame days started / finished: " + stats.gameDaysStarted() + " / " + stats.gameDaysFinished()
                + "\nHaggles: " + stats.haggles() + " (" + perDay(stats.haggles(), stats.daysPlayed())
                + " per day played)"
                + "\nDeals: " + stats.deals();
        return text + "\nBest deal: " + (best == null || best.profit() <= 0 ? "none yet" : bestItem + ", "
                + "bought for " + IndianNumberFormat.rupees(best.costBasis())
                + ", sold for " + IndianNumberFormat.rupees(best.price()))
                + "\nTier: " + tier.id()
                + "\nPlay time to shop: " + toShop(stats, tier)
                + "\nApp " + app + ", save v" + saveFormat;
    }

    /** "2026-12-23", or "unknown": before the game existed, or more than a day ahead of today (TC-1; a flight west). */
    private static String date(long epochDay, long today) {
        return Stats.isReal(epochDay) && epochDay <= today + 1 ? Dates.formatIso(epochDay) : UNKNOWN;
    }

    /** To the nearest tenth, in whole numbers (TRD §4.2): "2.5", or "3" when it's exact. */
    private static String perDay(int haggles, int days) {
        long tenths = days == 0 ? 0 : (haggles * 10L + days / 2) / days;
        return tenths / 10 + (tenths % 10 == 0 ? "" : "." + tenths % 10);
    }

    /** "41 min", to the nearest minute; a shop from before play time was counted (Phase 21) doesn't know. */
    private static String toShop(Stats stats, Tier tier) {
        Long ms = stats.playTimeToShopMs();
        if (ms == null) {
            return tier == Tier.STALL ? "not yet" : UNKNOWN;
        }
        return (ms + 30_000L) / 60_000L + " min";
    }
}
