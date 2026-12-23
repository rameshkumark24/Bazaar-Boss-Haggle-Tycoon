package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The welcome-back lot, waiting to be taken (PRD F6 AC6, DR28): its items and price, fixed when the player comes back.
 * It opens by itself once; after "Not now" it waits at the stall, for as long as the player likes.
 */
public final class StarterLot {

    private final List<OfferedItem> items;
    private final long price;
    private boolean seen;

    /** @param seen whether the player has seen the offer, and put it off */
    public StarterLot(List<OfferedItem> items, long price, boolean seen) {
        Check.arg(!items.isEmpty(), "a starter lot has something in it");
        Check.arg(price >= 1, "a starter lot is cheap, not free: ₹" + price);
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.price = price;
        this.seen = seen;
    }

    public List<OfferedItem> items() {
        return items;
    }

    public long price() {
        return price;
    }

    public boolean seen() {
        return seen;
    }

    /** "Not now": the offer stays, and never opens by itself again. */
    public void putOff() {
        seen = true;
    }
}
