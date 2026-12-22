package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The finished day's accounts (PRD F10; TRD §4.5): a copy of its deals, and what the buyers who found out a fake
 * cost the player's name. It's there from the day's end until the next morning, so a restart comes back to it
 * (APP-FLOW §1.3). Everything it says is worked out from these, never stored (TRD §4.7).
 */
public final class Kanakku {

    private final List<DealRecord> deals;
    private final int foundOutChange;
    private boolean open;

    /**
     * @param foundOutChange the reputation change that applied as buyers found out fakes (DR22), 0 or below
     * @param open whether the player still has it on screen
     */
    public Kanakku(List<DealRecord> deals, int foundOutChange, boolean open) {
        Check.arg(foundOutChange <= 0, "a fake found out never raises reputation, not by " + foundOutChange);
        this.deals = Collections.unmodifiableList(new ArrayList<>(deals));
        this.foundOutChange = foundOutChange;
        this.open = open;
    }

    /** The day's deals, in the order they were made. */
    public List<DealRecord> deals() {
        return deals;
    }

    public int foundOutChange() {
        return foundOutChange;
    }

    public boolean isOpen() {
        return open;
    }

    /** The player is done with it: the stall's evening comes next (PRD §7.7). */
    public void close() {
        open = false;
    }

    /**
     * The day's best deal (F10 AC1): the sale with the highest profit, the earlier one on a tie (TRD §4.9), or null
     * when no sale made one. A loss is never the day's best: the kanakku opens on a high, or says so plainly (DR29).
     */
    public DealRecord best() {
        DealRecord best = null;
        for (DealRecord deal : deals) {
            if (deal.profit() != null && deal.profit() > 0 && (best == null || deal.profit() > best.profit())) {
                best = deal;
            }
        }
        return best;
    }

    /** The day's profit, ₹: its sales', gains and losses. What was bought isn't a loss: it can still sell. */
    public long profit() {
        long profit = 0;
        for (DealRecord deal : deals) {
            if (deal.profit() != null) {
                profit = Money.add(profit, deal.profit());
            }
        }
        return profit;
    }

    /** Whether any sale was made at a loss: its Lesson is shown (F10 AC2). */
    public boolean hasLoss() {
        for (DealRecord deal : deals) {
            if (deal.profit() != null && deal.profit() < 0) {
                return true;
            }
        }
        return false;
    }

    /** Whether a buyer found out a fake the player hadn't (Q5): its Lesson is shown. */
    public boolean hasFoundOut() {
        for (DealRecord deal : deals) {
            if (deal.unknownFake()) {
                return true;
            }
        }
        return false;
    }
}
