package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter.Kind;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Report this line in the whole app (PRD F19 AC4; Phase 25): a long press on anything the voices say opens a report with
 * it filled in, and leaves the game as it was. In Tanglish, so a voiced line never reads like the interface's English.
 */
class ReportThisLineTest {

    @TempDir
    File folder;
    @TempDir
    File other;

    private WholeApp app;

    @BeforeEach
    void aPhone() {
        app = new WholeApp(folder);
    }

    @AfterEach
    void afterwards() {
        app.close();
        Content.useVoice(Voice.ENGLISH);
    }

    @Test
    void whatACustomerSays_isFilledIn_withItsId_andNoQuotes() {
        on(Saves.haggle());
        Map.Entry<String, String> said = line("reason_");
        assertTrue(said.getValue().startsWith("“"), "drawn in quotes: " + said.getValue());
        String words = said.getValue().substring(1, said.getValue().length() - 1);
        assertTrue(app.longPress(said.getValue()));
        app.says(UiLine.REPORT_LINE);
        assertTrue(app.cardWords().contains("Line: " + said.getKey() + " \"" + words + "\""), app.cardWords().toString());
        app.tap(Strings.text(UiLine.SEND_REPORT));
        assertTrue(app.phone().emails.get(0).contains("Line: " + said.getKey() + " \"" + words + "\""));
        app.back();
        assertFalse(app.cardUp(), "back in the haggle, not paused");
        assertEquals(Kind.HAGGLE, app.top());
    }

    /** A result's card holds lines too: the report takes its place, and closing it brings the result back. */
    @Test
    void aLineOnAResultCard_andTheResultComesBack() {
        on(Saves.dealResult());
        List<String> result = app.cardWords();
        assertTrue(app.longPress(line("verdict_").getValue()));
        app.says(UiLine.REPORT_LINE);
        app.back();
        assertEquals(result, app.cardWords());
    }

    /**
     * The customer's last words lead the card, in quotes, and can be reported as any line they say (F3; Phase 26). A
     * deal's marigolds come before them: they're its headline (F23; Phase 30e).
     */
    @Test
    void theirLastWords_leadTheResult_andCanBeReported() {
        for (byte[] save : new byte[][] {Saves.dealResult(), Saves.lesson()}) {
            on(save);
            String words = line("farewell_").getValue();
            assertTrue(words.startsWith("“") && words.endsWith("”"), words);
            int place = app.flows().haggle.shown().deal() != null ? 2 : 1;
            assertEquals(words, app.cardWords().get(place), "first of what's said: " + app.cardWords());
            assertTrue(app.longPress(words));
            app.says(UiLine.REPORT_LINE);
            app.back();
        }
    }

    /** A rival's words stand after their name, which isn't part of the line (Phase 27). */
    @Test
    void whatARivalSays_isReportedWithoutTheirName() {
        on(Saves.lostLot());
        Map.Entry<String, String> said = line("dealer_won_");
        String words = said.getValue().substring(said.getValue().indexOf('“') + 1, said.getValue().length() - 1);
        assertTrue(app.longPress(said.getValue()));
        assertTrue(app.cardWords().contains("Line: " + said.getKey() + " \"" + words + "\""), app.cardWords().toString());
    }

    /** The picker's tile is one big tap: holding it reports its sample, and starts no game. */
    @Test
    void aVoicesSample_reportsIt_andPicksNoVoice() {
        app.launch();
        app.size(411, 850);
        assertTrue(app.longPress("“" + Strings.sample(Voice.TANGLISH) + "”"));
        assertTrue(app.cardWords().contains("Line: voice_sample \"" + Strings.sample(Voice.TANGLISH) + "\""));
        app.back();
        assertFalse(app.cardUp());
        assertEquals(Kind.VOICE_PICKER, app.top());
    }

    /** The interface's own words are nobody's line: nothing opens, and a held button does what a tap does. */
    @Test
    void aLongPressAnywhereElse_opensNothing() {
        on(Saves.haggle());
        assertFalse(app.longPress(Strings.text(UiLine.INSPECT)));
        assertFalse(app.cardUp());
        assertEquals(Kind.INSPECT, app.top(), "the button, held and lifted, is still a tap");
    }

    /** Every line the voices say, on every screen and card a save can open on, can be reported. */
    @Test
    void noVoicedLineOnScreen_goesUnmarked() {
        Map<String, String> tanglish = Content.table(Voice.TANGLISH);
        List<Pattern> voiced = new ArrayList<>();
        for (String words : tanglish.values()) {
            voiced.add(Pattern.compile("(.+: )?“?" + Pattern.quote(words).replaceAll("\\{[a-z]+}", "\\\\E.+\\\\Q")
                    + "”?"));
        }
        TreeSet<String> families = new TreeSet<>();
        for (byte[] save : Saves.withLines(other)) {
            on(save);
            check(voiced, families);
            if (app.top() == Kind.HAGGLE && !app.cardUp()) {
                // A round in: how it landed, and the history of the lines before it.
                app.flows().haggle.offer(null);
                app.settle();
                app.size(411, 850);
                check(voiced, families);
            }
            if (!app.cardUp() && app.words().contains(Strings.text(UiLine.PERIYAPPA_CAN_HELP))) {
                app.tap(Strings.text(UiLine.PERIYAPPA_CAN_HELP));
                app.size(411, 850);
                check(voiced, families);
            }
        }
        assertTrue(families.containsAll(Arrays.asList("dealer", "evening", "farewell", "hint", "lesson", "mood",
                "periyappa", "reason", "reputation", "special", "teaser", "verdict", "welcome")),
                "what this walk has seen: " + families);
    }

    private void check(List<Pattern> voiced, TreeSet<String> families) {
        for (String id : app.voicedLines().keySet()) {
            families.add(id.substring(0, id.indexOf('_')));
        }
        for (String words : app.unvoicedWords()) {
            for (Pattern line : voiced) {
                assertFalse(line.matcher(words).matches(), "can't be reported on " + app.top() + ": " + words);
            }
        }
    }

    /** This save's screen, in Tanglish, laid out on an ordinary phone. */
    private void on(byte[] save) {
        app.holding(save).launch();
        app.settings().changeVoice(Voice.TANGLISH);
        app.rebuild();
        app.size(411, 850);
    }

    /** The first line of this family that's showing. */
    private Map.Entry<String, String> line(String family) {
        for (Map.Entry<String, String> line : app.voicedLines().entrySet()) {
            if (line.getKey().startsWith(family) && !line.getValue().isEmpty()) {
                return line;
            }
        }
        throw new AssertionError("no " + family + " on " + app.top() + ": " + app.voicedLines());
    }
}
