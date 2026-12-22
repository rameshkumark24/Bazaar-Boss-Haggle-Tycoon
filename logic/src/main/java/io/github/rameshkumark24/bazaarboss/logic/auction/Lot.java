package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.stock.OfferedItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A kabadi lot (PRD F5): the items in the bag, and which of them the peek shows. Fixed when it's made, before the
 * peek, and never changed after: not by the bids, and not by how well the player is doing (DR15).
 */
public final class Lot {

    private final List<OfferedItem> items;
    private final List<Integer> peekIndices;

    /** @param peekIndices the items the peek shows, by index: sorted, some of the lot but never all of it */
    public Lot(List<OfferedItem> items, List<Integer> peekIndices) {
        Check.arg(items.size() >= 2, "a lot holds at least two items");
        Check.arg(!peekIndices.isEmpty() && peekIndices.size() < items.size(),
                "the peek shows some of the lot, never all of it");
        for (int i = 0; i < peekIndices.size(); i++) {
            int index = peekIndices.get(i);
            Check.arg(index >= 0 && index < items.size(), "a peeked item is one of the lot's: " + index);
            Check.arg(i == 0 || index > peekIndices.get(i - 1), "the peek's indices are sorted, each once");
        }
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.peekIndices = Collections.unmodifiableList(new ArrayList<>(peekIndices));
    }

    public List<OfferedItem> items() {
        return items;
    }

    public int size() {
        return items.size();
    }

    /** The items the peek shows, by index, sorted. */
    public List<Integer> peekIndices() {
        return peekIndices;
    }

    /** The items the peek shows, in the lot's order: all a rival ever sees of it (DR16). */
    public List<OfferedItem> peeked() {
        List<OfferedItem> shown = new ArrayList<>();
        for (int index : peekIndices) {
            shown.add(items.get(index));
        }
        return shown;
    }
}
