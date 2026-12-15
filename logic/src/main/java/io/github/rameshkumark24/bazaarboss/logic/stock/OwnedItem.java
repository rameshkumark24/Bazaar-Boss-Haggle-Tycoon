package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An item the player holds (TRD §4.5). Whether it's fake was fixed when it was made (DR20). While a buyer
 * haggles for it, it's reserved by their visit, so it can't be sold twice (PRD §7.10).
 */
public final class OwnedItem {

    private final long id;
    private final String itemDefId;
    private final int condition;
    private final boolean fake;
    private final List<String> cluesSeen;
    private final long paid;
    private final int acquiredDay;
    private Integer displaySlot;
    private Long reservedByVisit;

    /**
     * @param paid what the player paid: 0 for a gift
     * @param displaySlot the stall's slot, from 0, or null: in the godown only
     * @param reservedByVisit the visit of the buyer haggling for it, or null
     */
    public OwnedItem(long id, String itemDefId, int condition, boolean fake, List<String> cluesSeen, long paid,
            int acquiredDay, Integer displaySlot, Long reservedByVisit) {
        Check.arg(id >= 1, "ids come from the save's counter, from 1");
        Check.arg(condition >= 1 && condition <= 5, "condition runs 1–5, not " + condition);
        Check.arg(paid >= 0, "an item is paid for with ₹0 or more, not " + paid);
        Check.arg(acquiredDay >= 1, "days start at 1");
        List<String> sorted = new ArrayList<>(cluesSeen);
        Collections.sort(sorted);
        this.id = id;
        this.itemDefId = itemDefId;
        this.condition = condition;
        this.fake = fake;
        this.cluesSeen = Collections.unmodifiableList(sorted);
        this.paid = paid;
        this.acquiredDay = acquiredDay;
        this.displaySlot = displaySlot;
        this.reservedByVisit = reservedByVisit;
    }

    /** What a seller brought, now the player's, with its own new id: fake or not, and its clues, carry over. */
    public static OwnedItem bought(long id, OfferedItem item, long paid, int day) {
        return new OwnedItem(id, item.itemDefId(), item.condition(), item.fake(), item.cluesSeen(), paid, day, null,
                null);
    }

    public long id() {
        return id;
    }

    public String itemDefId() {
        return itemDefId;
    }

    public int condition() {
        return condition;
    }

    public boolean fake() {
        return fake;
    }

    public List<String> cluesSeen() {
        return cluesSeen;
    }

    /** The cost basis: a sale's profit is its price less this. */
    public long paid() {
        return paid;
    }

    public int acquiredDay() {
        return acquiredDay;
    }

    /** The stall's slot, from 0, or null: in the godown only. */
    public Integer displaySlot() {
        return displaySlot;
    }

    /** Onto the display, into this slot, or off it with null: only {@link Display} and the load's repairs move it. */
    void place(Integer slot) {
        Check.arg(slot == null || slot >= 0, "display slots count from 0, not " + slot);
        displaySlot = slot;
    }

    /** The visit of the buyer haggling for it, or null. */
    public Long reservedByVisit() {
        return reservedByVisit;
    }

    public boolean reserved() {
        return reservedByVisit != null;
    }

    void reserve(long visitId) {
        Check.state(reservedByVisit == null, "item " + id + " is already reserved, by visit " + reservedByVisit);
        reservedByVisit = visitId;
    }

    void release() {
        Check.state(reservedByVisit != null, "item " + id + " isn't reserved, so there's nothing to release");
        reservedByVisit = null;
    }
}
