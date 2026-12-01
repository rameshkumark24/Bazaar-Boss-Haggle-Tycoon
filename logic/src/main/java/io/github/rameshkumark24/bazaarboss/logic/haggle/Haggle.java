package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The negotiation in progress over one visit (TRD §4.5). At most one at a time. */
public final class Haggle {

    private final long visitId;
    int round;
    private final List<Offer> offers;
    private final boolean lastPriceUsed;

    public Haggle(long visitId, int round, List<Offer> offers, boolean lastPriceUsed) {
        Check.arg(round >= 0, "rounds count from 0");
        Check.arg(!offers.isEmpty() && offers.get(0).by() == Party.CUSTOMER, "a haggle opens with the customer's price");
        this.visitId = visitId;
        this.round = round;
        this.offers = new ArrayList<>(offers);
        this.lastPriceUsed = lastPriceUsed;
    }

    public long visitId() {
        return visitId;
    }

    /** Rounds played: one for each offer the player made (DR12). */
    public int round() {
        return round;
    }

    public List<Offer> offers() {
        return Collections.unmodifiableList(offers);
    }

    /** Whether "Last price?" was asked (DR13; Phase 9). */
    public boolean lastPriceUsed() {
        return lastPriceUsed;
    }

    /** The price on the table: the customer's latest. */
    public long tablePrice() {
        for (int i = offers.size() - 1; i >= 0; i--) {
            if (offers.get(i).by() == Party.CUSTOMER) {
                return offers.get(i).price();
            }
        }
        throw new IllegalStateException("a haggle opens with the customer's price");
    }

    /** The player's latest offer, or −1 before the first. */
    public long lastPlayerOffer() {
        for (int i = offers.size() - 1; i >= 0; i--) {
            if (offers.get(i).by() == Party.PLAYER) {
                return offers.get(i).price();
            }
        }
        return -1;
    }

    void add(Offer offer) {
        offers.add(offer);
    }
}
