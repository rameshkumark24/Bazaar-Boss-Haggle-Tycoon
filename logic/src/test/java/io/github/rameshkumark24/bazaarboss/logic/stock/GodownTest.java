package io.github.rameshkumark24.bazaarboss.logic.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

/** The godown (TRD §4.5): what the player holds, each item held for one buyer at most while they haggle. */
class GodownTest {

    private static OwnedItem lamp(long id) {
        return OwnedItem.bought(id, new OfferedItem("brass_lamp", 3, null, Collections.<String>emptyList()), 610, 1);
    }

    @Test
    void aBoughtItemKeepsWhatItCostAndWhatItIs() {
        OfferedItem brought = new OfferedItem("brass_lamp", 4, "brass_marks", Arrays.asList("brass_weight", "brass_marks"));
        OwnedItem item = OwnedItem.bought(7, brought, 455, 2);
        assertEquals(7, item.id());
        assertEquals("brass_lamp", item.itemDefId());
        assertEquals(4, item.condition());
        assertTrue(item.fake());
        assertEquals("brass_marks", item.giveawayClueId());
        assertTrue(item.knownFake(), "its giveaway is among the clues seen");
        assertEquals(Arrays.asList("brass_marks", "brass_weight"), item.cluesSeen());
        assertEquals(455, item.paid());
        assertEquals(2, item.acquiredDay());
        assertNull(item.displaySlot());
        assertFalse(item.reserved());
    }

    @Test
    void itemsComeOutInTheOrderTheyArrived() {
        Godown godown = Godown.empty();
        assertTrue(godown.isEmpty());
        godown.add(lamp(9));
        godown.add(lamp(3));
        assertEquals(Arrays.asList(9L, 3L), Arrays.asList(godown.items().get(0).id(), godown.items().get(1).id()));
        assertNull(godown.find(5));
        assertThrows(IllegalStateException.class, () -> godown.item(5));
        assertThrows(IllegalArgumentException.class, () -> godown.add(lamp(9)));
    }

    @Test
    void aReservedItemIsHiddenFromOtherBuyers_untilItsReleased() {
        Godown godown = new Godown(Arrays.asList(lamp(1), lamp(2)));
        godown.reserve(1, 10);
        assertEquals(Long.valueOf(10), godown.item(1).reservedByVisit());
        assertEquals(Collections.singletonList(godown.item(2)), godown.unreserved());
        assertThrows(IllegalStateException.class, () -> godown.reserve(1, 11));
        godown.release(1);
        assertEquals(2, godown.unreserved().size());
        assertThrows(IllegalStateException.class, () -> godown.release(1));
    }

    @Test
    void anItemIsSoldOnlyToTheBuyerItsReservedFor() {
        Godown godown = new Godown(Arrays.asList(lamp(1), lamp(2)));
        assertThrows(IllegalStateException.class, () -> godown.removeSold(1, 10));
        godown.reserve(1, 10);
        assertThrows(IllegalStateException.class, () -> godown.removeSold(1, 11));
        OwnedItem sold = godown.removeSold(1, 10);
        assertEquals(1, sold.id());
        assertNull(godown.find(1));
        assertSame(godown.item(2), godown.items().get(0));
    }
}
