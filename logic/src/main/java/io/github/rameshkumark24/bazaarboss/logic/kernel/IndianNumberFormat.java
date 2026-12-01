package io.github.rameshkumark24.bazaarboss.logic.kernel;

/**
 * Every number on screen goes through here (F13; DESIGN §2.2): Indian grouping (₹1,25,000), the lakh and
 * crore short forms (₹2.5L, ₹1.2Cr), and a true minus sign (−₹350). Digits are ASCII whatever the phone's
 * language: a Marathi or Urdu phone would otherwise get digits the font can't draw (DV-1). No
 * {@code String.format}, no {@code NumberFormat}.
 */
public final class IndianNumberFormat {

    /** U+2212, the true minus sign (DESIGN §6). */
    public static final String MINUS = "−";
    /** U+20B9, the rupee sign. */
    public static final String RUPEE = "₹";

    private static final long LAKH = 100_000L;
    private static final long CRORE = 10_000_000L;

    private IndianNumberFormat() {
    }

    /** 125000 → "1,25,000"; −350 → "−350". */
    public static String grouped(long value) {
        return (value < 0 ? MINUS : "") + group(digits(value));
    }

    /** 125000 → "₹1,25,000"; −350 → "−₹350". */
    public static String rupees(long amount) {
        return (amount < 0 ? MINUS : "") + RUPEE + group(digits(amount));
    }

    /**
     * Where space is short (F13 AC2): 250000 → "₹2.5L", 12000000 → "₹1.2Cr". Below a lakh it's
     * {@link #rupees}. One decimal, rounded half-up, dropped when it's zero, and the unit moves up when the
     * rounding reaches it: 99,99,999 is "₹1Cr", not "₹100L" (DC-1).
     */
    public static String rupeesShort(long amount) {
        String sign = amount < 0 ? MINUS : "";
        long wholeLakhs = Math.abs(amount / LAKH);
        if (wholeLakhs == 0) {
            return rupees(amount);
        }
        if (wholeLakhs < 100) {
            String lakhs = shortForm(wholeLakhs, Math.abs(amount % LAKH), LAKH);
            if (!lakhs.startsWith("100")) {
                return sign + RUPEE + lakhs + "L";
            }
        }
        return sign + RUPEE + shortForm(Math.abs(amount / CRORE), Math.abs(amount % CRORE), CRORE) + "Cr";
    }

    /** "whole.tenth", with the tenth rounded half-up from the remainder, and dropped when it's zero. */
    private static String shortForm(long whole, long remainder, long unit) {
        long tenths = remainder * 10 / unit;
        if ((remainder * 10 % unit) * 2 >= unit) {
            tenths++;
        }
        if (tenths == 10) {
            whole++;
            tenths = 0;
        }
        return group(Long.toString(whole)) + (tenths == 0 ? "" : "." + tenths);
    }

    /** The digits of a value without its sign. Long.MIN_VALUE has no positive twin, so this never negates. */
    private static String digits(long value) {
        String text = Long.toString(value);
        return value < 0 ? text.substring(1) : text;
    }

    /** "125000" → "1,25,000": the last three digits, then pairs. */
    private static String group(String digits) {
        int length = digits.length();
        if (length <= 3) {
            return digits;
        }
        StringBuilder out = new StringBuilder(length + length / 2);
        String head = digits.substring(0, length - 3);
        int first = head.length() % 2 == 0 ? 2 : 1;
        out.append(head, 0, first);
        for (int i = first; i < head.length(); i += 2) {
            out.append(',').append(head, i, i + 2);
        }
        return out.append(',').append(digits, length - 3, length).toString();
    }
}
