package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything the player holds (TRD §4.5; PRD F9). Items keep the order they arrived in, and are found by id in
 * O(1) (LLD §6, hot path 7). The soft limit of 60, and the screen, arrive in Phase 18.
 */
public final class Godown {

    private final Map<Long, OwnedItem> items = new LinkedHashMap<>();

    public Godown(List<OwnedItem> items) {
        for (OwnedItem item : items) {
            add(item);
        }
    }

    public static Godown empty() {
        return new Godown(Collections.<OwnedItem>emptyList());
    }

    /** In the order they arrived. */
    public List<OwnedItem> items() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** The item with this id, or null. */
    public OwnedItem find(long id) {
        return items.get(id);
    }

    public OwnedItem item(long id) {
        OwnedItem item = items.get(id);
        Check.state(item != null, "no item " + id + " in the godown");
        return item;
    }

    /** The items no buyer is haggling for, in the order they arrived: what the next buyer may want. */
    public List<OwnedItem> unreserved() {
        List<OwnedItem> free = new ArrayList<>();
        for (OwnedItem item : items.values()) {
            if (!item.reserved()) {
                free.add(item);
            }
        }
        return free;
    }

    public void add(OwnedItem item) {
        Check.arg(!items.containsKey(item.id()), "item " + item.id() + " is in the godown already");
        items.put(item.id(), item);
    }

    /** The item leaves: sold. It must be the selling visit's own reservation, so nothing is sold twice. */
    public OwnedItem removeSold(long id, long visitId) {
        OwnedItem item = item(id);
        Check.state(item.reservedByVisit() != null && item.reservedByVisit() == visitId,
                "item " + id + " is sold only to the buyer it's reserved for");
        items.remove(id);
        return item;
    }

    /** The item leaves: scrapped. Never one a buyer has asked for (HE-7). */
    OwnedItem removeScrapped(long id) {
        OwnedItem item = item(id);
        Check.state(!item.reserved(), "item " + id + " is spoken for, by visit " + item.reservedByVisit());
        items.remove(id);
        return item;
    }

    /** A buyer starts haggling for it: nobody else can buy it meanwhile. */
    public void reserve(long id, long visitId) {
        item(id).reserve(visitId);
    }

    /** The buyer left without it: it's free again. */
    public void release(long id) {
        item(id).release();
    }

    /** Back into the godown only: the load's repair for a slot the stall doesn't have, or one taken twice (SV-3). */
    public void takeOffDisplay(long id) {
        item(id).place(null);
    }
}
