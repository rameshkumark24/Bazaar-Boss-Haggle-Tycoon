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
    private final int patienceMax;
    int mood;
    VisitStatus status;
    boolean calledBack;

    /**
     * @param regularId the regular this is, or null: a customer the player meets once (F3)
     * @param wantsItemId when they buy: the item on display they want; otherwise null
     * @param brings when they sell: what they bring; otherwise null
     */
    public Visit(long id, String customerTypeId, String regularId, Direction direction, Long wantsItemId,
            OfferedItem brings, long walkAway, long openingPrice, int patience, int patienceMax, int mood,
            VisitStatus status, boolean calledBack) {
        Check.arg(id >= 1, "ids come from the save's counter, from 1");
        Check.arg(direction == Direction.SELLS ? brings != null && wantsItemId == null
                : brings == null && wantsItemId != null, "a seller brings an item; a buyer wants one on display");
        Check.arg(walkAway >= 1 && openingPrice >= 1, "prices are at least ₹1");
        Check.arg(patienceMax >= 1 && patience >= 0 && patience <= patienceMax,
                "patience runs from its start, at least 1, down to 0: not " + patience + " of " + patienceMax);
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
        this.patienceMax = patienceMax;
        this.mood = mood;
        this.status = status;
        this.calledBack = calledBack;
    }

    /** The same visit, by the regular of this type (F3): they haggle as any of their type does. */
    public Visit asRegular(String regular) {
        return new Visit(id, customerTypeId, regular, direction, wantsItemId, brings, walkAway, openingPrice, patience,
                patienceMax, mood, status, calledBack);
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

    /** The patience they arrived with: their personality's, and more or less with the player's reputation (F8). */
    public int patienceMax() {
        return patienceMax;
    }

    public int mood() {
        return mood;
    }

    public VisitStatus status() {
        return status;
    }

    /**
     * A waiting customer goes without a haggle (DR40, HE-7): the stall closed for the day, or what they wanted has
     * gone. No reputation changes.
     */
    public void leaveQuietly() {
        Check.state(status == VisitStatus.WAITING, "only a waiting customer leaves quietly, not one " + status.id());
        status = VisitStatus.LEFT;
    }

    /** Whether they've called the player back once already (DR14; Phase 9). */
    public boolean calledBack() {
        return calledBack;
    }

    /** What a seller brings. A buyer's item is in the godown, as {@link #wantsItemId()}. */
    public String itemDefId() {
        Check.state(brings != null, "a buyer's item is in the godown, not in the visit");
        return brings.itemDefId();
    }
}
