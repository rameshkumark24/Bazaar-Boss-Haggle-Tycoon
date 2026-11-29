package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/** One offer in a haggle, with the line that explains it (TRD §4.5; F2 AC2; DR10). */
public final class Offer {

    private final Party by;
    private final long price;
    private final int moodAfter;
    private final String reasonId;

    public Offer(Party by, long price, int moodAfter, String reasonId) {
        Check.arg(by != null, "an offer is someone's");
        Check.arg(price >= 1, "an offer is at least ₹1, not " + price);
        Check.arg(reasonId != null && !reasonId.isEmpty(), "every round explains itself (DR10)");
        this.by = by;
        this.price = price;
        this.moodAfter = moodAfter;
        this.reasonId = reasonId;
    }

    public Party by() {
        return by;
    }

    public long price() {
        return price;
    }

    public int moodAfter() {
        return moodAfter;
    }

    public String reasonId() {
        return reasonId;
    }
}
