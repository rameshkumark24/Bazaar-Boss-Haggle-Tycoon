package io.github.rameshkumark24.bazaarboss.tools.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * DR24: a character calls the player "boss", never "sir" or "madam", in every voice, because the game doesn't
 * know who's playing. Every line in strings.csv is read, its note included: a note quotes lines too.
 */
class Dr24BossNeverSirTest {

    private static final Path STRINGS = Paths.get(System.getProperty("repo.root"), "content", "strings.csv");
    private static final Pattern A_GUESS = Pattern.compile(
            "\\b(sir|saar|sirji|madam|ma['’]?am|sahab|saheb|memsahab)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private static List<String> guessesIn(List<String> lines) {
        List<String> found = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Matcher guess = A_GUESS.matcher(lines.get(i));
            while (guess.find()) {
                found.add("strings.csv line " + (i + 1) + ": " + guess.group());
            }
        }
        return found;
    }

    @Test
    void noLineGuessesWhoThePlayerIs() throws IOException {
        List<String> lines = Files.readAllLines(STRINGS, StandardCharsets.UTF_8);
        assertEquals(Collections.emptyList(), guessesIn(lines));
        assertTrue(lines.stream().anyMatch(line -> line.contains("boss")), "the lines do call the player boss");
    }

    @Test
    void aGuessIsFoundInAnyVoice() {
        assertEquals(List.of("strings.csv line 1: sir", "strings.csv line 2: Saar"),
                guessesIn(List.of("offer.m,\"For you, sir.\"", "offer.f,\"Vaanga Saar!\"", "item,\"Sirens and a sari\"")));
    }
}
