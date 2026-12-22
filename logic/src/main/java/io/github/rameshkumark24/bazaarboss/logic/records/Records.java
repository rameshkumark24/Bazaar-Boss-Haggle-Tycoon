package io.github.rameshkumark24.bazaarboss.logic.records;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the game remembers across days (TRD §4.5). records only listens: to the day's deals for the best deal
 * ever, and to each haggle that opens for the found counter (PRD F4 AC4; Phase 15). The regulars' memories
 * arrive with their feature, and the save writes the regulars as an empty map until then.
 */
public final class Records {

    private DealRecord bestDealEver;
    private final List<String> discovered;
    private final long lastSpecialEpochDay;
    private final long maxEpochDaySeen;
    private final long lastWelcomeBackEpochDay;
    private String pendingTeaserId;

    /** @param bestDealEver null until the first sale */
    public Records(DealRecord bestDealEver, List<String> discovered, long lastSpecialEpochDay, long maxEpochDaySeen,
            long lastWelcomeBackEpochDay, String pendingTeaserId) {
        List<String> sorted = new ArrayList<>(discovered);
        Collections.sort(sorted);
        this.bestDealEver = bestDealEver;
        this.discovered = sorted;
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

    /** The kinds of item found, sorted by id: "Found X of 40" counts them (F4 AC4). */
    public List<String> discovered() {
        return Collections.unmodifiableList(discovered);
    }

    /**
     * The player has seen this kind of item, in a haggle: the first time, the found counter goes up by one; after
     * that, never again (F4 AC4).
     *
     * @return whether it was new
     */
    public boolean discover(String itemDefId) {
        int at = Collections.binarySearch(discovered, itemDefId);
        if (at >= 0) {
            return false;
        }
        discovered.add(-at - 1, itemDefId);
        return true;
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

    /** What tomorrow holds, as the last kanakku promised it (DR27), or null: the stall has opened since. */
    public String pendingTeaserId() {
        return pendingTeaserId;
    }

    /** The day's end promises this for tomorrow (DR27). */
    public void tease(String teaserId) {
        pendingTeaserId = teaserId;
    }

    /** The stall opens, and the promise is kept: nothing is pending until the next day's end. */
    public void keepTeaser() {
        pendingTeaserId = null;
    }
}
