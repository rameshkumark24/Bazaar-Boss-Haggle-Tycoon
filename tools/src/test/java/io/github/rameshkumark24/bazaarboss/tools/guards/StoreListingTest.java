package io.github.rameshkumark24.bazaarboss.tools.guards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.utils.JsonReader;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Google Play's listing keeps PRD CR7's promises, and Play's own limits (read 2027-01-01): the text in docs/store is
 * what the owner pastes, and the pictures are what they upload.
 */
class StoreListingTest {

    private static final Path STORE = Repo.root().resolve("docs/store");
    private static final Path PICTURES = STORE.resolve("pictures");
    /** CR7's own list: a claim the game can't make, or one Play refuses. */
    private static final String[] NEVER = {"no ads", "ad-free", "earn", "earns", "earning", "win cash", "approved",
            "registered", "#1", "best"};
    private static final String NO_REAL_MONEY = "No real money is used";
    /** A PNG's colour types: 2 has no alpha, 6 has. */
    private static final int RGB = 2;
    private static final int RGBA = 6;

    @Test
    void cr7_everyTextFitsItsField() {
        assertEquals("Bazaar Boss: Haggle Tycoon", text("title"));
        fits("title", 30);
        fits("short-description", 80);
        fits("full-description", 4_000);
        fits("release-notes", 500);
    }

    @Test
    void cr7_noTextMakesAClaimItMustNot() {
        for (String name : new String[] {"title", "short-description", "full-description", "release-notes"}) {
            for (String word : NEVER) {
                assertFalse(says(text(name), word), name + " says \"" + word + "\" (PRD CR7)");
            }
        }
        assertTrue(says(text("full-description"), "no forced ads"), "CR7: the promise is \"no forced ads\"");
        assertTrue(says(text("full-description"), NO_REAL_MONEY), "CR1: game money only");
    }

    /**
     * CR2: the words the validator keeps out of the game stay out of its listing too. "Real money" passes only in the
     * sentence that says there is none, as in the game (content/banned/allowed.txt).
     */
    @Test
    void cr2_noTextHasAWordTheGameNeverSays() {
        List<String> banned = Repo.read(Repo.root().resolve("content/banned/never.txt")).lines()
                .map(String::trim).filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .collect(Collectors.toList());
        assertTrue(banned.size() > 20, "never.txt should have its list, found " + banned.size());
        for (String name : new String[] {"title", "short-description", "full-description", "release-notes"}) {
            String text = text(name).replace(NO_REAL_MONEY, "");
            for (String word : banned) {
                assertFalse(says(text, word), name + " says \"" + word + "\" (content/banned/never.txt)");
            }
        }
    }

    /** The listing's numbers are the content's: a changed count stops here. */
    @Test
    void cr7_theNumbersAreTheGames() {
        String full = text("full-description");
        assertEquals(40, new JsonReader().parse(content("items")).get("items").size);
        assertTrue(full.contains("40 kinds of item"), full);
        assertEquals(2, new JsonReader().parse(content("rivals")).get("rivals").size);
        assertTrue(full.contains("two rival dealers"), full);
        assertEquals(5, new JsonReader().parse(content("customers")).get("personalities").size);
        assertTrue(full.contains("five kinds of customer"), full);
    }

    @Test
    void thePicturesAreTheSizesPlayAsksFor() throws IOException {
        picture("icon-512.png", 512, 512, RGBA, 1_024 * 1_024);
        picture("feature-1024x500.png", 1_024, 500, RGB, 15 * 1_024 * 1_024);
        List<String> shots;
        try (Stream<Path> all = Files.list(PICTURES)) {
            shots = all.map(file -> file.getFileName().toString()).filter(name -> name.startsWith("screenshot-"))
                    .collect(Collectors.toList());
        }
        assertTrue(shots.size() >= 3 && shots.size() <= 8, "Play asks a game for 3 to 8 in 9:16: " + shots);
        for (String shot : shots) {
            picture(shot, 1_080, 1_920, RGB, 8 * 1_024 * 1_024);
        }
    }

    private static void picture(String name, int width, int height, int colourType, long maxBytes) throws IOException {
        Path file = PICTURES.resolve(name);
        assertTrue(Files.size(file) <= maxBytes, name + " is " + Files.size(file) + " bytes");
        try (DataInputStream png = new DataInputStream(Files.newInputStream(file))) {
            png.readFully(new byte[16]);   // the signature, then the first chunk's length and its name, IHDR
            assertEquals(width, png.readInt(), name + "'s width");
            assertEquals(height, png.readInt(), name + "'s height");
            assertEquals(8, png.readUnsignedByte(), name + "'s bits a channel");
            assertEquals(colourType, png.readUnsignedByte(), name + "'s colour type");
        }
    }

    private static void fits(String name, int most) {
        String text = text(name);
        assertFalse(text.isEmpty(), name);
        assertTrue(text.length() <= most, name + " has " + text.length() + " characters; Play takes " + most);
    }

    private static boolean says(String text, String phrase) {
        return Pattern.compile("(?<!\\w)" + Pattern.quote(phrase) + "(?!\\w)",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(text).find();
    }

    private static String text(String name) {
        return Repo.read(STORE.resolve(name + ".txt")).replace("\r\n", "\n").trim();
    }

    private static String content(String name) {
        return Repo.read(Repo.root().resolve("content/" + name + ".json"));
    }
}
