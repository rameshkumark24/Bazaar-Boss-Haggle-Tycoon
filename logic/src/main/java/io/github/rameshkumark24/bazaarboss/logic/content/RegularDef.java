package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A regular (TRD §4.4; PRD F3): a customer who comes back with the same face, and whose first line is about the last
 * deal with them. They haggle as their customer type does. Their name says what they do, never who their people are
 * (F3 AC4).
 */
public final class RegularDef {

    private final String id;
    private final String customerTypeId;
    private final String nameLineId;

    public RegularDef(String id, String customerTypeId, String nameLineId) {
        Check.arg(ContentPack.isValidId(id), "a regular's id is lowercase, 2–40 characters, not " + id);
        this.id = id;
        this.customerTypeId = customerTypeId;
        this.nameLineId = nameLineId;
    }

    public String id() {
        return id;
    }

    public String customerTypeId() {
        return customerTypeId;
    }

    /** "Regular trader": how the haggle and the stall's line name them. */
    public String nameLineId() {
        return nameLineId;
    }
}
