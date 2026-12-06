package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/** A kind of item (TRD §4.4). Read-only content; an owned or offered item points at one by its permanent id. */
public final class ItemDef {

    private final String id;
    private final String categoryId;
    private final String nameLineId;
    private final long baseValue;
    private final long scrapValue;
    private final int conditionMin;
    private final int conditionMax;
    private final int fakeChanceBp;

    public ItemDef(String id, String categoryId, String nameLineId, long baseValue, long scrapValue, int conditionMin,
            int conditionMax, int fakeChanceBp) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        Check.arg(scrapValue >= 1 && scrapValue < baseValue, id + ": scrap is worth at least ₹1, and less than the item");
        Check.arg(1 <= conditionMin && conditionMin <= conditionMax && conditionMax <= 5, id + ": condition runs 1–5");
        Check.arg(fakeChanceBp >= 0 && fakeChanceBp <= 10_000, id + ": the fake chance is 0–10,000 bp");
        this.id = id;
        this.categoryId = categoryId;
        this.nameLineId = nameLineId;
        this.baseValue = baseValue;
        this.scrapValue = scrapValue;
        this.conditionMin = conditionMin;
        this.conditionMax = conditionMax;
        this.fakeChanceBp = fakeChanceBp;
    }

    public String id() {
        return id;
    }

    /** Its category: a collector may love it (PRD F3). The pack checks the category exists. */
    public String categoryId() {
        return categoryId;
    }

    public String nameLineId() {
        return nameLineId;
    }

    /** What it's worth in perfect condition. */
    public long baseValue() {
        return baseValue;
    }

    /** What it sells for as scrap, at once (DR4). */
    public long scrapValue() {
        return scrapValue;
    }

    public int conditionMin() {
        return conditionMin;
    }

    public int conditionMax() {
        return conditionMax;
    }

    public int fakeChanceBp() {
        return fakeChanceBp;
    }
}
