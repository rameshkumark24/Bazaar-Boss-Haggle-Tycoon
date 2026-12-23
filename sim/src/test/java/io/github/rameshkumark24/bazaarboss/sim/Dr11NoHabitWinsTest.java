package io.github.rameshkumark24.bazaarboss.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * DR11's gate, in {@code check} (F3 AC1; HE-3): over the real content, every one of the seven habits loses to
 * at least one personality, and none makes the most against all five. And the committed report is what the
 * tournament makes today, so a change to the rules or the numbers can't leave it stale.
 */
class Dr11NoHabitWinsTest {

    private static ContentPack pack;
    private static TournamentResult full;

    @BeforeAll
    static void playTheCommittedTournament() throws IOException, ContentFormatException {
        pack = ContentPackReader.fromSources(read("content/items.json"), read("content/customers.json"),
                read("content/rivals.json"), read("content/teasers.json"), read("content/specials.json"),
                read("content/market.json"), read("content/tuning.json"));
        full = BotTournament.run(pack, BotTournament.SEEDS);
    }

    @Test
    void dr11_everyHabitLosesSomewhere_andNoneIsBestEverywhere() {
        assertTrue(full.unpunished().isEmpty(), "punished by no personality: " + full.unpunished() + "\n"
                + full.table());
        assertTrue(full.bestEverywhere().isEmpty(), "best against every personality: " + full.bestEverywhere());
        assertTrue(full.dr11Holds());
    }

    /** HE-3: all seven habits, against all five personalities. */
    @Test
    void theTournamentHasSevenBots_andEveryPersonality() {
        assertEquals(Arrays.asList("lowballer", "creeper", "splitter", "impatient", "honest", "walker",
                "last-price-first"), full.bots());
        assertEquals(Arrays.asList("emotional_seller", "tough_bargainer", "rushed_buyer", "collector",
                "con_artist"), full.personalities());
    }

    /** The committed report is today's: rerun `./gradlew sim:run` after changing the rules or the numbers. */
    @Test
    void theCommittedReportIsTodays() throws IOException {
        String committed = read("sim/reports/bot-tournament.csv").replace("\r\n", "\n");
        assertEquals(full.csv(), committed, "sim/reports/bot-tournament.csv is stale: run ./gradlew sim:run");
    }

    /** TRD §4.3: the same seeds give the same report, on every run and every machine. */
    @Test
    void theTournamentIsDeterministic() {
        assertEquals(BotTournament.run(pack, 200).csv(), BotTournament.run(pack, 200).csv());
    }

    private static String read(String file) throws IOException {
        String root = System.getProperty("repo.root");
        if (root == null) {
            throw new IllegalStateException("repo.root isn't set: run the tests through Gradle");
        }
        Path path = Paths.get(root, file);
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }
}
