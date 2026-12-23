package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The next-goal bar's numbers (PRD F7). Until the tiers arrive with their own targets (Phase 19), the one
 * goal is the shop.
 */
public final class GoalTuning {

    private final long shopTarget;
    private final int giftHeadStartBp;

    /**
     * @param shopTarget the profit since the last tier that fills the bar to the shop, ₹
     * @param giftHeadStartBp Periyappa's gift: how full the first bar starts (F7)
     */
    public GoalTuning(long shopTarget, int giftHeadStartBp) {
        Check.arg(shopTarget >= 1, "the shop's target is at least ₹1");
        Check.arg(giftHeadStartBp >= 0 && giftHeadStartBp < 10_000,
                "Periyappa's gift fills 0–9,999 bp of the first bar: never all of it");
        this.shopTarget = shopTarget;
        this.giftHeadStartBp = giftHeadStartBp;
    }

    public long shopTarget() {
        return shopTarget;
    }

    public int giftHeadStartBp() {
        return giftHeadStartBp;
    }

    @Override
    public String toString() {
        return "goal{shop " + shopTarget + ", gift " + giftHeadStartBp + "}";
    }
}
