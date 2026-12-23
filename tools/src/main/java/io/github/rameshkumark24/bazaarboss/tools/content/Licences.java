package io.github.rameshkumark24.bazaarboss.tools.content;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Credits & licences (PRD F16 AC3; Phase 22): content/licences/credits.json lists every font, icon set and library the
 * app ships, and names the licence texts to show in full. This checks it, then writes assets/licences/credits.json,
 * where each text is paragraphs a phone can wrap: the files break their lines at 80 characters. No word is changed.
 */
public final class Licences {

    static final String FOLDER = "licences";
    static final String FILE = "credits.json";
    /** A capitals line opening a block is a heading up to this long: "PREAMBLE", not a warranty's first line. */
    private static final int HEADING = 40;

    private Licences() {
    }

    /**
     * The built file's JSON, or null when a problem stops it.
     *
     * @param content content/
     * @param font the characters the baked font has
     */
    static String build(Path content, Set<Integer> font, Problems problems) throws IOException {
        Path folder = content.resolve(FOLDER);
        JsonValue source = read(folder);
        JsonValue built = new JsonValue(JsonValue.ValueType.object);
        JsonValue entries = new JsonValue(JsonValue.ValueType.array);
        for (JsonValue entry : source.require("entries")) {
            JsonValue row = new JsonValue(JsonValue.ValueType.object);
            for (String field : new String[] {"name", "licence", "by"}) {
                String text = entry.getString(field, "");
                if (text.isEmpty()) {
                    problems.error(FILE + ", " + entry.getString("name", "an entry"), "has no " + field);
                }
                checkFont(text, font, FILE + ", " + entry.getString("name", "an entry"), problems);
                row.addChild(field, new JsonValue(text));
            }
            entries.addChild(row);
        }
        JsonValue texts = new JsonValue(JsonValue.ValueType.array);
        for (JsonValue text : source.require("texts")) {
            String file = text.getString("file");
            JsonValue paragraphs = new JsonValue(JsonValue.ValueType.array);
            for (String paragraph : paragraphs(Files.readAllBytes(folder.resolve(file).normalize()), file, problems)) {
                checkFont(paragraph, font, file, problems);
                paragraphs.addChild(new JsonValue(paragraph));
            }
            if (paragraphs.isEmpty()) {
                problems.error(file, "has no text: the licence must be shown in full (F16 AC3)");
            }
            JsonValue one = new JsonValue(JsonValue.ValueType.object);
            one.addChild("title", new JsonValue(text.getString("title")));
            one.addChild("paragraphs", paragraphs);
            texts.addChild(one);
        }
        built.addChild("entries", entries);
        built.addChild("texts", texts);
        return problems.hasErrors() ? null : built.toJson(JsonWriter.OutputType.json);
    }

    /** The start of each shipped library's group that the credits cover: "androidx.", "org.jspecify". */
    public static List<String> covered(Path content) throws IOException {
        List<String> groups = new ArrayList<>();
        for (JsonValue entry : read(content.resolve(FOLDER)).require("entries")) {
            JsonValue covers = entry.get("covers");
            for (JsonValue group = covers == null ? null : covers.child; group != null; group = group.next) {
                groups.add(group.asString());
            }
        }
        return groups;
    }

    private static JsonValue read(Path folder) throws IOException {
        return new JsonReader().parse(new String(Files.readAllBytes(folder.resolve(FILE)), StandardCharsets.UTF_8));
    }

    private static List<String> paragraphs(byte[] bytes, String file, Problems problems) {
        String text = TextFiles.decode(bytes, file, problems);
        return text == null ? new ArrayList<>() : paragraphs(text);
    }

    /** The text's blocks, each on one line, without the rules of dashes between them. */
    static List<String> paragraphs(String text) {
        List<String> paragraphs = new ArrayList<>();
        StringBuilder block = new StringBuilder();
        for (String raw : text.split("\r?\n", -1)) {
            String line = raw.trim();
            boolean rule = line.matches("-{3,}");
            boolean heading = !line.isEmpty() && block.length() == 0 && line.length() <= HEADING
                    && line.matches("[A-Z &,]+");
            if (line.isEmpty() || rule || heading) {
                if (block.length() > 0) {
                    paragraphs.add(block.toString());
                    block.setLength(0);
                }
                if (heading) {
                    paragraphs.add(line);
                }
                continue;
            }
            block.append(block.length() == 0 ? "" : " ").append(line);
        }
        if (block.length() > 0) {
            paragraphs.add(block.toString());
        }
        return paragraphs;
    }

    /** A character the font lacks would draw as nothing, in a text that must be shown whole. */
    private static void checkFont(String text, Set<Integer> font, String where, Problems problems) {
        text.codePoints().filter(c -> !font.contains(c)).distinct().forEach(c -> problems.error(where,
                "the font has no “" + new String(Character.toChars(c)) + "”"));
    }
}
