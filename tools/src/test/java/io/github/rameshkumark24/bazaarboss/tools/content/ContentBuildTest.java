package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.LongestFills;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The pipeline, CSV to pack to the game's reader (BUILD-PLAN Phase 8, INTEGRATION): the repository's content/
 * passes the release rules, and what the builder writes reads back, through the game's own parser, as exactly
 * what the CSV and the JSON sources say.
 */
class ContentBuildTest {

    private static Path content() {
        return Paths.get(System.getProperty("repo.root"), "content");
    }

    @Test
    void theRepositorysContentPassesTheReleaseRules() throws IOException {
        Problems problems = ContentValidator.validate(ContentSources.fromDir(content()), ContentValidator.Mode.RELEASE)
                .problems();
        passes(problems);
        assertEquals(0, problems.count(false), problems.toString());
    }

    @Test
    void theBuiltFilesReadBackThroughTheGamesParser(@TempDir Path assets) throws IOException, ContentFormatException {
        ContentSources sources = ContentSources.fromDir(content());
        ContentValidator.Result result = ContentValidator.validate(sources, ContentValidator.Mode.DEBUG);
        ContentBuilder.write(result, assets);

        for (Voice voice : Voice.values()) {
            String json = new String(Files.readAllBytes(assets.resolve("strings").resolve(voice.id() + ".json")),
                    StandardCharsets.UTF_8);
            Map<String, String> lines = ContentPackReader.readStrings(json);
            int written = 0;
            for (StringRow row : result.rows()) {
                if (!row.text(voice).isEmpty()) {
                    assertEquals(row.text(voice), lines.get(row.id), row.id + " in " + voice.id());
                    written++;
                }
            }
            assertEquals(written, lines.size(), voice.id());
        }
        Map<String, String> english = ContentPackReader.readStrings(new String(Files.readAllBytes(
                assets.resolve("strings/en.json")), StandardCharsets.UTF_8));
        assertEquals("He’d have taken {price}.", english.get("verdict_buy.m"));
        assertEquals("Game money. No real money.", english.get("ui_game_money"));

        ContentPack built = ContentPackReader.read(new String(Files.readAllBytes(assets.resolve("content/pack.json")),
                StandardCharsets.UTF_8));
        ContentPack sourced = ContentPackReader.fromSources(sources.items, sources.customers, sources.rivals,
                sources.teasers, sources.specials, sources.market, sources.tuning);
        assertEquals(sourced.contentVersion(), built.contentVersion());
        assertEquals(sourced.items().size(), built.items().size());
        assertEquals(sourced.item("brass_lamp").baseValue(), built.item("brass_lamp").baseValue());
        assertEquals(sourced.customerType("walk_in_seller").gender(), built.customerType("walk_in_seller").gender());
        assertEquals(sourced.personality("emotional_seller").params(), built.personality("emotional_seller").params());
        assertEquals(sourced.tuning().startingCash(), built.tuning().startingCash());
    }

    /**
     * The validator checks max_len with the fills it makes from the CSV's rows; devtools' text test makes its own
     * from the built files it reads back (TextTestScreen). Every line, in every voice, comes out the same (CL-2).
     */
    @Test
    void theValidatorAndTheTextTestFillEveryLineAlike(@TempDir Path assets) throws IOException, ContentFormatException {
        ContentValidator.Result result = ContentValidator.validate(ContentSources.fromDir(content()),
                ContentValidator.Mode.DEBUG);
        ContentBuilder.write(result, assets);
        Map<Voice, Map<String, String>> built = new EnumMap<>(Voice.class);
        for (Voice voice : Voice.values()) {
            built.put(voice, ContentPackReader.readStrings(new String(Files.readAllBytes(
                    assets.resolve("strings").resolve(voice.id() + ".json")), StandardCharsets.UTF_8)));
        }
        LongestFills textTest = LongestFills.of(built.get(Voice.ENGLISH), built.get(Voice.TANGLISH),
                built.get(Voice.HINGLISH));
        LongestFills validator = ContentValidator.fills(result.rows());
        assertEquals(validator.item(), textTest.item());
        assertEquals(validator.customer(), textTest.customer());
        assertEquals(validator.condition(), textTest.condition());
        int lines = 0;
        for (StringRow row : result.rows()) {
            for (Voice voice : Voice.values()) {
                if (row.text(voice).isEmpty()) {
                    continue;
                }
                String filled = validator.fill(row.text(voice));
                assertEquals(filled, textTest.fill(built.get(voice).get(row.id)), row.id + " in " + voice.id());
                assertFalse(filled.contains("{"), row.id + " in " + voice.id() + " kept a placeholder: " + filled);
                lines++;
            }
        }
        assertTrue(lines > 100, lines + " lines");
    }

    @Test
    void contentWithAnErrorIsNeverBuilt(@TempDir Path assets) {
        ContentValidator.Result result = ContentValidator.validate(Fixtures.sources("ui_luck,Jackpot,,,24,Notice"),
                ContentValidator.Mode.DEBUG);
        assertThrows(IllegalArgumentException.class, () -> ContentBuilder.write(result, assets));
        assertTrue(Files.notExists(assets.resolve("strings")));
    }

    @Test
    void aStringsTableThatIsntTextIsRefused() {
        assertThrows(ContentFormatException.class, () -> ContentPackReader.readStrings("{\"ui_offer\": 5}"));
        assertThrows(ContentFormatException.class, () -> ContentPackReader.readStrings("[\"ui_offer\"]"));
    }
}
