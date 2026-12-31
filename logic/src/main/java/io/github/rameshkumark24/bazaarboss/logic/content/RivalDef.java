package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * A rival dealer at the morning auction (TRD §4.4; PRD F5): their name, their gender (for their face), the range
 * their budget for a morning is drawn from, how far past their own estimate of a lot they'll go, the
 * categories they love, and what they say (Phase 27). A rival sees only the peek (DR16), so these are all they bid
 * from. Their face comes from their id and gender, as a customer's comes from the visit (Phase 17).
 */
public final class RivalDef {

    /** The least share of their estimate a rival will pay, and the most: 50–150%. */
    public static final int RISK_MIN_BP = 5_000;
    public static final int RISK_MAX_BP = 15_000;

    /** They bid: their words name the price. */
    public static final String BIDS = "dealer_bid";
    /** They've stopped bidding. */
    public static final String STOPS = "dealer_out";
    /** They won the lot. */
    public static final String WINS = "dealer_won";
    /** The player won it. */
    public static final String LOSES = "dealer_lost";
    /** Every moment a rival has words for, and every rival has words for each. */
    public static final List<String> MOMENTS = Collections.unmodifiableList(
            Arrays.asList(BIDS, STOPS, WINS, LOSES));

    private final String id;
    private final String nameLineId;
    private final Gender gender;
    private final long budgetMin;
    private final long budgetMax;
    private final int riskBp;
    private final List<String> favouriteCategoryIds;
    private final SortedMap<String, List<String>> lineSets;

    /**
     * @param budgetMin the least a morning's budget is drawn as, ₹
     * @param budgetMax the most, ₹
     * @param riskBp how much of their estimate they'll pay at most: under 10,000 stops short of it, over goes past
     * @param lineSets the line IDs for each of {@link #MOMENTS}, in the order they're used; {@code auction.RivalWords}
     *         picks one
     */
    public RivalDef(String id, String nameLineId, Gender gender, long budgetMin, long budgetMax, int riskBp,
            List<String> favouriteCategoryIds, SortedMap<String, List<String>> lineSets) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        Check.arg(!"none".equals(id) && !"player".equals(id),
                id + ": an auction's leader is none, player or a rival's id, so a rival can't be called that");
        Check.arg(nameLineId != null, id + ": a rival has a name line");
        Check.arg(gender != null, id + ": a rival has a gender, for their face");
        Check.arg(budgetMin >= 1 && budgetMin <= budgetMax,
                id + ": a rival's budget is drawn from ₹1 or more, its least no more than its most");
        Check.arg(riskBp >= RISK_MIN_BP && riskBp <= RISK_MAX_BP,
                id + ": riskBp is " + riskBp + ", not " + RISK_MIN_BP + "–" + RISK_MAX_BP);
        Check.arg(new HashSet<>(favouriteCategoryIds).size() == favouriteCategoryIds.size(),
                id + ": a favourite category is named once");
        Check.arg(lineSets.keySet().equals(new TreeSet<>(MOMENTS)),
                id + ": has lines for " + lineSets.keySet() + ", not for each of " + MOMENTS + " (F5)");
        SortedMap<String, List<String>> sets = new TreeMap<>();
        for (Map.Entry<String, List<String>> set : lineSets.entrySet()) {
            Check.arg(!set.getValue().isEmpty(), id + ": has no line for " + set.getKey() + " (F5)");
            for (String lineId : set.getValue()) {
                Check.arg(lineId.startsWith("dealer_"),
                        id + ": lists " + lineId + " under " + set.getKey() + ", which isn't a dealer's line");
            }
            sets.put(set.getKey(), Collections.unmodifiableList(new ArrayList<>(set.getValue())));
        }
        this.id = id;
        this.nameLineId = nameLineId;
        this.gender = gender;
        this.budgetMin = budgetMin;
        this.budgetMax = budgetMax;
        this.riskBp = riskBp;
        this.favouriteCategoryIds = Collections.unmodifiableList(new ArrayList<>(favouriteCategoryIds));
        this.lineSets = Collections.unmodifiableSortedMap(sets);
    }

    public String id() {
        return id;
    }

    public String nameLineId() {
        return nameLineId;
    }

    public Gender gender() {
        return gender;
    }

    public long budgetMin() {
        return budgetMin;
    }

    public long budgetMax() {
        return budgetMax;
    }

    public int riskBp() {
        return riskBp;
    }

    public List<String> favouriteCategoryIds() {
        return favouriteCategoryIds;
    }

    public boolean loves(String categoryId) {
        return favouriteCategoryIds.contains(categoryId);
    }

    /** What they say at one of {@link #MOMENTS}: line IDs, never none. */
    public List<String> lines(String moment) {
        List<String> lines = lineSets.get(moment);
        Check.arg(lines != null, id + " has no moment " + moment);
        return lines;
    }

    public SortedMap<String, List<String>> lineSets() {
        return lineSets;
    }

    @Override
    public String toString() {
        return "RivalDef{" + id + ", budget " + budgetMin + "–" + budgetMax + ", risk " + riskBp + "}";
    }
}
