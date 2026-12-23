package io.github.rameshkumark24.bazaarboss.core.settings;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Credits & licences' content (F16 AC3; Phase 22): what the app is made with, then each licence whole. The build writes
 * it from content/licences and checks every character and every shipped library (tools.content.Licences). Names and
 * licences are shown as their owners wrote them, in every voice, so they aren't lines of strings.csv.
 */
public final class Credits {

    /** The built file, inside assets/. */
    public static final String FILE = "licences/credits.json";

    /** One font, icon set or library. */
    public static final class Entry {
        public final String name;
        public final String licence;
        /** Whose it is: the copyright line where the licence asks for it. */
        public final String by;

        Entry(String name, String licence, String by) {
            this.name = name;
            this.licence = licence;
            this.by = by;
        }
    }

    /** One licence, or the notices a library carries: every word, a paragraph each. */
    public static final class Text {
        public final String title;
        public final List<String> paragraphs;

        Text(String title, List<String> paragraphs) {
            this.title = title;
            this.paragraphs = Collections.unmodifiableList(paragraphs);
        }
    }

    public final List<Entry> entries;
    public final List<Text> texts;

    private Credits(List<Entry> entries, List<Text> texts) {
        this.entries = Collections.unmodifiableList(entries);
        this.texts = Collections.unmodifiableList(texts);
    }

    /** The built file's JSON. */
    public static Credits read(String json) {
        JsonValue file = new JsonReader().parse(json);
        List<Entry> entries = new ArrayList<>();
        for (JsonValue entry : file.require("entries")) {
            entries.add(new Entry(entry.getString("name"), entry.getString("licence"), entry.getString("by")));
        }
        List<Text> texts = new ArrayList<>();
        for (JsonValue text : file.require("texts")) {
            texts.add(new Text(text.getString("title"), Arrays.asList(text.require("paragraphs").asStringArray())));
        }
        return new Credits(entries, texts);
    }
}
