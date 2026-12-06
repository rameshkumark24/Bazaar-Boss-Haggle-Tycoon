package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** IN-2: the owner's CSV, as Excel, WhatsApp and Docs hand it over. Each problem fails, saying where. */
class EncodingRulesTest {

    private static final String LINE = "reason_creep.m,You barely moved.,Neenga nagarala.,Aap hile nahi.,60,Reason";
    private static final String TWIN = "reason_creep.f,You barely moved.,Neenga nagarala.,Aap hile nahi.,60,Reason";

    @Test
    void aCsvSavedInTheWindowsCodePageFails() {
        byte[] csv = Fixtures.csv("ui_wait,Couldn’t wait,,,24,Notice").getBytes(Charset.forName("windows-1252"));
        // The first byte UTF-8 can't read is the base rows' ’ (0x92 in Windows-1252), on line 4.
        fails(release(sources().withStrings(csv)), "strings.csv line 4", "isn’t UTF-8", "(0x92)", "CSV UTF-8");
    }

    @Test
    void theSameCsvInUtf8Passes() {
        byte[] csv = Fixtures.csv("ui_wait,Couldn’t wait,,,24,Notice").getBytes(StandardCharsets.UTF_8);
        passes(release(sources().withStrings(csv)));
    }

    @Test
    void aRupeeLostToTheWindowsCodePageFails() {
        fails(release("ui_cost,Costs ?500,,,24,Notice"), "ui_cost (en)", "a ? in front of a number");
    }

    @Test
    void aQuestionPasses() {
        passes(release("ui_last,Last price?,,,24,Button"));
    }

    @Test
    void aByteOrderMarkInFrontIsDropped() {
        ByteArrayOutputStream csv = new ByteArrayOutputStream();
        csv.write(0xEF);
        csv.write(0xBB);
        csv.write(0xBF);
        byte[] rest = Fixtures.csv().getBytes(StandardCharsets.UTF_8);
        csv.write(rest, 0, rest.length);
        passes(release(sources().withStrings(csv.toByteArray())));
    }

    @Test
    void aByteOrderMarkInsideALineFails() {
        fails(release("reason_creep.m,You barely\uFEFF moved.,Neenga nagarala.,Aap hile nahi.,60,Reason", TWIN),
                "reason_creep.m (en)", "U+FEFF ZERO WIDTH NO-BREAK SPACE", "at character 11");
    }

    @Test
    void aZeroWidthSpacePastedIntoTanglishFails() {
        fails(release("reason_creep.m,You barely moved.,Neenga\u200B nagarala.,Aap hile nahi.,60,Reason", TWIN),
                Fixtures.ADDED_LINE + ", reason_creep.m (tanglish)", "U+200B ZERO WIDTH SPACE", "at character 7");
    }

    @Test
    void aNonBreakingSpaceFails() {
        fails(release(LINE, "reason_creep.f,You barely moved.,Neenga nagarala.,Aap\u00A0hile nahi.,60,Reason"),
                "reason_creep.f (hinglish)", "U+00A0 NO-BREAK SPACE");
    }

    @Test
    void plainSpacesPass() {
        passes(release(LINE, TWIN));
    }

    @Test
    void aCommaInsideAQuotedLinePasses() {
        Problems problems = new Problems();
        List<StringRow> rows = StringTable.read(Fixtures.csv(
                "ui_paid,\"Lamp, brass: you paid {price}.\",,,40,\"Deal card, line 2\""), problems);
        passes(problems);
        assertEquals("Lamp, brass: you paid {price}.", rows.get(rows.size() - 1).text(Voice.ENGLISH));
        assertEquals("Deal card, line 2", rows.get(rows.size() - 1).note);
    }

    @Test
    void aCommaOutsideQuotesThatShiftsTheColumnsFails() {
        fails(release("ui_paid,Lamp, brass: you paid {price}.,,,40,Deal card"), Fixtures.ADDED_LINE, "has 7 cells, not 6",
                "double quotes");
    }

    @Test
    void aQuoteWrittenTwiceInsideAQuotedCellPasses() {
        Problems problems = new Problems();
        List<Csv.Record> records = Csv.parse("a,\"say \"\"hi\"\"\",c\n", "test.csv", problems);
        passes(problems);
        assertEquals("say \"hi\"", records.get(0).cells.get(1));
    }

    @Test
    void aQuoteThatNeverClosesFails() {
        fails(release("ui_paid,\"Lamp: you paid {price}.,,,40,Deal card"), Fixtures.ADDED_LINE, "never closes");
    }

    @Test
    void aStraightApostropheBecomesTheCurlyOne() {
        Problems problems = new Problems();
        List<StringRow> rows = StringTable.read(Fixtures.csv("ui_wait,Couldn't save,,,24,Notice"), problems);
        passes(problems);
        assertEquals("Couldn’t save", rows.get(rows.size() - 1).text(Voice.ENGLISH));
    }

    @Test
    void aStraightDoubleQuoteFails() {
        fails(release("ui_says,\"The tag says \"\"fixed\"\"\",,,24,Notice"), "ui_says (en)", "straight quote");
    }

    @Test
    void aWrongHeaderFails() {
        byte[] csv = Fixtures.csv().replace("max_len", "maxlen").getBytes(StandardCharsets.UTF_8);
        fails(release(sources().withStrings(csv)), "strings.csv line 1", "the header id,en,tanglish,hinglish,max_len,note");
    }

    @Test
    void blankRowsAtTheEndAndWindowsLineEndsPass() {
        byte[] csv = Fixtures.csv().replace("\n", "\r\n").concat(",,,,,\r\n\r\n").getBytes(StandardCharsets.UTF_8);
        passes(release(sources().withStrings(csv)));
    }
}
