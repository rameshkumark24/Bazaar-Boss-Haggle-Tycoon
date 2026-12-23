package io.github.rameshkumark24.bazaarboss.logic.records;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * A regular's last deal with the player (TRD §4.5; PRD F3 AC2): what it was, at what price, which way it went, and
 * whether the player sold them a fake. It's what they paid or got themselves, never what the player paid (PRD §7.2).
 */
public final class RegularMemory {

    private final String itemDefId;
    private final long price;
    private final boolean theyBought;
    private final boolean soldFake;
    private final int day;

    /**
     * @param theyBought whether they bought it from the player; otherwise they sold it to them
     * @param soldFake whether it was a fake, sold to them for more than its scrap value
     * @param day the in-game day of the deal
     */
    public RegularMemory(String itemDefId, long price, boolean theyBought, boolean soldFake, int day) {
        Check.arg(price >= 1, "a deal's price is at least ₹1");
        Check.arg(theyBought || !soldFake, "only what the player sold them can be a fake sold to them");
        Check.arg(day >= 1, "in-game days count from 1");
        this.itemDefId = itemDefId;
        this.price = price;
        this.theyBought = theyBought;
        this.soldFake = soldFake;
        this.day = day;
    }

    public String itemDefId() {
        return itemDefId;
    }

    public long price() {
        return price;
    }

    public boolean theyBought() {
        return theyBought;
    }

    public boolean soldFake() {
        return soldFake;
    }

    public int day() {
        return day;
    }
}
