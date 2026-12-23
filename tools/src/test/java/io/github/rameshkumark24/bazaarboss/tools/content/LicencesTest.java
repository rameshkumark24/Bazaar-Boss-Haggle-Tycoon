package io.github.rameshkumark24.bazaarboss.tools.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Credits & licences as built (F16 AC3; Phase 22): every licence text whole, in the font's characters. */
class LicencesTest {

    private static final Path CONTENT = Paths.get(System.getProperty("repo.root"), "content");

    @Test
    void theRepositorysCredits_nameEachFont_andHoldEachLicenceWhole() throws IOException {
        Problems problems = new Problems();
        JsonValue built = new JsonReader().parse(Licences.build(CONTENT, ContentValidator.bakedFont(), problems));
        assertEquals("", problems.toString());
        String entries = built.get("entries").toString();
        for (String font : new String[] {"Roboto", "Rozha One", "Material Symbols", "libGDX"}) {
            assertTrue(entries.contains(font), font);
        }
        assertEquals(3, built.get("texts").size);
        String[] files = {"fonts/OFL-Roboto.txt", "fonts/LICENSE-MaterialSymbols.txt", "licences/libgdx-notices.txt"};
        for (int i = 0; i < files.length; i++) {
            String source = new String(Files.readAllBytes(CONTENT.resolve(files[i])), StandardCharsets.UTF_8);
            assertEquals(words(source), words(String.join(" ", built.get("texts").get(i).get("paragraphs")
                    .asStringArray())), files[i] + ": every word, in order");
        }
    }

    /** The OFL travels with each font's own copyright line: Rozha One's is its entry, Roboto's opens the text. */
    @Test
    void eachFontsCopyrightLine_isShown() throws IOException {
        String built = Licences.build(CONTENT, ContentValidator.bakedFont(), new Problems());
        for (String font : new String[] {"Roboto", "RozhaOne"}) {
            String copyright = new String(Files.readAllBytes(CONTENT.resolve("fonts/OFL-" + font + ".txt")),
                    StandardCharsets.UTF_8).split("\r?\n")[0];
            assertTrue(built.contains(copyright), copyright);
        }
    }

    @Test
    void hardWrappedLines_becomeParagraphs_andAHeadingStaysItsOwn() {
        assertEquals(Arrays.asList("PREAMBLE", "The goals of the licence are two.", "THE FONT IS PROVIDED \"AS IS\", "
                + "WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED."), Licences.paragraphs("-----------\nPREAMBLE\r\nThe "
                + "goals of\n   the licence are two.\n\n\nTHE FONT IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND,\n"
                + "EXPRESS OR IMPLIED.\n"));
    }

    @Test
    void aCharacterTheFontLacks_orAnEmptyText_stopsTheBuild(@TempDir Path content) throws IOException {
        Files.createDirectories(content.resolve("licences"));
        write(content, "credits.json", "{\"entries\":[{\"name\":\"A font\",\"licence\":\"OFL\",\"by\":\"\"}],"
                + "\"texts\":[{\"title\":\"One\",\"file\":\"one.txt\"},{\"title\":\"Two\",\"file\":\"two.txt\"}]}");
        write(content, "one.txt", "Copyright © 2020");
        write(content, "two.txt", "\n");
        Problems problems = new Problems();
        assertNull(Licences.build(content, ContentValidator.bakedFont(), problems));
        assertTrue(problems.toString().contains("A font: has no by"), problems.toString());
        assertTrue(problems.toString().contains("one.txt: the font has no “©”"), problems.toString());
        assertTrue(problems.toString().contains("two.txt: has no text"), problems.toString());
    }

    private static void write(Path content, String file, String text) throws IOException {
        Files.write(content.resolve("licences").resolve(file), text.getBytes(StandardCharsets.UTF_8));
    }

    private static String words(String text) {
        return text.replaceAll("-{3,}", " ").trim().replaceAll("\\s+", " ");
    }
}
