package io.github.rameshkumark24.bazaarboss.logic.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The godown's filter, orders and two empty states (PRD F9 AC1–AC3; EF-2; TRD §4.9). */
class GodownViewTest {

    private static final ContentPack PACK = Packs.slice();

    private final Godown godown = new Godown(Arrays.asList(
            item(4, "brass_lamp", 3, 500), item(7, "silk_saree", 5, 1_200), item(9, "brass_kettle", 3, 500),
            item(12, "spinning_top", 1, 90), item(15, "brass_tray", 4, 1_200)));

    @Test
    void newestFirst_isByArrival() {
        assertEquals(Arrays.asList(15L, 12L, 9L, 7L, 4L), ids(view(null, GodownView.Order.NEWEST)));
    }

    /** Ties go newest first, by id, on every phone and every run (TRD §4.9). */
    @Test
    void byPricePaid_andByCondition_tiesGoNewestFirst() {
        assertEquals(Arrays.asList(15L, 7L, 9L, 4L, 12L), ids(view(null, GodownView.Order.PAID)));
        assertEquals(Arrays.asList(7L, 15L, 9L, 4L, 12L), ids(view(null, GodownView.Order.CONDITION)));
    }

    @Test
    void aFilter_showsItsCategoryOnly_andTheCountsStayTheWholeGodowns() {
        GodownView brass = view("brass", GodownView.Order.PAID);
        assertEquals(Arrays.asList(15L, 9L, 4L), ids(brass));
        assertEquals("brass", brass.filter().id());
        assertEquals(5, brass.held());
        for (GodownView.Category category : brass.categories()) {
            int held = category.id().equals("brass") ? 3 : category.id().equals("cloth") || category.id().equals("toys")
                    ? 1 : 0;
            assertEquals(held, category.held(), category.id());
        }
        assertNull(view(null, GodownView.Order.PAID).filter());
    }

    /** F9 AC3: something's there, and the filter hides it. */
    @Test
    void aFilterThatHidesEverything_isntAnEmptyGodown() {
        GodownView kitchen = view("kitchen", GodownView.Order.NEWEST);
        assertTrue(kitchen.filteredToNothing());
        assertFalse(kitchen.empty());
    }

    /** EF-2: with nothing in the godown, "empty" wins, whatever the filter. */
    @Test
    void anEmptyGodown_isEmpty_evenWithAFilterOn() {
        GodownView empty = GodownView.of(Godown.empty(), PACK, "kitchen", GodownView.Order.NEWEST, 3);
        assertTrue(empty.empty());
        assertFalse(empty.filteredToNothing());
    }

    /** HE-8: full from its limit on, and a filter doesn't make room. */
    @Test
    void itsFull_atTheLimit_andPastIt_whateverTheFilter() {
        int limit = PACK.tuning().godownLimit();
        assertFalse(holding(limit - 1, null).full());
        assertTrue(holding(limit, null).full());
        assertTrue(holding(limit, "kitchen").full());
        assertTrue(holding(limit + 1, null).full());
        assertEquals(limit, holding(limit, "kitchen").limit());
    }

    private static GodownView holding(int items, String categoryId) {
        List<OwnedItem> held = new ArrayList<>();
        for (int id = 1; id <= items; id++) {
            held.add(item(id, "brass_lamp", 3, 500));
        }
        return GodownView.of(new Godown(held), PACK, categoryId, GodownView.Order.NEWEST, 5);
    }

    private GodownView view(String categoryId, GodownView.Order order) {
        return GodownView.of(godown, PACK, categoryId, order, 5);
    }

    private static OwnedItem item(long id, String itemDefId, int condition, long paid) {
        return OwnedItem.bought(id, new OfferedItem(itemDefId, condition, null, Collections.<String>emptyList()), paid,
                1);
    }

    private static List<Long> ids(GodownView view) {
        List<Long> ids = new ArrayList<>();
        for (OwnedItemView item : view.items()) {
            ids.add(item.id());
        }
        return ids;
    }
}
