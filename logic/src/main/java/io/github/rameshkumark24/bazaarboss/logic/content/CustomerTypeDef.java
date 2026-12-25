package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * A kind of customer, built on a personality (TRD §4.4; F3): which ways they trade, their gender (which picks
 * each line's variant, CL-1), the categories they love, and their name and verdict lines. Their
 * face isn't here: it comes from the visit (core.art.FaceKit). The full line sets arrive with the dialogue (Phase 26).
 */
public final class CustomerTypeDef {

    private final String id;
    private final String personalityId;
    private final String nameLineId;
    private final boolean buys;
    private final boolean sells;
    private final Gender gender;
    private final List<String> favouriteCategoryIds;
    private final String verdictBuyLineId;
    private final String verdictSellLineId;

    /**
     * @param verdictBuyLineId the verdict after the player buys from them: null when they don't sell
     * @param verdictSellLineId the verdict after the player sells to them: null when they don't buy
     */
    public CustomerTypeDef(String id, String personalityId, String nameLineId, boolean buys, boolean sells,
            Gender gender, List<String> favouriteCategoryIds, String verdictBuyLineId, String verdictSellLineId) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        Check.arg(buys || sells, id + ": a customer buys, sells or both");
        Check.arg(gender != null, id + ": a customer has a gender, which picks their lines' variants (CL-1)");
        Check.arg(sells == (verdictBuyLineId != null), id + (sells
                ? ": a customer who sells needs a verdictBuyLineId, for after the player buys"
                : ": a customer who doesn't sell has no verdictBuyLineId: make it null"));
        Check.arg(buys == (verdictSellLineId != null), id + (buys
                ? ": a customer who buys needs a verdictSellLineId, for after the player sells"
                : ": a customer who doesn't buy has no verdictSellLineId: make it null"));
        Check.arg(new HashSet<>(favouriteCategoryIds).size() == favouriteCategoryIds.size(),
                id + ": a favourite category is listed twice");
        this.id = id;
        this.personalityId = personalityId;
        this.nameLineId = nameLineId;
        this.buys = buys;
        this.sells = sells;
        this.gender = gender;
        this.favouriteCategoryIds = Collections.unmodifiableList(new ArrayList<>(favouriteCategoryIds));
        this.verdictBuyLineId = verdictBuyLineId;
        this.verdictSellLineId = verdictSellLineId;
    }

    public String id() {
        return id;
    }

    public String personalityId() {
        return personalityId;
    }

    public String nameLineId() {
        return nameLineId;
    }

    /** Whether they come to buy from the player's stock. */
    public boolean buys() {
        return buys;
    }

    /** Whether they walk in to sell to the player. */
    public boolean sells() {
        return sells;
    }

    public Gender gender() {
        return gender;
    }

    /** The categories they love, in content's order: a collector's (PRD F3). May be empty. */
    public List<String> favouriteCategoryIds() {
        return favouriteCategoryIds;
    }

    /** Whether they love this category. */
    public boolean loves(String categoryId) {
        return favouriteCategoryIds.contains(categoryId);
    }

    /**
     * The verdict after the player buys from them, as a line ID: "He'd have taken {price}." (F2 AC5). Its
     * variant follows {@link #gender()}. Null when they don't sell.
     */
    public String verdictBuyLineId() {
        return verdictBuyLineId;
    }

    /** The verdict after the player sells to them: "She'd have gone to {price}." Null when they don't buy. */
    public String verdictSellLineId() {
        return verdictSellLineId;
    }
}
