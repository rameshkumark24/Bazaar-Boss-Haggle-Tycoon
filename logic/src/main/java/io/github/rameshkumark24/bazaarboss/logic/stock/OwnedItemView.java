package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;

/**
 * One of the player's items, as the Reveal, Sort and the godown list it (PRD F5 AC6, F9; Phase 18): its name and
 * drawing, its condition, what it cost and what it scraps for, and whether a buyer has asked for it. It says
 * "fake" only once the player has found the clue that proves it (F4).
 */
public final class OwnedItemView {

    private final long id;
    private final String itemDefId;
    private final String itemLineId;
    private final String artKit;
    private final String categoryId;
    private final int condition;
    private final boolean knownFake;
    private final long paid;
    private final long scrapValue;
    private final Integer displaySlot;
    private final boolean reserved;

    private OwnedItemView(ItemDef def, OwnedItem item) {
        this.id = item.id();
        this.itemDefId = def.id();
        this.itemLineId = def.nameLineId();
        this.artKit = def.artKit();
        this.categoryId = def.categoryId();
        this.condition = item.condition();
        this.knownFake = item.knownFake();
        this.paid = item.paid();
        this.scrapValue = ScrapRules.priceOf(def);
        this.displaySlot = item.displaySlot();
        this.reserved = item.reserved();
    }

    public static OwnedItemView of(ItemDef def, OwnedItem item) {
        return new OwnedItemView(def, item);
    }

    public long id() {
        return id;
    }

    public String itemDefId() {
        return itemDefId;
    }

    public String itemLineId() {
        return itemLineId;
    }

    /** How the item is drawn, {@code shape:material} (DESIGN §2.7, 14). */
    public String artKit() {
        return artKit;
    }

    public String categoryId() {
        return categoryId;
    }

    /** 1 to 5, which the screen names in words. */
    public int condition() {
        return condition;
    }

    /** Whether the player has found it out to be a fake. Never true before they have (F4). */
    public boolean knownFake() {
        return knownFake;
    }

    /** What the player paid for it: 0 for a gift. */
    public long paid() {
        return paid;
    }

    /** What the scrap dealer gives for it, now and always (DR4). */
    public long scrapValue() {
        return scrapValue;
    }

    public boolean onDisplay() {
        return displaySlot != null;
    }

    /** Whether a buyer has asked for it: it can't be scrapped or moved until they've gone (HE-7). */
    public boolean reserved() {
        return reserved;
    }
}
