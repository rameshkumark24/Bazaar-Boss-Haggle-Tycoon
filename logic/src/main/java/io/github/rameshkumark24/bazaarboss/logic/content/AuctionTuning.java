package io.github.rameshkumark24.bazaarboss.logic.content;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.Arrays;

/**
 * The morning auction (PRD F5, §7.6; Phase 17), all [A] but the peek's 10 s: how long the peek and the
 * countdown run, how big a lot is and how much of it the peek shows, the bid buttons' steps, where bidding
 * opens, how far a rival's estimate strays and how much more a favourite category is worth to them, and how
 * long a rival takes to answer a bid.
 */
public final class AuctionTuning {

    private final int peekMs;
    private final int countdownMs;
    private final int lotMin;
    private final int lotMax;
    private final int peekShown;
    private final long[] bidSteps;
    private final int openingBp;
    private final int estimateErrorBp;
    private final int favouriteBp;
    private final int rivalWaitMinMs;
    private final int rivalWaitMaxMs;
    private final SmallSackTuning smallSack;

    /**
     * @param bidSteps what the bid buttons add to the price, smallest first; a rival raises by the smallest
     * @param openingBp where bidding opens: this share of the lot's worth as the peek shows it
     * @param estimateErrorBp how far either side of the peek's worth a rival's estimate is drawn
     * @param favouriteBp how much more a peeked item of a favourite category is worth to a rival
     * @param smallSack the sack that comes when the player's cash is short
     */
    public AuctionTuning(int peekMs, int countdownMs, int lotMin, int lotMax, int peekShown, long[] bidSteps,
            int openingBp, int estimateErrorBp, int favouriteBp, int rivalWaitMinMs, int rivalWaitMaxMs,
            SmallSackTuning smallSack) {
        Check.arg(peekMs >= 1_000 && countdownMs >= 1_000, "the peek and the countdown run at least a second");
        Check.arg(peekShown >= 1 && peekShown < lotMin && lotMin <= lotMax && lotMax <= 12,
                "a lot holds 2–12 items, its fewest no more than its most, and the peek shows some, never all");
        Check.arg(bidSteps.length >= 1 && bidSteps.length <= 3, "one to three bid buttons");
        for (int i = 0; i < bidSteps.length; i++) {
            Check.arg(bidSteps[i] >= 1 && (i == 0 || bidSteps[i] > bidSteps[i - 1]),
                    "the bid steps are ₹1 or more, smallest first");
        }
        Check.arg(openingBp >= 1 && openingBp <= 10_000, "bidding opens at 1–10,000 bp of the peek's worth");
        Check.arg(estimateErrorBp >= 0 && estimateErrorBp <= 5_000, "a rival's estimate strays 0–5,000 bp");
        Check.arg(favouriteBp >= 0 && favouriteBp <= 10_000, "a favourite adds 0–10,000 bp to a rival's worth");
        Check.arg(rivalWaitMinMs >= 100 && rivalWaitMinMs <= rivalWaitMaxMs && rivalWaitMaxMs < countdownMs,
                "a rival answers in 100 ms or more, its quickest no slower than its slowest, inside the countdown");
        Check.arg(smallSack != null, "the auction says what a small sack is");
        this.peekMs = peekMs;
        this.countdownMs = countdownMs;
        this.lotMin = lotMin;
        this.lotMax = lotMax;
        this.peekShown = peekShown;
        this.bidSteps = bidSteps.clone();
        this.openingBp = openingBp;
        this.estimateErrorBp = estimateErrorBp;
        this.favouriteBp = favouriteBp;
        this.rivalWaitMinMs = rivalWaitMinMs;
        this.rivalWaitMaxMs = rivalWaitMaxMs;
        this.smallSack = smallSack;
    }

    public int peekMs() {
        return peekMs;
    }

    /** The countdown, in full: it starts again at every bid (F5 AC2) and when a paused auction resumes (HE-6). */
    public int countdownMs() {
        return countdownMs;
    }

    public int lotMin() {
        return lotMin;
    }

    public int lotMax() {
        return lotMax;
    }

    public int peekShown() {
        return peekShown;
    }

    public int bidStepCount() {
        return bidSteps.length;
    }

    /** What bid button {@code i} adds to the price; {@code 0} is the smallest, a rival's raise. */
    public long bidStep(int i) {
        return bidSteps[i];
    }

    public int openingBp() {
        return openingBp;
    }

    public int estimateErrorBp() {
        return estimateErrorBp;
    }

    public int favouriteBp() {
        return favouriteBp;
    }

    public int rivalWaitMinMs() {
        return rivalWaitMinMs;
    }

    public int rivalWaitMaxMs() {
        return rivalWaitMaxMs;
    }

    public SmallSackTuning smallSack() {
        return smallSack;
    }

    @Override
    public String toString() {
        return "auction{peek " + peekMs + ", countdown " + countdownMs + ", lot " + lotMin + "–" + lotMax
                + ", shown " + peekShown + ", steps " + Arrays.toString(bidSteps) + "}";
    }
}
