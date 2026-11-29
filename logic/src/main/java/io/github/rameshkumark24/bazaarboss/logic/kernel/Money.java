package io.github.rameshkumark24.bazaarboss.logic.kernel;

/**
 * Money is a {@code long} of whole rupees: ₹1 is 1, with no paise anywhere (TRD §4.2). Arithmetic is exact,
 * so an overflow is a loud bug instead of a wrong price.
 */
public final class Money {

    private Money() {
    }

    public static long add(long a, long b) {
        return Math.addExact(a, b);
    }

    public static long subtract(long a, long b) {
        return Math.subtractExact(a, b);
    }

    /**
     * {@code amount × bp ÷ 10,000}, rounded half-up: a tie moves away from zero, so a loss rounds exactly like
     * the same gain. 90% of ₹5 is ₹4.50, which rounds to ₹5; 10% of −₹5 rounds to −₹1, as 10% of ₹5 does to ₹1.
     */
    public static long applyBp(long amount, int bp) {
        long product = Math.multiplyExact(amount, (long) bp);
        long quotient = product / Bp.WHOLE;
        long remainder = product % Bp.WHOLE;
        if (Math.abs(remainder) * 2 >= Bp.WHOLE) {
            quotient += Long.signum(product);
        }
        return quotient;
    }
}
