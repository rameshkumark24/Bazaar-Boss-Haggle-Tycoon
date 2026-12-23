package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The welcome-back lot, as its card shows it (PRD F6 AC6): everything in it, its price, and whether cash covers it. */
public final class StarterLotView {

    private final List<Item> items;
    private final long price;
    private final boolean affordable;
    private final boolean godownFull;
    private final boolean opensByItself;

    private StarterLotView(List<Item> items, long price, boolean affordable, boolean godownFull,
            boolean opensByItself) {
        this.items = Collections.unmodifiableList(items);
        this.price = price;
        this.affordable = affordable;
        this.godownFull = godownFull;
        this.opensByItself = opensByItself;
    }

    /** What the stall shows of the lot waiting, or null: there's none. */
    public static StarterLotView of(StarterLot lot, ContentPack pack, long cash, boolean godownFull) {
        if (lot == null) {
            return null;
        }
        List<Item> items = new ArrayList<>();
        for (OfferedItem item : lot.items()) {
            ItemDef def = pack.item(item.itemDefId());
            items.add(new Item(def.nameLineId(), def.artKit(), item.condition()));
        }
        return new StarterLotView(items, lot.price(), lot.price() <= cash, godownFull, !lot.seen());
    }

    public List<Item> items() {
        return items;
    }

    public long price() {
        return price;
    }

    /** Whether the cash covers it now (DR2). The lot waits until it does. */
    public boolean affordable() {
        return affordable;
    }

    /** Whether the godown has no room for it (HE-8). */
    public boolean godownFull() {
        return godownFull;
    }

    /** Whether the card opens by itself: once a return, until the player has answered it. */
    public boolean opensByItself() {
        return opensByItself;
    }

    /** One of its items: all genuine, so nothing here hides a fake. */
    public static final class Item {
        private final String itemLineId;
        private final String artKit;
        private final int condition;

        private Item(String itemLineId, String artKit, int condition) {
            this.itemLineId = itemLineId;
            this.artKit = artKit;
            this.condition = condition;
        }

        public String itemLineId() {
            return itemLineId;
        }

        public String artKit() {
            return artKit;
        }

        public int condition() {
            return condition;
        }
    }
}
