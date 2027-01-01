package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import io.github.rameshkumark24.bazaarboss.tools.guards.Repo;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** An ID that went out in a release, and that a save can hold, never goes away (EDGE-CASES BR-4). */
class ShippedIdsTest {

    /** What each of the save's words is: a kind of ID, or null for one the code fixes, such as a phase. */
    private static final Map<String, String> SAVED = new HashMap<>();

    static {
        SAVED.put("itemDefId", "item");
        SAVED.put("discovered", "item");
        SAVED.put("giveawayClueId", "clue");
        SAVED.put("cluesSeen", "clue");
        SAVED.put("customerTypeId", "customer");
        SAVED.put("toCome", "customer");
        SAVED.put("regularId", "regular");
        SAVED.put("rivalDefId", "rival");
        SAVED.put("pendingTeaserId", "teaser");
        SAVED.put("reasonId", "line");
        SAVED.put("reputationReasonId", "line");
        SAVED.put("lessonLineId", "line");
        SAVED.put("hintsSeen", "line");
        for (String fixed : Arrays.asList("tierId", "phase", "status", "kind", "direction", "by", "rng")) {
            SAVED.put(fixed, null);
        }
    }

    private static final List<String> CODE = Arrays.asList("reason_opening", "lesson_insulted", "hint_goal",
            "reputation_fair_deal", "ui_stall_customer_left", "mood_firm");

    @Test
    void everyIdThatShippedAndIsStillHerePasses() {
        passes(release(sources().withShipped("# shipped in 1.0\nitem lamp\nclue heft\ncustomer seller\n"
                + "regular regular_seller\nrival murugan\nteaser brings_lamp\n")));
    }

    @Test
    void anIdThatShippedAndIsGoneFails_whateverItsKind() {
        for (String gone : Arrays.asList("item kettle", "clue shine", "customer buyer", "regular regular_buyer",
                "rival kumar", "teaser brings_kettle", "line reason_gone")) {
            fails(release(sources().withShipped("# shipped in 1.0\nitem lamp\n" + gone + "\n")),
                    "ids-ever-shipped.txt, " + gone, "has shipped and is gone", "BR-4");
        }
    }

    /** The real content has five items whose name a special uses too, so a bare ID would hide that one is gone. */
    @Test
    void anotherKindWithTheSameIdDoesntStandInForIt() {
        fails(release(sources().withShipped("customer lamp\n")), "ids-ever-shipped.txt, customer lamp");
    }

    @Test
    void onlyWhatASaveCanHoldIsWrittenDown() throws Exception {
        String text = ShippedIds.updated(sources().withCodeLineIds(CODE), pack(sources()));
        assertEquals(Arrays.asList("clue heft", "clue stamp", "customer seller", "item lamp", "line hint_goal",
                "line lesson_insulted", "line reason_opening", "line reputation_fair_deal", "regular regular_seller",
                "rival murugan", "rival selvi", "teaser brings_lamp"), TextFiles.entries(text));
    }

    @Test
    void writingDownOnlyEverAdds() throws Exception {
        String before = "# a note\nitem kettle\nitem lamp\n";
        List<String> after = TextFiles.entries(ShippedIds.updated(sources().withShipped(before), pack(sources())));
        assertTrue(after.contains("item kettle"), "an ID that is gone stays in the list, so the validator can say so");
        assertTrue(after.contains("clue heft"));
    }

    @Test
    void nothingNewLeavesTheFileAsItIs() throws Exception {
        ContentPack pack = pack(sources());
        String once = ShippedIds.updated(sources(), pack);
        assertEquals(once, ShippedIds.updated(sources().withShipped(once), pack));
        String crlf = once.replace("\n", "\r\n");
        assertEquals(crlf, ShippedIds.updated(sources().withShipped(crlf), pack));
    }

    /**
     * Every word in the save fixtures is accounted for: an ID is one the list has, and a new kind of ID in the save
     * fails here until {@link ShippedIds} knows it.
     */
    @Test
    void everyIdInTheSaveFixturesIsInTheShippedList() throws Exception {
        ContentSources real = ContentSources.fromDir(Repo.root().resolve("content"));
        Set<String> list = new HashSet<>(TextFiles.entries(real.idsEverShipped));
        assertFalse(list.isEmpty(), "content/ids-ever-shipped.txt is missing: run ./gradlew :tools:recordShippedIds");
        int saves = 0;
        try (DirectoryStream<Path> files =
                Files.newDirectoryStream(Repo.root().resolve("logic/src/test/resources/saves"), "v*.json")) {
            for (Path file : files) {
                String save = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                check(new JsonReader().parse(save.substring(save.indexOf('\n') + 1)), "", list);
                saves++;
            }
        }
        assertTrue(saves > 0, "no save fixtures were read");
    }

    private static void check(JsonValue value, String key, Set<String> list) {
        if (key.equals("regulars")) {
            for (JsonValue regular = value.child; regular != null; regular = regular.next) {
                assertTrue(list.contains("regular " + regular.name), regular.name);
            }
        }
        if (value.isString()) {
            assertTrue(SAVED.containsKey(key), "the save holds " + key + ": say in ShippedIds and here what it names");
            String kind = SAVED.get(key);
            assertTrue(kind == null || list.contains(kind + " " + value.asString()), key + " " + value.asString());
        }
        for (JsonValue child = value.child; child != null; child = child.next) {
            check(child, child.name == null ? key : child.name, list);
        }
    }

    private static ContentPack pack(ContentSources sources) throws Exception {
        return ContentPackReader.read(ContentValidator.validate(sources, ContentValidator.Mode.RELEASE).pack());
    }
}
