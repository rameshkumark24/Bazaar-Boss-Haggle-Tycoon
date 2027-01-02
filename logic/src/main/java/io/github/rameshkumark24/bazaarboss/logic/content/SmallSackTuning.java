package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The small sack (PRD F5; Phase 30j), all [A]: when a morning's lot would open too dear for the player's cash, a
 * smaller one of everyday things comes instead, and the rival dealers care less for it. Without it, a new player who
 * takes the prices offered couldn't make the first bid on one morning in three by day 2, and two in three by day 8.
 */
public final class SmallSackTuning {

    private final int openingOfCashBp;
    private final int kinds;
    private final long worthBelow;
    private final int rivalsBp;

    /**
     * @param openingOfCashBp a lot that would open above this share of the player's cash is too dear
     * @param kinds how many of the cheapest kinds of item a small sack is filled from
     * @param worthBelow a lot the peek shows to be worth less than this interests the rivals less, ₹
     * @param rivalsBp what they then think it's worth, as a share of what they otherwise would
     */
    public SmallSackTuning(int openingOfCashBp, int kinds, long worthBelow, int rivalsBp) {
        Check.arg(openingOfCashBp >= 1 && openingOfCashBp <= Bp.WHOLE, "too dear is a share of the cash, 1–10,000 bp");
        Check.arg(kinds >= 1, "a small sack holds at least one kind of item");
        Check.arg(worthBelow >= 0, "a worth is ₹0 or more");
        Check.arg(rivalsBp >= 1 && rivalsBp <= Bp.WHOLE, "the rivals' share is 1–10,000 bp");
        this.openingOfCashBp = openingOfCashBp;
        this.kinds = kinds;
        this.worthBelow = worthBelow;
        this.rivalsBp = rivalsBp;
    }

    public int openingOfCashBp() {
        return openingOfCashBp;
    }

    public int kinds() {
        return kinds;
    }

    public long worthBelow() {
        return worthBelow;
    }

    public int rivalsBp() {
        return rivalsBp;
    }
}
