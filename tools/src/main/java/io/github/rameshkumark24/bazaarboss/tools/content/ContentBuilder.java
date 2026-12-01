package io.github.rameshkumark24.bazaarboss.tools.content;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * tools:buildContent (TRD §4.4, step 3): writes what the game reads, once the validator lets it through.
 * {@code assets/content/pack.json} is the four JSON sources in one document; {@code assets/strings/<voice>.json}
 * maps each line ID to its text in that voice. A voice's file holds only the lines written in it: the game
 * fills the rest from English (F13), which is how the game's own words appear in every voice.
 */
public final class ContentBuilder {

    private ContentBuilder() {
    }

    public static void write(ContentValidator.Result result, Path assets) throws IOException {
        if (result.problems().hasErrors() || result.pack() == null) {
            throw new IllegalArgumentException("content with errors isn't built");
        }
        write(assets.resolve("content").resolve("pack.json"), result.pack());
        for (Voice voice : Voice.values()) {
            write(assets.resolve("strings").resolve(voice.id() + ".json"), strings(result.rows(), voice));
        }
    }

    /** One voice's lines as JSON, in the CSV's order. */
    static String strings(List<StringRow> rows, Voice voice) {
        JsonValue table = new JsonValue(JsonValue.ValueType.object);
        for (StringRow row : rows) {
            String text = row.text(voice);
            if (!text.isEmpty()) {
                table.addChild(row.id, new JsonValue(text));
            }
        }
        return table.toJson(JsonWriter.OutputType.json);
    }

    private static void write(Path file, String text) throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, text.getBytes(StandardCharsets.UTF_8));
    }
}
