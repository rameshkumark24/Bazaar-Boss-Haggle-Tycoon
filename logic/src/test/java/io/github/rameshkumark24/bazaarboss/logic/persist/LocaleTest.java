package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * DV-1, TRD §4.2: the phone's language never changes a number, a date or a save. Marathi, Bengali and Urdu
 * phones would get digits the font can't draw; a Turkish one would lowercase enum names wrongly.
 */
class LocaleTest {

    private final Locale original = Locale.getDefault();

    @AfterEach
    void restoreTheLocale() {
        Locale.setDefault(original);
    }

    @ParameterizedTest(name = "under {0}")
    @ValueSource(strings = {"mr-IN", "bn-IN", "ur-IN", "ar-EG", "tr-TR"})
    void numbersDatesAndSavesIgnoreThePhonesLanguage(String tag) throws SaveFormatException {
        Locale.setDefault(Locale.ROOT);
        byte[] rootSave = SaveCodecTest.richSave();
        Locale.setDefault(Locale.forLanguageTag(tag));
        assertEquals("₹1,25,000", IndianNumberFormat.rupees(125_000));
        assertEquals("₹2.5L", IndianNumberFormat.rupeesShort(250_000));
        assertEquals("−350", IndianNumberFormat.grouped(-350));
        assertEquals("26\u00A0Nov\u00A02026", Dates.format(20_783));
        assertEquals("2026-11-26", Dates.formatIso(20_783));
        byte[] localSave = SaveCodecTest.richSave();
        assertArrayEquals(rootSave, localSave);
        SaveCodec codec = new SaveCodec();
        assertArrayEquals(localSave, codec.encode(codec.decode(localSave)));
    }

    /** Proof the test bites: under these locales the JDK's own formatting really does change. */
    @Test
    void theLocalesReallyChangeTheJdksFormatting() {
        Locale.setDefault(Locale.forLanguageTag("mr-IN"));
        assertNotEquals("125,000", String.format("%,d", 125_000));
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        assertNotEquals("trading", "TRADING".toLowerCase());
    }
}
