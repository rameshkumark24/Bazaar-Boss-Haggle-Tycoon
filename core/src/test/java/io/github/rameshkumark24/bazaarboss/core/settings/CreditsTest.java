package io.github.rameshkumark24.bazaarboss.core.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Credits & licences as the app reads the built file (F16 AC3; Phase 22). What it must list is tools' to check. */
class CreditsTest {

    private final Credits credits = Credits.read(Content.text("assets/" + Credits.FILE));

    @Test
    void everyEntryHasItsNameItsLicenceAndWhoseItIs() {
        List<String> names = new ArrayList<>();
        for (Credits.Entry entry : credits.entries) {
            names.add(entry.name);
            assertFalse(entry.licence.isEmpty(), entry.name);
            assertFalse(entry.by.isEmpty(), entry.name);
        }
        assertTrue(names.contains("Rubik, with a rupee sign added") && names.contains("Rozha One"), "the fonts: " + names);
        assertTrue(names.contains("Material Symbols"), "the icons: " + names);
        assertTrue(names.contains("libGDX"), "the engine: " + names);
    }

    /** F16 AC3: the OFL and Apache texts whole, from their first words to their last, plus libGDX's own notices. */
    @Test
    void theLicencesAreWhole() {
        assertEquals(3, credits.texts.size());
        String ofl = String.join("\n", credits.texts.get(0).paragraphs);
        assertTrue(ofl.contains("SIL OPEN FONT LICENSE Version 1.1"), ofl);
        assertTrue(ofl.contains("OTHER DEALINGS IN THE FONT SOFTWARE."), "to its end");
        String apache = String.join("\n", credits.texts.get(1).paragraphs);
        assertTrue(apache.contains("TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION"), apache);
        assertTrue(apache.contains("END OF TERMS AND CONDITIONS"), "to its end");
    }
}
