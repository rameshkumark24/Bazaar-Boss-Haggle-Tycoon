package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * One of the specials a calendar day can bring (TRD §4.4; PRD F6 AC4, DR26): a lot of one category at its own
 * auction, or a visitor who sells a named item. Everything a special brings is genuine.
 */
public final class SpecialDef {

    private final String id;
    private final String lineId;
    private final String lotCategoryId;
    private final String customerTypeId;
    private final String bringsItemId;

    /**
     * @param lotCategoryId what every item of its lot is, or null: it's a visitor
     * @param customerTypeId who visits, or null: it's a lot
     * @param bringsItemId what they bring to sell, with {@code customerTypeId} and only then
     */
    public SpecialDef(String id, String lineId, String lotCategoryId, String customerTypeId, String bringsItemId) {
        Check.arg(ContentPack.isValidId(id), "a special's id is lowercase, 2–40 characters, not " + id);
        Check.arg((lotCategoryId == null) != (customerTypeId == null), "special " + id
                + " is a lot of a category or a visitor of a customer type: one of the two");
        Check.arg((customerTypeId == null) == (bringsItemId == null), "special " + id
                + ": a visitor brings an item, and only a visitor does");
        this.id = id;
        this.lineId = lineId;
        this.lotCategoryId = lotCategoryId;
        this.customerTypeId = customerTypeId;
        this.bringsItemId = bringsItemId;
    }

    public String id() {
        return id;
    }

    /** What the stall's card says of it: "A toy shop is closing. Its lot is all toys." */
    public String lineId() {
        return lineId;
    }

    /** Whether it's a lot, at its own auction; otherwise a visitor. */
    public boolean lot() {
        return lotCategoryId != null;
    }

    public String lotCategoryId() {
        return lotCategoryId;
    }

    public String customerTypeId() {
        return customerTypeId;
    }

    public String bringsItemId() {
        return bringsItemId;
    }
}
