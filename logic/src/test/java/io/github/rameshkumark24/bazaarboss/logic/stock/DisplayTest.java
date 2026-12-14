package io.github.rameshkumark24.bazaarboss.logic.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

/** The stall's display (PRD F6 AC2, AC8): slots from 0, new stock fills the first empty one, buyers see what's on it. */
class DisplayTest {

    private final Godown godown = Godown.empty();
    private final Display display = new Display(godown, 4);

    private OwnedItem arrive(long id) {
        OwnedItem item = new OwnedItem(id, "brass_lamp", 3, false, Collections.<String>emptyList(), 400, 1, null,
                null);
        godown.add(item);
        display.autoDisplay(id);
        return item;
    }

    @Test
    void newStock_fillsTheFirstEmptySlot_untilTheDisplayIsFull() {
        for (long id = 1; id <= 5; id++) {
            arrive(id);
        }
        assertEquals(Arrays.asList(0, 1, 2, 3), Arrays.asList(godown.item(1).displaySlot(),
                godown.item(2).displaySlot(), godown.item(3).displaySlot(), godown.item(4).displaySlot()));
        assertNull(godown.item(5).displaySlot(), "a full display: the fifth waits in the godown");
        assertEquals(-1, display.firstEmpty());
    }

    @Test
    void aSoldItemsSlot_isTheNextArrivalsOwn() {
        arrive(1);
        arrive(2);
        godown.reserve(1, 50);
        godown.removeSold(1, 50);
        assertEquals(0, display.firstEmpty());
        assertEquals(Integer.valueOf(0), arrive(3).displaySlot());
    }

    @Test
    void puttingOn_takesOnlyAnEmptySlotTheStallHas() {
        arrive(1);
        OwnedItem kept = new OwnedItem(2, "copper_pot", 2, false, Collections.<String>emptyList(), 300, 1, null, null);
        godown.add(kept);
        assertEquals(Rejected.NOT_AVAILABLE, display.putOn(2, 0), "slot 0 holds item 1");
        assertEquals(Rejected.NOT_AVAILABLE, display.putOn(2, 4), "the stall has slots 0 to 3");
        assertEquals(Rejected.NOT_AVAILABLE, display.putOn(2, -1));
        assertEquals(Rejected.NOT_AVAILABLE, display.putOn(99, 1), "no such item");
        assertNull(display.putOn(2, 3));
        assertEquals(Integer.valueOf(3), kept.displaySlot());
        assertNull(display.putOn(2, 1), "rearranging: a displayed item moves to another empty slot");
        assertEquals(Integer.valueOf(1), kept.displaySlot());
    }

    @Test
    void takingOff_putsItBackInTheGodown() {
        OwnedItem item = arrive(1);
        assertNull(display.takeOff(1));
        assertNull(item.displaySlot());
        assertEquals(Rejected.NOT_AVAILABLE, display.takeOff(1), "it's off already");
        assertEquals(Rejected.NOT_AVAILABLE, display.takeOff(99));
    }

    @Test
    void anItemABuyerWants_staysWhereItIs() {
        arrive(1);
        godown.reserve(1, 50);
        assertEquals(Rejected.NOT_AVAILABLE, display.takeOff(1));
        assertEquals(Rejected.NOT_AVAILABLE, display.putOn(1, 2));
        assertEquals(Integer.valueOf(0), godown.item(1).displaySlot());
    }

    @Test
    void buyers_askOnlyForWhatsOnDisplay_andNotSpokenFor_inSlotOrder() {
        arrive(1);
        arrive(2);
        arrive(3);
        display.takeOff(1);
        display.putOn(1, 3);
        OwnedItem inTheGodown = new OwnedItem(4, "copper_pot", 2, false, Collections.<String>emptyList(), 300, 1,
                null, null);
        godown.add(inTheGodown);
        godown.reserve(2, 50);
        assertEquals(Arrays.asList(godown.item(3), godown.item(1)), display.forBuyers(),
                "item 3 in slot 2, item 1 in slot 3; item 2 is spoken for, item 4 isn't on display");
    }
}
