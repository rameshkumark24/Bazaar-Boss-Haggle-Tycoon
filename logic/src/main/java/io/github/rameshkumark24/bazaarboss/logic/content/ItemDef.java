package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A kind of item (TRD §4.4). Read-only content; an owned or offered item points at one by its permanent id. It
 * has 2–3 clues, one of each kind at most, and how it's drawn: its art kit (Phase 15).
 */
public final class ItemDef {

    private final String id;
    private final String categoryId;
    private final String nameLineId;
    private final long baseValue;
    private final long scrapValue;
    private final int conditionMin;
    private final int conditionMax;
    private final int fakeChanceBp;
    private final Rarity rarity;
    private final List<ClueDef> clues;
    private final String artKit;

    public ItemDef(String id, String categoryId, String nameLineId, long baseValue, long scrapValue, int conditionMin,
            int conditionMax, int fakeChanceBp, Rarity rarity, List<ClueDef> clues, String artKit) {
        Check.arg(ContentPack.isValidId(id), "a content id is lowercase, 2–40 characters: " + id);
        Check.arg(scrapValue >= 1 && scrapValue < baseValue, id + ": scrap is worth at least ₹1, and less than the item");
        Check.arg(1 <= conditionMin && conditionMin <= conditionMax && conditionMax <= 5, id + ": condition runs 1–5");
        Check.arg(fakeChanceBp >= 0 && fakeChanceBp <= 10_000, id + ": the fake chance is 0–10,000 bp");
        Check.arg(rarity != null, id + ": an item is common, uncommon or rare");
        Check.arg(clues != null && clues.size() >= 2 && clues.size() <= 3, id + ": an item has 2–3 clues (PRD F4)");
        Set<ClueDef.Kind> kinds = new HashSet<>();
        for (ClueDef clue : clues) {
            Check.arg(kinds.add(clue.kind()), id + ": two of its clues are about its " + clue.kind().id());
        }
        Check.arg(artKit != null && !artKit.isEmpty(), id + ": an item says how it's drawn, its art kit");
        this.id = id;
        this.categoryId = categoryId;
        this.nameLineId = nameLineId;
        this.baseValue = baseValue;
        this.scrapValue = scrapValue;
        this.conditionMin = conditionMin;
        this.conditionMax = conditionMax;
        this.fakeChanceBp = fakeChanceBp;
        this.rarity = rarity;
        this.clues = Collections.unmodifiableList(new ArrayList<>(clues));
        this.artKit = artKit;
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

    public Rarity rarity() {
        return rarity;
    }

    /** Its clues, in the order Inspect shows them. */
    public List<ClueDef> clues() {
        return clues;
    }

    /** This item's clue with this id, or null if it has none. */
    public ClueDef clue(String clueId) {
        for (ClueDef clue : clues) {
            if (clue.id().equals(clueId)) {
                return clue;
            }
        }
        return null;
    }

    /** How it's drawn: "shape:material" (core's ItemKit). */
    public String artKit() {
        return artKit;
    }
}
