package io.github.rameshkumark24.bazaarboss.logic.records;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the game remembers across days (TRD §4.5). records only listens. The slice keeps the fresh values: the
 * best deal ever, the found counter and the regulars' memories arrive with their features, and the save
 * writes the regulars as an empty map until then.
 */
public final class Records {

    private DealRecord bestDealEver;
    private final List<String> discovered;
    private final long lastSpecialEpochDay;
    private final long maxEpochDaySeen;
    private final long lastWelcomeBackEpochDay;
    private final String pendingTeaserId;

    /** @param bestDealEver null until the first sale */
    public Records(DealRecord bestDealEver, List<String> discovered, long lastSpecialEpochDay, long maxEpochDaySeen,
            long lastWelcomeBackEpochDay, String pendingTeaserId) {
        List<String> sorted = new ArrayList<>(discovered);
        Collections.sort(sorted);
        this.bestDealEver = bestDealEver;
        this.discovered = Collections.unmodifiableList(sorted);
        this.lastSpecialEpochDay = lastSpecialEpochDay;
        this.maxEpochDaySeen = maxEpochDaySeen;
        this.lastWelcomeBackEpochDay = lastWelcomeBackEpochDay;
        this.pendingTeaserId = pendingTeaserId;
    }

    /** A new game's records, on the phone's calendar day {@code today}. −1 means never. */
    public static Records fresh(long today) {
        return new Records(null, Collections.<String>emptyList(), -1, today, -1, null);
    }

    public DealRecord bestDealEver() {
        return bestDealEver;
    }

    /**
     * The day's deals, as it ends (TRD §4.8): a sale with a higher profit than the best ever becomes the best;
     * a tie keeps the earlier, lower seq (TRD §4.9). Purchases have no profit, so they never count.
     */
    public void noteDayDeals(List<DealRecord> deals) {
        for (DealRecord deal : deals) {
            Long profit = deal.profit();
            if (profit == null) {
                continue;
            }
            if (bestDealEver == null || profit > bestDealEver.profit()
                    || (profit.longValue() == bestDealEver.profit().longValue() && deal.seq() < bestDealEver.seq())) {
                bestDealEver = deal;
            }
        }
    }

    /** The kinds of item found, sorted by id. */
    public List<String> discovered() {
        return discovered;
    }

    public long lastSpecialEpochDay() {
        return lastSpecialEpochDay;
    }

    /** The latest calendar day seen: the guard against the clock moving back (DR26). */
    public long maxEpochDaySeen() {
        return maxEpochDaySeen;
    }

    public long lastWelcomeBackEpochDay() {
        return lastWelcomeBackEpochDay;
    }

    public String pendingTeaserId() {
        return pendingTeaserId;
    }
}
