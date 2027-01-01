package io.github.rameshkumark24.bazaarboss.tools.release;

import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import io.github.rameshkumark24.bazaarboss.tools.content.ContentSources;
import io.github.rameshkumark24.bazaarboss.tools.content.ContentValidator;
import io.github.rameshkumark24.bazaarboss.tools.content.ShippedIds;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * {@code :tools:recordShippedIds}, which every {@code bundleRelease} runs first (EDGE-CASES BR-4): adds the IDs a save
 * from this build could hold to content/ids-ever-shipped.txt, and stops until that file is committed, so no release
 * goes out with IDs nobody wrote down.
 */
public final class RecordShippedIds {

    static final String FILE = "content/ids-ever-shipped.txt";

    private RecordShippedIds() {
    }

    /** Args: the repository's folder. Exits with 1 when content has an error, or the file isn't committed. */
    public static void main(String[] args) throws IOException, ContentFormatException {
        String problem = record(Paths.get(args[0]));
        if (problem != null) {
            System.err.println("RecordShippedIds: " + problem);
            System.exit(1);
        }
        System.out.println("RecordShippedIds: every ID a save from this build can hold is written down and committed");
    }

    /** Updates the file, then says what stops the release, or null. */
    static String record(Path root) throws IOException, ContentFormatException {
        ContentSources sources = ContentSources.fromDir(root.resolve("content"));
        ContentValidator.Result result = ContentValidator.validate(sources, ContentValidator.Mode.RELEASE);
        if (result.problems().hasErrors()) {
            return "content has errors, so nothing was written down:\n" + result.problems();
        }
        Path file = root.resolve(FILE);
        byte[] updated = ShippedIds.updated(sources, ContentPackReader.read(result.pack()))
                .getBytes(StandardCharsets.UTF_8);
        if (!Files.exists(file) || !Arrays.equals(Files.readAllBytes(file), updated)) {
            Files.write(file, updated);
        }
        return new Git(root).lines("status", "--porcelain", "--", FILE).isEmpty() ? null
                : FILE + " isn't committed. Commit it, then build the bundle again: a release's IDs are written down"
                        + " before it goes out (BR-4).";
    }
}
