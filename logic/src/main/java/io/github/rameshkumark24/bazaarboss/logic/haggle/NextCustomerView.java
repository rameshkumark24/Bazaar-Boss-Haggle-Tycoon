package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;

/**
 * Who comes next, as a result shows it (PRD F2, Phase 12a): the customer already waiting, and whether they're
 * selling to the player or buying from them. Never their prices (DR7).
 */
public final class NextCustomerView {

    private final String customerLineId;
    private final boolean selling;

    private NextCustomerView(String customerLineId, boolean selling) {
        this.customerLineId = customerLineId;
        this.selling = selling;
    }

    /** The waiting visit, as the result says it. */
    public static NextCustomerView of(Visit waiting, CustomerTypeDef type) {
        return new NextCustomerView(type.nameLineId(), waiting.direction() == Direction.SELLS);
    }

    public String customerLineId() {
        return customerLineId;
    }

    /** Whether they bring something to sell; otherwise they come to buy one of the player's items. */
    public boolean selling() {
        return selling;
    }
}
