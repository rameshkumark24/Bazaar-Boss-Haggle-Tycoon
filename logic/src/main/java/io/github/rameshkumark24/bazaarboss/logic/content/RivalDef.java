package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * A rival dealer at the morning auction (TRD §4.4; PRD F5): their name, their gender (for their face), the range
 * their budget for a morning is drawn from, how far past their own estimate of a lot they'll go, and the
 * categories they love. A rival sees only the peek (DR16), so these are all they bid from. Their face comes from
 * their id and gender, as a customer's comes from the visit (Phase 17).
 */
public final class RivalDef {

    /** The least share of their estimate a rival will pay, and the most: 50–150%. */
    public static final int RISK_MIN_BP = 5_000;
    public static final int RISK_MAX_BP = 15_000;

    private final String id;
    private final String nameLineId;
    private final Gender gender;
    private final long budgetMin;
    private final long budgetMax;
    private final int riskBp;
    private final List<String> favouriteCategoryIds;

    /**
     * @param budgetMin the least a morning's budget is drawn as, ₹
     * @param budgetMax the most, ₹
     * @param riskBp how much of their estimate they'll pay at most: under 10,000 stops short of it, over goes past
     */
    public RivalDef(String id, String nameLineId, Gender gender, long budgetMin, long budgetMax, int riskBp,
            List<String> favouriteCategoryIds) {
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
        this.id = id;
        this.nameLineId = nameLineId;
        this.gender = gender;
        this.budgetMin = budgetMin;
        this.budgetMax = budgetMax;
        this.riskBp = riskBp;
        this.favouriteCategoryIds = Collections.unmodifiableList(new ArrayList<>(favouriteCategoryIds));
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

    @Override
    public String toString() {
        return "RivalDef{" + id + ", budget " + budgetMin + "–" + budgetMax + ", risk " + riskBp + "}";
    }
}
