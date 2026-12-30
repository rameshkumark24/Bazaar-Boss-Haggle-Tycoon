package io.github.rameshkumark24.bazaarboss.logic.kernel;

/**
 * Calendar days without {@code java.time}, which Android 7 lacks (TRD §4.2; SV-2). One fixed English format,
 * whatever the phone's language (DV-1).
 */
public final class Dates {

    public static final long MS_PER_DAY = 86_400_000L;

    /** A space no line breaks at: a date, or a time and its am or pm, wraps as one word (K22; Phase 23a). */
    private static final char JOINED = '\u00A0';
    private static final String[] MONTHS = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    };

    private Dates() {
    }

    /** The phone's calendar day at a moment, in its time zone then: days since 1 Jan 1970 (TRD §4.2). */
    public static long localEpochDay(long utcMs, int zoneOffsetMs) {
        return Math.floorDiv(Math.addExact(utcMs, zoneOffsetMs), MS_PER_DAY);
    }

    /**
     * A moment as "14 Dec 2026, 9:40 pm" on the phone's clock: the restored card's time (TRD §4.10 step 2). The
     * same fixed English in every voice and every phone language (CL-3), so no locale's month names.
     */
    public static String formatTime(long utcMs, int zoneOffsetMs) {
        long local = Math.addExact(utcMs, zoneOffsetMs);
        long minuteOfDay = Math.floorMod(local, MS_PER_DAY) / 60_000L;
        long hour = minuteOfDay / 60;
        long minute = minuteOfDay % 60;
        long hour12 = hour % 12 == 0 ? 12 : hour % 12;
        return format(Math.floorDiv(local, MS_PER_DAY)) + ", " + Long.toString(hour12) + ":"
                + (minute < 10 ? "0" : "") + Long.toString(minute) + JOINED + (hour < 12 ? "am" : "pm");
    }

    /** A day as "26 Nov 2026". */
    public static String format(long epochDay) {
        long[] date = civil(epochDay);
        return Long.toString(date[2]) + JOINED + MONTHS[(int) date[1] - 1] + JOINED + Long.toString(date[0]);
    }

    /** A day as "2026-11-26" (ISO 8601): Share my stats' dates, which sort as text (CL-3). */
    public static String formatIso(long epochDay) {
        long[] date = civil(epochDay);
        return Long.toString(date[0]) + (date[1] < 10 ? "-0" : "-") + Long.toString(date[1])
                + (date[2] < 10 ? "-0" : "-") + Long.toString(date[2]);
    }

    /** The day's year, month (1 to 12) and day of the month. */
    private static long[] civil(long epochDay) {
        // Howard Hinnant's civil_from_days, in whole numbers: days since 1 Mar 0000 split into 400-year eras.
        long z = Math.addExact(epochDay, 719_468L);
        long era = Math.floorDiv(z, 146_097L);
        long dayOfEra = z - era * 146_097L;
        long yearOfEra = (dayOfEra - dayOfEra / 1_460 + dayOfEra / 36_524 - dayOfEra / 146_096) / 365;
        long dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100);
        long monthFromMarch = (5 * dayOfYear + 2) / 153;
        long day = dayOfYear - (153 * monthFromMarch + 2) / 5 + 1;
        int month = (int) (monthFromMarch < 10 ? monthFromMarch + 3 : monthFromMarch - 9);
        long year = yearOfEra + era * 400 + (month <= 2 ? 1 : 0);
        return new long[] {year, month, day};
    }
}
