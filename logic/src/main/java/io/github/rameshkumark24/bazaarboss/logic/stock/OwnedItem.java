package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * An item the player holds (TRD §4.5). Whether it's fake was fixed when it was made (DR20). While a buyer
 * haggles for it, it's reserved by their visit, so it can't be sold twice (PRD §7.10).
 */
public final class OwnedItem {

    private final long id;
    private final String itemDefId;
    private final int condition;
    private final String giveawayClueId;
    private final List<String> cluesSeen;
    private final long paid;
    private final int acquiredDay;
    private Integer displaySlot;
    private Long reservedByVisit;

    /**
     * @param giveawayClueId the clue that gives a fake away, or null: it's genuine (DR20, DR21)
     * @param paid what the player paid: 0 for a gift
     * @param displaySlot the stall's slot, from 0, or null: in the godown only
     * @param reservedByVisit the visit of the buyer haggling for it, or null
     */
    public OwnedItem(long id, String itemDefId, int condition, String giveawayClueId, List<String> cluesSeen, long paid,
            int acquiredDay, Integer displaySlot, Long reservedByVisit) {
        Check.arg(id >= 1, "ids come from the save's counter, from 1");
        Check.arg(condition >= 1 && condition <= 5, "condition runs 1–5, not " + condition);
        Check.arg(paid >= 0, "an item is paid for with ₹0 or more, not " + paid);
        Check.arg(acquiredDay >= 1, "days start at 1");
        Check.arg(new HashSet<>(cluesSeen).size() == cluesSeen.size(), "each clue is seen once: " + cluesSeen);
        this.id = id;
        this.itemDefId = itemDefId;
        this.condition = condition;
        this.giveawayClueId = giveawayClueId;
        this.cluesSeen = new ArrayList<>(cluesSeen);
        Collections.sort(this.cluesSeen);
        this.paid = paid;
        this.acquiredDay = acquiredDay;
        this.displaySlot = displaySlot;
        this.reservedByVisit = reservedByVisit;
    }

    /** What a seller brought, now the player's, with its own new id: fake or not, and its clues, carry over. */
    public static OwnedItem bought(long id, OfferedItem item, long paid, int day) {
        return new OwnedItem(id, item.itemDefId(), item.condition(), item.giveawayClueId(), item.cluesSeen(), paid, day,
                null, null);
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
        return giveawayClueId != null;
    }

    /** The clue that gives this fake away, or null: it's genuine. */
    public String giveawayClueId() {
        return giveawayClueId;
    }

    /** The clues inspected so far, sorted (TRD §4.5). */
    public List<String> cluesSeen() {
        return Collections.unmodifiableList(cluesSeen);
    }

    /** Whether the player has seen the clue that proves it fake (PRD F4; DR22). */
    public boolean knownFake() {
        return giveawayClueId != null && cluesSeen.contains(giveawayClueId);
    }

    /** One more clue inspected: only {@link Clues} adds them. */
    void see(String clueId) {
        Check.state(!cluesSeen.contains(clueId), "the clue " + clueId + " is already seen");
        cluesSeen.add(clueId);
        Collections.sort(cluesSeen);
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
