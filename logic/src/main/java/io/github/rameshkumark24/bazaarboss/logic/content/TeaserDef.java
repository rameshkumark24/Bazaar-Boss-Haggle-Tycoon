package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A line at the day's end about tomorrow, and what makes it true (TRD §4.4; PRD DR27): a customer type, and either
 * the category they want to buy from or the item they bring to sell.
 */
public final class TeaserDef {

    private final String id;
    private final String lineId;
    private final String customerTypeId;
    private final String wantsCategoryId;
    private final String bringsItemId;

    /**
     * @param wantsCategoryId what a buyer asks for, or null: they come to sell
     * @param bringsItemId what a seller brings, or null: they come to buy
     */
    public TeaserDef(String id, String lineId, String customerTypeId, String wantsCategoryId, String bringsItemId) {
        Check.arg(ContentPack.isValidId(id), "a teaser's id is lowercase, 2–40 characters, not " + id);
        Check.arg((wantsCategoryId == null) != (bringsItemId == null), "teaser " + id
                + " names a category its customer wants or an item they bring: one of the two");
        this.id = id;
        this.lineId = lineId;
        this.customerTypeId = customerTypeId;
        this.wantsCategoryId = wantsCategoryId;
        this.bringsItemId = bringsItemId;
    }

    public String id() {
        return id;
    }

    /** "Tomorrow: …" */
    public String lineId() {
        return lineId;
    }

    public String customerTypeId() {
        return customerTypeId;
    }

    /** Whether the customer comes to buy; otherwise they bring something to sell. */
    public boolean wants() {
        return wantsCategoryId != null;
    }

    public String wantsCategoryId() {
        return wantsCategoryId;
    }

    public String bringsItemId() {
        return bringsItemId;
    }
}
