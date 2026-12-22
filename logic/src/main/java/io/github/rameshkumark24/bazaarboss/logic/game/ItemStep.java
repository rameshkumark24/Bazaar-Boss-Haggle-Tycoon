package io.github.rameshkumark24.bazaarboss.logic.game;

import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;

/**
 * What Inspect shows of one of the player's own items (PRD F4, F9 AC4; Phase 18), from the godown or the Sort list:
 * the item, its clues, the turn it answers (IN-1), and the player's cash for the top bar.
 */
public final class ItemStep {

    private final TurnRef turn;
    private final long cash;
    private final OwnedItemView item;
    private final InspectView inspect;
    private final long marketPrice;

    ItemStep(TurnRef turn, long cash, OwnedItemView item, InspectView inspect, long marketPrice) {
        this.turn = turn;
        this.cash = cash;
        this.item = item;
        this.inspect = inspect;
        this.marketPrice = marketPrice;
    }

    public TurnRef turn() {
        return turn;
    }

    public long cash() {
        return cash;
    }

    public OwnedItemView item() {
        return item;
    }

    public InspectView inspect() {
        return inspect;
    }

    /** What it's worth as the player knows it, as the haggle shows: a found-out fake's is its scrap value (F4). */
    public long marketPrice() {
        return marketPrice;
    }
}
