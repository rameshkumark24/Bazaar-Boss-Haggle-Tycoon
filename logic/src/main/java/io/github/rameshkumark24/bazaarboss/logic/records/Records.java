package io.github.rameshkumark24.bazaarboss.logic.records;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * What the game remembers across days (TRD §4.5). records only listens: to the day's deals for the best deal
 * ever, to each haggle that opens for the found counter (PRD F4 AC4; Phase 15), and to each deal with a regular for
 * what they'll bring up next time (F3 AC2; Phase 20a). It keeps the calendar days Today's special and Welcome back
 * go by (DR26, DR28).
 */
public final class Records {

    private DealRecord bestDealEver;
    private final List<String> discovered;
    private final SortedMap<String, RegularMemory> regulars;
    private long lastSpecialEpochDay;
    private long maxEpochDaySeen;
    private String pendingTeaserId;

    /**
     * @param bestDealEver null until the first sale
     * @param regulars each regular the player has dealt with, by their content id
     * @param lastSpecialEpochDay the calendar day of the last special claimed, −1 for never
     */
    public Records(DealRecord bestDealEver, List<String> discovered, Map<String, RegularMemory> regulars,
            long lastSpecialEpochDay, long maxEpochDaySeen, String pendingTeaserId) {
        List<String> sorted = new ArrayList<>(discovered);
        Collections.sort(sorted);
        this.bestDealEver = bestDealEver;
        this.discovered = sorted;
        this.regulars = new TreeMap<>(regulars);
        this.lastSpecialEpochDay = lastSpecialEpochDay;
        this.maxEpochDaySeen = maxEpochDaySeen;
        this.pendingTeaserId = pendingTeaserId;
    }

    /**
     * A new game's records, on the phone's calendar day {@code today}: it's the latest day seen, so nobody is welcomed
     * back to a game they've just started (TC-2). −1 means never.
     */
    public static Records fresh(long today) {
        return new Records(null, Collections.<String>emptyList(), Collections.<String, RegularMemory>emptyMap(), -1,
                today, null);
    }

    public DealRecord bestDealEver() {
        return bestDealEver;
    }

    /**
     * The day's deals, as it ends (TRD §4.8): a sale with a higher profit than the best ever becomes the best;
     * a tie keeps the earlier, lower seq (TRD §4.9). Purchases have no profit, so they never count.
     */
    public void noteDayDeals(List<DealRecord> deals) {
        bestDealEver = bestWith(deals);
    }

    /**
     * The best deal ever with these counted too, by the same rule, or null before the first sale: Share my stats counts
     * today's before the day has ended (F18). It changes nothing.
     */
    public DealRecord bestWith(List<DealRecord> deals) {
        DealRecord best = bestDealEver;
        for (DealRecord deal : deals) {
            Long profit = deal.profit();
            if (profit == null) {
                continue;
            }
            if (best == null || profit > best.profit()
                    || (profit.longValue() == best.profit().longValue() && deal.seq() < best.seq())) {
                best = deal;
            }
        }
        return best;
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

    /** The last deal with each regular, by their content id, sorted: what they bring up when they're back (F3 AC2). */
    public SortedMap<String, RegularMemory> regulars() {
        return Collections.unmodifiableSortedMap(regulars);
    }

    /** The last deal with this regular, or null: none yet, or it isn't a regular ({@code regularId} null). */
    public RegularMemory regular(String regularId) {
        return regularId == null ? null : regulars.get(regularId);
    }

    /** A deal with a regular: it's what they remember now. */
    public void remember(String regularId, RegularMemory deal) {
        regulars.put(regularId, deal);
    }

    /** The calendar day of the last special claimed, or −1: never. */
    public long lastSpecialEpochDay() {
        return lastSpecialEpochDay;
    }

    /** Today's special was claimed: the next comes with the next calendar day (F6 AC4). */
    public void noteSpecial(long today) {
        lastSpecialEpochDay = today;
    }

    /**
     * The latest calendar day seen: the guard against the clock moving back (DR26), and the day a gap is counted from
     * (DR28).
     */
    public long maxEpochDaySeen() {
        return maxEpochDaySeen;
    }

    /** The game is open on this calendar day: a later one than any before is the latest seen. */
    public void see(long today) {
        maxEpochDaySeen = Math.max(maxEpochDaySeen, today);
    }

    /** The phone's date was put right (DR26): days go on from today, and today has its special. */
    public void restartDatesAt(long today) {
        maxEpochDaySeen = today;
        lastSpecialEpochDay = Math.min(lastSpecialEpochDay, today - 1);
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
