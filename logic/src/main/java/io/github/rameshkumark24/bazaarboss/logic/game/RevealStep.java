package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * What the Reveal and Sort screens show now (PRD F5; LLD §3.1; Phase 18): the won lot's items out so far, in the
 * order they came, and how many the lot has. With every item out it's the Sort list. It carries the turn it answers,
 * which the screen sends with its next command (IN-1), and the player's cash for the top bar.
 */
public final class RevealStep {

    private final TurnRef turn;
    private final long cash;
    private final int lotSize;
    private final List<OwnedItemView> items;

    RevealStep(TurnRef turn, long cash, int lotSize, List<OwnedItemView> items) {
        Check.arg(items.size() <= lotSize, "no more comes out than the lot holds");
        this.turn = turn;
        this.cash = cash;
        this.lotSize = lotSize;
        this.items = Collections.unmodifiableList(items);
    }

    public TurnRef turn() {
        return turn;
    }

    public long cash() {
        return cash;
    }

    /** How many items the lot has, in the bag and out of it. */
    public int lotSize() {
        return lotSize;
    }

    /** The items out so far, in the order they came. */
    public List<OwnedItemView> items() {
        return items;
    }

    /** How many are still in the bag. */
    public int left() {
        return lotSize - items.size();
    }

    /** What the scrap dealer gives for these of the lot's items: what Sort's card says before it asks (F5 AC6). */
    public long scrapValueOf(Collection<Long> itemIds) {
        long total = 0;
        for (OwnedItemView item : items) {
            if (itemIds.contains(item.id())) {
                total = Money.add(total, item.scrapValue());
            }
        }
        return total;
    }

    /** Whether the bag is empty: time to sort. */
    public boolean allOut() {
        return left() == 0;
    }
}
