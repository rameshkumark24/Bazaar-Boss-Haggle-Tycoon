package io.github.rameshkumark24.bazaarboss.logic.kernel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** F13 AC2 and DC-1's number edges, as a table (LLD §7.1). "−" is U+2212, the true minus sign. */
class IndianNumberFormatTest {

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource(delimiter = '|', value = {
        "0 | ₹0",
        "1 | ₹1",
        "-350 | −₹350",
        "999 | ₹999",
        "1000 | ₹1,000",
        "125000 | ₹1,25,000",
        "9999999 | ₹99,99,999",
        "12345678 | ₹1,23,45,678",
        "9223372036854775807 | ₹92,23,37,20,36,85,47,75,807",
        "-9223372036854775808 | −₹92,23,37,20,36,85,47,75,808",
    })
    void rupeesUseIndianGrouping(long amount, String expected) {
        assertEquals(expected, IndianNumberFormat.rupees(amount));
    }

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource(delimiter = '|', value = {
        "99999 | ₹99,999",
        "100000 | ₹1L",
        "105000 | ₹1.1L",
        "250000 | ₹2.5L",
        "9950000 | ₹99.5L",
        "9999999 | ₹1Cr",
        "9995000 | ₹1Cr",
        "12000000 | ₹1.2Cr",
        "1234567890 | ₹123.5Cr",
        "-250000 | −₹2.5L",
        "-9223372036854775808 | −₹9,22,33,72,03,685.5Cr",
    })
    void theShortFormMovesUpAUnitWhenRoundingReachesIt(long amount, String expected) {
        assertEquals(expected, IndianNumberFormat.rupeesShort(amount));
    }

    @Test
    void countsGroupTheSameWay() {
        assertEquals("1,25,000", IndianNumberFormat.grouped(125_000));
        assertEquals("−350", IndianNumberFormat.grouped(-350));
        assertEquals("0", IndianNumberFormat.grouped(0));
    }
}
