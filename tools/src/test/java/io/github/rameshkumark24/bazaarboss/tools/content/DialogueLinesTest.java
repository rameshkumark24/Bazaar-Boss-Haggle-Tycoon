package io.github.rameshkumark24.bazaarboss.tools.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** What the haggle's shipped lines promise, beyond the validator's rules for any line (PRD F2, F3; Phase 26). */
class DialogueLinesTest {

    private static final Map<String, StringRow> ROWS = new HashMap<>();
    private static ContentValidator.Result result;

    @BeforeAll
    static void theShippedContent() throws IOException {
        result = ContentValidator.validate(ContentSources.fromDir(ContentBuildTest.content()),
                ContentValidator.Mode.RELEASE);
        for (StringRow row : result.rows()) {
            ROWS.put(row.id, row);
        }
    }

    /** Everything a customer says with a price names it, and the verdict gives the exact one (F2 AC5; DR7). */
    @Test
    void aPriceIsNamedWhereThereIsOne_andNowhereElse() {
        int priced = 0;
        for (StringRow row : ROWS.values()) {
            boolean verdict = row.family().equals("verdict");
            if (verdict || (row.family().equals("reason") && row.spoken() && !row.id.startsWith("reason_regular_"))) {
                for (Voice voice : Voice.values()) {
                    assertTrue(row.text(voice).contains("{price}"), row.where(voice));
                }
                priced++;
            } else if (row.family().equals("farewell") || row.family().equals("lesson")) {
                assertFalse(row.en.contains("{"), row.where());
            }
        }
        assertTrue(priced > 150, "the haggle's lines were read: " + priced);
    }

    /** A regular's first line names the item of the last deal (F3 AC2), and a rival's bid names their price (F5). */
    @Test
    void aGreetingNamesTheItem_andABidItsPrice() {
        int read = 0;
        for (StringRow row : ROWS.values()) {
            boolean greeting = row.id.startsWith("reason_regular_");
            if (greeting || row.family().equals("dealer")) {
                for (Voice voice : Voice.values()) {
                    assertEquals(greeting, row.text(voice).contains("{item}"), row.where(voice));
                    assertEquals(row.id.startsWith("dealer_bid_"), row.text(voice).contains("{price}"), row.where(voice));
                }
                assertTrue(row.spoken(), row.where());
                read++;
            }
        }
        assertTrue(read >= 6 + 22 + 18, "the greetings and the dealers' lines were read: " + read);
    }

    /** A Lesson says so (F2 AC8), and only what a character says stands in quotes on a card. */
    @Test
    void aLessonStartsWithTheWord_andAGoodbyeIsSpoken() {
        for (StringRow row : ROWS.values()) {
            for (Voice voice : Voice.values()) {
                if (row.family().equals("lesson")) {
                    assertTrue(row.text(voice).startsWith("Lesson: "), row.where(voice));
                }
            }
            if (row.family().equals("farewell")) {
                assertTrue(row.spoken(), row.where());
            }
        }
    }

    /** A line written for one personality isn't lent to another: each has one way of talking (F3; DESIGN §7). */
    @Test
    void eachPersonalitysOwnLinesAreItsOwn() throws ContentFormatException {
        Map<String, String> owner = new HashMap<>();
        for (PersonalityDef personality : ContentPackReader.read(result.pack()).personalities()) {
            for (List<String> set : personality.lineSets().values()) {
                for (String line : set) {
                    if (line.matches(".*_(tough|emotional|rushed|collector|con)(_\\d+)?")) {
                        assertEquals(personality.id(), owner.getOrDefault(line, personality.id()), line);
                        owner.put(line, personality.id());
                    }
                }
            }
        }
        assertTrue(owner.size() > 100, "their own lines: " + owner.size());
    }
}
