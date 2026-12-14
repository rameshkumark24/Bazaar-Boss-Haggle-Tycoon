package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import java.util.ArrayList;
import java.util.List;

/**
 * The stall's display (PRD F6): a few slots, numbered from 0, each holding one of the player's items or nothing.
 * An item's slot lives on the item itself ({@link OwnedItem#displaySlot()}), so a sold item leaves its slot with
 * it. Buyers ask only for what's on display (F6 AC2). New stock fills the first empty slot by itself (F6 AC8).
 * Every method is O(items), and the godown holds at most a few dozen (LLD §6).
 */
public final class Display {

    private final Godown godown;
    private final int slotCount;

    public Display(Godown godown, int slotCount) {
        Check.arg(slotCount >= 1, "the stall has at least one display slot");
        this.godown = godown;
        this.slotCount = slotCount;
    }

    public int slotCount() {
        return slotCount;
    }

    /** Each slot's item, or null where it's empty: as many entries as there are slots. */
    public List<OwnedItem> slots() {
        List<OwnedItem> slots = new ArrayList<>(slotCount);
        for (int i = 0; i < slotCount; i++) {
            slots.add(null);
        }
        for (OwnedItem item : godown.items()) {
            Integer slot = item.displaySlot();
            if (slot != null) {
                slots.set(slot, item);
            }
        }
        return slots;
    }

    /** The lowest empty slot, or -1 when every slot holds something. */
    public int firstEmpty() {
        List<OwnedItem> slots = slots();
        for (int i = 0; i < slotCount; i++) {
            if (slots.get(i) == null) {
                return i;
            }
        }
        return -1;
    }

    /** New stock goes on display by itself when a slot is empty (F6 AC8); otherwise it waits in the godown. */
    public void autoDisplay(long itemId) {
        int slot = firstEmpty();
        if (slot >= 0) {
            godown.item(itemId).place(slot);
        }
    }

    /**
     * The player puts an item into an empty slot, or moves a displayed one there (F6 AC2, AC8's "rearrange").
     * Refused for an item a buyer is haggling or waiting for, since it's spoken for.
     */
    public Rejected putOn(long itemId, int slot) {
        OwnedItem item = godown.find(itemId);
        if (item == null || item.reserved() || slot < 0 || slot >= slotCount || slots().get(slot) != null) {
            return Rejected.NOT_AVAILABLE;
        }
        item.place(slot);
        return null;
    }

    /** The player takes a displayed item back into the godown (F6 AC2). Refused while a buyer wants it. */
    public Rejected takeOff(long itemId) {
        OwnedItem item = godown.find(itemId);
        if (item == null || item.reserved() || item.displaySlot() == null) {
            return Rejected.NOT_AVAILABLE;
        }
        item.place(null);
        return null;
    }

    /** What a buyer may ask for: displayed and not spoken for, in slot order (F6 AC2). */
    public List<OwnedItem> forBuyers() {
        List<OwnedItem> free = new ArrayList<>();
        for (OwnedItem item : slots()) {
            if (item != null && !item.reserved()) {
                free.add(item);
            }
        }
        return free;
    }
}
