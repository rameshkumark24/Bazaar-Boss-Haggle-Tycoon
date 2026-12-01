package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;

/**
 * One customer's visit (TRD §4.5). The walk-away price is fixed when the visit is made and never moves (DR6),
 * and it leaves logic only as a deal's verdict (DR7): no view has a field for it.
 */
public final class Visit {

    private final long id;
    private final String customerTypeId;
    private final String regularId;
    private final Direction direction;
    private final Long wantsItemId;
    private final OfferedItem brings;
    private final long walkAway;
    private final long openingPrice;
    int patience;
    int mood;
    VisitStatus status;
    private final boolean calledBack;

    /**
     * @param regularId the regular this is, or null (regulars arrive with F3)
     * @param wantsItemId when they buy: the item on display they want; otherwise null
     * @param brings when they sell: what they bring; otherwise null
     */
    public Visit(long id, String customerTypeId, String regularId, Direction direction, Long wantsItemId,
            OfferedItem brings, long walkAway, long openingPrice, int patience, int mood, VisitStatus status,
            boolean calledBack) {
        Check.arg(id >= 1, "ids come from the save's counter, from 1");
        Check.arg(direction == Direction.SELLS ? brings != null && wantsItemId == null
                : brings == null && wantsItemId != null, "a seller brings an item; a buyer wants one on display");
        Check.arg(walkAway >= 1 && openingPrice >= 1, "prices are at least ₹1");
        Check.arg(patience >= 0, "patience never goes below 0");
        Check.arg(mood >= -100 && mood <= 100, "mood runs −100 to 100, not " + mood);
        this.id = id;
        this.customerTypeId = customerTypeId;
        this.regularId = regularId;
        this.direction = direction;
        this.wantsItemId = wantsItemId;
        this.brings = brings;
        this.walkAway = walkAway;
        this.openingPrice = openingPrice;
        this.patience = patience;
        this.mood = mood;
        this.status = status;
        this.calledBack = calledBack;
    }

    public long id() {
        return id;
    }

    public String customerTypeId() {
        return customerTypeId;
    }

    public String regularId() {
        return regularId;
    }

    public Direction direction() {
        return direction;
    }

    public Long wantsItemId() {
        return wantsItemId;
    }

    public OfferedItem brings() {
        return brings;
    }

    /** Where they'd walk away (DR6). For the save, and for the verdict after a deal (DR7); never for a view. */
    public long walkAway() {
        return walkAway;
    }

    public long openingPrice() {
        return openingPrice;
    }

    public int patience() {
        return patience;
    }

    public int mood() {
        return mood;
    }

    public VisitStatus status() {
        return status;
    }

    /** Whether they've called the player back once already (DR14; Phase 9). */
    public boolean calledBack() {
        return calledBack;
    }

    /** The item this visit is about: what a seller brings. */
    public String itemDefId() {
        Check.state(brings != null, "buyers' visits arrive in Phase 9");
        return brings.itemDefId();
    }
}
