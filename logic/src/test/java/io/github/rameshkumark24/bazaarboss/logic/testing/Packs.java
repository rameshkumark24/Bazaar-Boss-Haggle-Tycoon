package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * The slice's content, read from the repository's content/ sources through the one parser the game uses
 * (LLD §5). The tests play with the real pack, so a change to content/ is tested as it ships. core's tests
 * have a copy of this reader (core.testing.Content).
 */
public final class Packs {

    public static final String BRASS_LAMP = "brass_lamp";
    public static final String WALK_IN_SELLER = "walk_in_seller";
    public static final String EMOTIONAL_SELLER = "emotional_seller";

    private static ContentPack slice;

    private Packs() {
    }

    /** The pack from content/items.json, customers.json, market.json and tuning.json. */
    public static synchronized ContentPack slice() {
        if (slice == null) {
            try {
                slice = ContentPackReader.fromSources(source("items.json"), source("customers.json"),
                        source("rivals.json"), source("teasers.json"), source("specials.json"),
                        source("market.json"), source("tuning.json"));
            } catch (ContentFormatException e) {
                throw new IllegalStateException("content/ doesn't read: " + e.getMessage(), e);
            }
        }
        return slice;
    }

    /** One file from content/, as text. */
    public static String source(String name) {
        Path path = contentDir().resolve(name);
        try {
            return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("can't read " + path, e);
        }
    }

    private static Path contentDir() {
        String root = System.getProperty("repo.root");
        if (root == null) {
            throw new IllegalStateException("repo.root isn't set: run the tests through Gradle");
        }
        return Paths.get(root, "content");
    }
}
