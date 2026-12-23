package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;

/**
 * The numbers behind the reasons to come back (PRD F6 AC4, AC6, F3 AC2; TRD's tuning table; Phase 20a). Beside
 * {@link Tuning} rather than inside it, which is long enough.
 */
public final class ComeBackTuning {

    private final int welcomeGapDays;
    private final int starterItems;
    private final int starterPriceBp;
    private final int visitorOffBp;
    private final int regularEveryDays;

    /**
     * @param welcomeGapDays how many calendar days away bring the welcome-back lot (DR28, Q9)
     * @param starterItems how many items it holds
     * @param starterPriceBp its price, as a share of what they're worth
     * @param visitorOffBp how much less a special visitor would take, as a share of the item's worth (DR26)
     * @param regularEveryDays a regular comes once in this many in-game days (F3)
     */
    public ComeBackTuning(int welcomeGapDays, int starterItems, int starterPriceBp, int visitorOffBp,
            int regularEveryDays) {
        Check.arg(welcomeGapDays >= 2, "coming back the next day is no gap: 2 days or more, not " + welcomeGapDays);
        Check.arg(starterItems >= 1 && starterItems <= 10, "a starter lot holds 1–10 items, not " + starterItems);
        Check.arg(starterPriceBp >= 1 && starterPriceBp < 10_000, "a cheap lot costs less than its items are worth");
        Check.arg(visitorOffBp >= 0 && visitorOffBp <= 5_000, "a special visitor takes 0–5,000 bp less");
        Check.arg(regularEveryDays >= 1, "a regular comes at least now and then");
        this.welcomeGapDays = welcomeGapDays;
        this.starterItems = starterItems;
        this.starterPriceBp = starterPriceBp;
        this.visitorOffBp = visitorOffBp;
        this.regularEveryDays = regularEveryDays;
    }

    public int welcomeGapDays() {
        return welcomeGapDays;
    }

    public int starterItems() {
        return starterItems;
    }

    public int starterPriceBp() {
        return starterPriceBp;
    }

    public int visitorOffBp() {
        return visitorOffBp;
    }

    public int regularEveryDays() {
        return regularEveryDays;
    }

    @Override
    public String toString() {
        return "come back {gap " + welcomeGapDays + " days, starter lot of " + starterItems + " at " + starterPriceBp
                + ", visitor off " + visitorOffBp + ", regulars every " + regularEveryDays + " days}";
    }
}
