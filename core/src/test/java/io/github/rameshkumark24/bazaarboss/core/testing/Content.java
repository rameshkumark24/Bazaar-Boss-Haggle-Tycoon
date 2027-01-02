package io.github.rameshkumark24.bazaarboss.core.testing;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * The real content for core's tests: the pack from the repository's content/*.json, through the one parser
 * (a copy of logic's testing.Packs), and the lines tools:buildContent wrote to assets/strings, which this
 * module's test task builds first.
 */
public final class Content {

    private static ContentPack pack;
    private static boolean wordsLoaded;

    private Content() {
    }

    public static synchronized ContentPack pack() {
        if (pack == null) {
            try {
                pack = ContentPackReader.fromSources(text("content/items.json"), text("content/customers.json"),
                        text("content/rivals.json"), text("content/teasers.json"), text("content/specials.json"),
                        text("content/market.json"), text("content/tuning.json"));
            } catch (ContentFormatException e) {
                throw new IllegalStateException("content/ doesn't read: " + e.getMessage(), e);
            }
        }
        return pack;
    }

    /** One voice's built table, as the game loads it. */
    public static Map<String, String> table(Voice voice) {
        try {
            return ContentPackReader.readStrings(text("assets/strings/" + voice.id() + ".json"));
        } catch (ContentFormatException e) {
            throw new IllegalStateException("the built " + voice.id() + " table doesn't read", e);
        }
    }

    /** Strings in this voice, from the built tables. */
    public static void useVoice(Voice voice) {
        Strings.use(voice, table(Voice.ENGLISH), table(voice));
        wordsLoaded = true;
    }

    /** The English words, unless a test has loaded some already: none waits for another to do it, in any order. */
    static synchronized void haveWords() {
        if (!wordsLoaded) {
            useVoice(Voice.ENGLISH);
        }
    }

    /** A file of the repository, or one the build wrote to assets/, whole. */
    public static String text(String file) {
        String root = System.getProperty("repo.root");
        if (root == null) {
            throw new IllegalStateException("repo.root isn't set: run the tests through Gradle");
        }
        Path path = Paths.get(root, file);
        try {
            return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("can't read " + path + " (does tools:buildContent run first?)", e);
        }
    }
}
