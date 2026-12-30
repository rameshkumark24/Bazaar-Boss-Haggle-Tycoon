package io.github.rameshkumark24.bazaarboss.logic.kernel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Calendar days without java.time (TRD §4.2). The day numbers were worked out separately, in Python. */
class DatesTest {

    @ParameterizedTest(name = "day {0} is {1}")
    @CsvSource({
        "0, 1 Jan 1970",
        "-1, 31 Dec 1969",
        "20783, 26 Nov 2026",
        "19782, 29 Feb 2024",
        "11017, 1 Mar 2000",
        "-25508, 1 Mar 1900",
    })
    void aDayReadsInOneFixedEnglishFormat(long epochDay, String expected) {
        assertEquals(expected.replace(' ', '\u00A0'), Dates.format(epochDay), "one word to a line break (K22)");
    }

    /** Share my stats' dates, which sort as text (CL-3; Phase 21). */
    @ParameterizedTest(name = "day {0} is {1}")
    @CsvSource({
        "0, 1970-01-01",
        "20783, 2026-11-26",
        "19782, 2024-02-29",
        "20820, 2027-01-02",
        "11017, 2000-03-01",
    })
    void aDayReadsInIso(long epochDay, String expected) {
        assertEquals(expected, Dates.formatIso(epochDay));
    }

    /** A backup's last write, on the restored card: the phone's clock, 12-hour, lower-case am and pm (Phase 13). */
    @ParameterizedTest(name = "{0} ms at offset {1} is {2}")
    @CsvSource({
        "0, 0, '1 Jan 1970, 12:00 am'",
        "43200000, 0, '1 Jan 1970, 12:00 pm'",
        "1797265200000, 19800000, '14 Dec 2026, 9:50 pm'",
        "1797265200000, 0, '14 Dec 2026, 4:20 pm'",
        "-60000, 0, '31 Dec 1969, 11:59 pm'",
        "3540000, 0, '1 Jan 1970, 12:59 am'",
    })
    void aMomentReadsInOneFixedEnglishFormat(long utcMs, int zoneOffsetMs, String expected) {
        // It may break after the comma only.
        assertEquals(expected.replace(' ', '\u00A0').replace(",\u00A0", ", "), Dates.formatTime(utcMs, zoneOffsetMs));
    }

    @Test
    void theCalendarDayIsThePhonesLocalDay() {
        long lateEveningUtc = 20_782L * Dates.MS_PER_DAY + 20 * 3_600_000L;
        assertEquals(20_782, Dates.localEpochDay(lateEveningUtc, 0));
        assertEquals(20_783, Dates.localEpochDay(lateEveningUtc, 19_800_000));
        assertEquals(-1, Dates.localEpochDay(-1, 0));
    }
}
