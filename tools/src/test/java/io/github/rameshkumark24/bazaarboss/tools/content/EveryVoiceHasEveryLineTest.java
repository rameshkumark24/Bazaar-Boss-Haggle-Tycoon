package io.github.rameshkumark24.bazaarboss.tools.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * No line a release ships falls back to English (PRD F13; CR18; Phase 27). The game shows the English for a line the
 * voice's table lacks, with no sign that it did, so the tables themselves are held to it: each voice has every voiced
 * line, in words of its own.
 */
class EveryVoiceHasEveryLineTest {

    private static List<StringRow> rows;

    @BeforeAll
    static void theShippedContent() throws IOException {
        rows = ContentValidator.validate(ContentSources.fromDir(ContentBuildTest.content()),
                ContentValidator.Mode.RELEASE).rows();
    }

    @Test
    void noVoicedLine_isEnglishStandingIn() {
        Map<String, String> english = StringTable.table(rows, Voice.ENGLISH);
        List<String> standingIn = new ArrayList<>();
        for (Voice voice : new Voice[] {Voice.TANGLISH, Voice.HINGLISH}) {
            Map<String, String> table = StringTable.table(rows, voice);
            int voiced = 0;
            for (StringRow row : rows) {
                if (Families.ENGLISH_ONLY.contains(row.family())) {
                    assertFalse(table.containsKey(row.id), row.id + ": the game's own words are English everywhere (F13)");
                    continue;
                }
                voiced++;
                String words = table.get(row.id);
                if (words == null || bare(words).equals(bare(english.get(row.id)))) {
                    standingIn.add(row.id + " in " + voice.id() + ": " + words);
                }
            }
            assertTrue(voiced > 380, voice + " has its lines: " + voiced);
        }
        assertEquals(Collections.<String>emptyList(), standingIn);
    }

    /** What someone says is never filed with the game's own words, where nobody would miss its voices. */
    @Test
    void whatACharacterSays_isInAVoicedFamily() {
        int spoken = 0;
        for (StringRow row : rows) {
            if (row.spoken()) {
                assertFalse(Families.ENGLISH_ONLY.contains(row.family()), row.where());
                spoken++;
            }
        }
        assertTrue(spoken > 250, "what's spoken was read: " + spoken);
    }

    /** The words alone: a changed comma is still the English line. */
    private static String bare(String words) {
        return words.toLowerCase(Locale.ROOT).replaceAll("[^a-z{}]+", " ").trim();
    }
}
