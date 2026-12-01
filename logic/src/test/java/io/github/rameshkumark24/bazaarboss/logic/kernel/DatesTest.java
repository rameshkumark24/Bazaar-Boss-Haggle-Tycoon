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
        assertEquals(expected, Dates.format(epochDay));
    }

    @Test
    void theCalendarDayIsThePhonesLocalDay() {
        long lateEveningUtc = 20_782L * Dates.MS_PER_DAY + 20 * 3_600_000L;
        assertEquals(20_782, Dates.localEpochDay(lateEveningUtc, 0));
        assertEquals(20_783, Dates.localEpochDay(lateEveningUtc, 19_800_000));
        assertEquals(-1, Dates.localEpochDay(-1, 0));
    }
}
