package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.core.ui.OfferSlider;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/** A deal that turns at one price, for a test of the slider alone: under it gains when buying, over it when selling. */
public class PlainDeal implements OfferSlider.Deal {

    private final boolean buying;
    private final long even;

    public PlainDeal(boolean buying, long even) {
        this.buying = buying;
        this.even = even;
    }

    @Override
    public long evenPrice() {
        return even;
    }

    @Override
    public long gain(long offer) {
        return buying ? even - offer : offer - even;
    }

    @Override
    public String words(long gain) {
        return gain == 0 ? "Even" : IndianNumberFormat.rupees(Math.abs(gain)) + (gain > 0 ? " won" : " lost");
    }
}
