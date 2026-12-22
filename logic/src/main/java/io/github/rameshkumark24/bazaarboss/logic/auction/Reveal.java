package io.github.rameshkumark24.bazaarboss.logic.auction;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A won lot coming out of the gunny bag (PRD F5 AC5; TRD §4.5; Phase 18): which of its items are out so far, by the
 * ids they took in the godown, in the lot's order. An item is the player's from the moment it's out, so a kill
 * mid-reveal loses nothing: the items out are in stock, and the rest come out on return. With every item out it's
 * the Sort list, until the player decides. What's marked to scrap there isn't kept: a restart finds every item on
 * Keep, since nothing is ever scrapped for the player (F9).
 */
public final class Reveal {

    private final long lotSeq;
    private final List<Long> itemIds;

    /** @param itemIds the items out so far, in the lot's order */
    public Reveal(long lotSeq, List<Long> itemIds) {
        Check.arg(lotSeq >= 1, "ids come from the save's counter, from 1");
        this.lotSeq = lotSeq;
        this.itemIds = new ArrayList<>(itemIds);
    }

    /** The bag, still full: the hammer has just fallen to the player. */
    public static Reveal of(Auction won) {
        Check.arg(won.status() == AuctionStatus.SOLD && won.playerLeads(), "only a lot the player won is revealed");
        return new Reveal(won.lotSeq(), Collections.<Long>emptyList());
    }

    public long lotSeq() {
        return lotSeq;
    }

    /** The items out so far, in the lot's order. */
    public List<Long> itemIds() {
        return Collections.unmodifiableList(itemIds);
    }

    public int outCount() {
        return itemIds.size();
    }

    /** Whether the bag is empty: every item of the lot is out, and it's time to sort them. */
    public boolean allOut(Lot lot) {
        return itemIds.size() == lot.size();
    }

    /** The lot's next item is out, and in the godown with this id. */
    public void out(long itemId) {
        Check.arg(!itemIds.contains(itemId), "item " + itemId + " is out already");
        itemIds.add(itemId);
    }
}
