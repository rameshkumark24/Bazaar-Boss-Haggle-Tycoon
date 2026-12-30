package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.Gender;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.font.FontRenderContext;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * DESIGN §2.7's speech line, measured in its own typeface: whatever a customer says at a price of up to five digits
 * takes two lines at M text on an ordinary phone, and three at XL on a 316 dp one, in every voice (F13 AC2; Phase 26).
 * A max_len can't promise that: it counts characters, and long words wrap early. No word is wider than a line either:
 * it would break in half ("sodhikkaadheen", "ga").
 */
class SpeechFitsTest {

    /** The widest price of five digits; the dearest item is far below it. */
    private static final String PRICE = "₹99,999";
    private static final int ORDINARY = 411;
    private static final int NARROW = 316;
    /** The faces are baked at this size, and each glyph's advance is rounded there (tools' FontBaker). */
    private static final float BAKED = 96;

    private static Font rozha;
    private static final FontRenderContext EXACT = new FontRenderContext(null, true, true);

    @BeforeAll
    static void theSpeechFace() throws IOException, FontFormatException {
        rozha = Font.createFont(Font.TRUETYPE_FONT,
                new File(System.getProperty("repo.root"), "content/fonts/RozhaOne-Regular.ttf")).deriveFont(BAKED);
    }

    @Test
    void everythingACustomerSays_fitsItsLines() {
        TreeSet<String> ids = new TreeSet<>();
        for (PersonalityDef personality : Content.pack().personalities()) {
            for (Map.Entry<String, List<String>> moment : personality.lineSets().entrySet()) {
                if (moment.getKey().startsWith("reason_")) {
                    ids.addAll(moment.getValue());
                }
            }
        }
        assertTrue(ids.size() > 60, "the haggle's lines were read: " + ids.size());
        List<String> tooLong = new ArrayList<>();
        for (Voice voice : Voice.values()) {
            Map<String, String> table = Content.table(voice);
            for (String id : ids) {
                for (Gender gender : Gender.values()) {
                    String words = "“" + table.get(gender.variant(id)).replace("{price}", PRICE) + "”";
                    if (lines(words, ORDINARY, TextSize.M) > 2 || lines(words, NARROW, TextSize.XL) > 3) {
                        tooLong.add(gender.variant(id) + " in " + voice.id() + ": " + words);
                    }
                }
            }
        }
        assertEquals(Collections.<String>emptyList(), tooLong);
    }

    /** As libGDX wraps it: whole words, as many to a line as fit; a word wider than the line fits in no number. */
    private static int lines(String words, int screenDp, TextSize size) {
        float width = screenDp - 2 * Space.SIDE;
        int lines = 1;
        String line = "";
        for (String word : words.split(" ")) {
            if (width(word, size) > width) {
                return Integer.MAX_VALUE;
            }
            String longer = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && width(longer, size) > width) {
                lines++;
                line = word;
            } else {
                line = longer;
            }
        }
        return lines;
    }

    /** Without the display type's tracking: DfLabel wraps the line first, and draws the glyphs closer after. */
    private static float width(String line, TextSize size) {
        float px = Type.DISPLAY.sizeDp * size.multiplier;
        float width = 0;
        for (char c : line.toCharArray()) {
            assertTrue(rozha.canDisplay(c), "the face has no " + c);
            width += Math.round(rozha.createGlyphVector(EXACT, new char[] {c}).getGlyphMetrics(0).getAdvanceX())
                    / BAKED * px;
        }
        return width;
    }
}
