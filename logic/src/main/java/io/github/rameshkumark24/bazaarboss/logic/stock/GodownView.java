package io.github.rameshkumark24.bazaarboss.logic.stock;

import io.github.rameshkumark24.bazaarboss.logic.content.CategoryDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The godown's list (PRD F9; Phase 18): everything the player holds, through a category filter and in an order, with
 * the counts its header shows. An empty godown is empty whatever the filter: "empty" wins over "filtered" (EF-2).
 */
public final class GodownView {

    /** How the list is ordered (F9 AC1). Items that tie go newest first, by id, so they always tie the same way. */
    public enum Order {
        NEWEST,
        /** What the player paid, the most first. */
        PAID,
        /** The best condition first. */
        CONDITION
    }

    /** One of the filter's choices: a category of the content's, held or not. */
    public static final class Category {
        private final String id;
        private final String nameLineId;
        private final int held;

        Category(String id, String nameLineId, int held) {
            this.id = id;
            this.nameLineId = nameLineId;
            this.held = held;
        }

        public String id() {
            return id;
        }

        public String nameLineId() {
            return nameLineId;
        }

        /** How many of the player's items are in it. */
        public int held() {
            return held;
        }
    }

    private final List<OwnedItemView> items;
    private final List<Category> categories;
    private final Category filter;
    private final Order order;
    private final int held;
    private final int limit;
    private final boolean full;
    private final int found;
    private final int foundOf;

    private GodownView(List<OwnedItemView> items, List<Category> categories, Category filter, Order order, int held,
            int limit, boolean full, int found, int foundOf) {
        this.items = Collections.unmodifiableList(items);
        this.categories = Collections.unmodifiableList(categories);
        this.filter = filter;
        this.order = order;
        this.held = held;
        this.limit = limit;
        this.full = full;
        this.found = found;
        this.foundOf = foundOf;
    }

    /**
     * O(n log n) for n items, at most a little over 60 (§7.6), and only when the screen opens or something on it
     * changes (LLD §6 row 6).
     *
     * @param categoryId the only category to show, or null for every one
     * @param found how many kinds the player has found (F4 AC4)
     */
    public static GodownView of(Godown godown, ContentPack pack, String categoryId, Order order, int found) {
        List<OwnedItemView> shown = new ArrayList<>();
        List<OwnedItem> all = godown.items();
        for (OwnedItem item : all) {
            OwnedItemView view = OwnedItemView.of(pack.item(item.itemDefId()), item);
            if (categoryId == null || view.categoryId().equals(categoryId)) {
                shown.add(view);
            }
        }
        Collections.sort(shown, by(order));
        List<Category> categories = new ArrayList<>();
        Category filter = null;
        for (CategoryDef def : pack.categories()) {
            int held = 0;
            for (OwnedItem item : all) {
                if (pack.item(item.itemDefId()).categoryId().equals(def.id())) {
                    held++;
                }
            }
            Category category = new Category(def.id(), def.nameLineId(), held);
            categories.add(category);
            if (def.id().equals(categoryId)) {
                filter = category;
            }
        }
        return new GodownView(shown, categories, filter, order, all.size(), pack.tuning().godownLimit(),
                pack.tuning().godownFull(all.size()), found, pack.items().size());
    }

    private static Comparator<OwnedItemView> by(Order order) {
        return (a, b) -> {
            int first = order == Order.PAID ? Long.compare(b.paid(), a.paid())
                    : order == Order.CONDITION ? Integer.compare(b.condition(), a.condition()) : 0;
            return first != 0 ? first : Long.compare(b.id(), a.id());
        };
    }

    /** The items the filter lets through, in order. */
    public List<OwnedItemView> items() {
        return items;
    }

    /** Every category, in the content's order: the filter's choices. */
    public List<Category> categories() {
        return categories;
    }

    /** The category showing, or null: all of them. */
    public Category filter() {
        return filter;
    }

    public Order order() {
        return order;
    }

    /** How many items the player holds, whatever the filter shows. */
    public int held() {
        return held;
    }

    /** How many the godown takes before it's full (§7.6): a won lot may push past it. */
    public int limit() {
        return limit;
    }

    /** Whether it's at its limit or past it: no bid and no purchase until there's room (HE-8). */
    public boolean full() {
        return full;
    }

    /** How many kinds of item the player has found: the X of "Found X of 40" (F4 AC4). */
    public int found() {
        return found;
    }

    /** How many kinds there are: the 40. */
    public int foundOf() {
        return foundOf;
    }

    /** Nothing in the godown at all: the first empty state (F9 AC2), even with a filter on (EF-2). */
    public boolean empty() {
        return held == 0;
    }

    /** Something in the godown, and the filter hides all of it: the second empty state (F9 AC3). */
    public boolean filteredToNothing() {
        return held > 0 && items.isEmpty();
    }
}
