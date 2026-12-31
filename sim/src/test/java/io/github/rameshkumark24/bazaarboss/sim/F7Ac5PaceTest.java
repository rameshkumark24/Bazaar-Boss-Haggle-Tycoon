package io.github.rameshkumark24.bazaarboss.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** F7 AC5 and Q9, with the game's own content: the shop comes when the PRD promises it, and the prediction is written down. */
class F7Ac5PaceTest {

    private static Pace pace;

    @BeforeAll
    static void playToTheShop() throws IOException, ContentFormatException {
        ContentPack pack = ContentPackReader.fromSources(read("content/items.json"), read("content/customers.json"),
                read("content/rivals.json"), read("content/teasers.json"), read("content/specials.json"),
                read("content/market.json"), read("content/tuning.json"));
        pace = Pace.run(pack, Pace.GAMES, MarketDays.DAYS);
    }

    /** K31: a careful player who closes deals has the shop after 30 to 45 minutes of play, and every one gets there. */
    @Test
    void f7_ac5_theShopComesInHalfAnHourToThreeQuarters() {
        assertTrue(pace.holds(), pace.verdict());
    }

    /** MS-5: Check 3's prediction is the committed report, so it can't move without a commit that says so. */
    @Test
    void ms5_theCommittedPredictionIsTodays() throws IOException {
        assertEquals(pace.csv(), read("sim/reports/pace.csv").replace("\r\n", "\n"),
                "sim/reports/pace.csv is stale: run ./gradlew sim:run");
    }

    @Test
    void aPercentileIsTheLowerOfTwo() {
        assertEquals(0, SimulatedPlayer.percentile(Collections.emptyList(), 25), "none");
        assertEquals(20, SimulatedPlayer.percentile(Arrays.asList(40L, 10L, 30L, 20L), 50));
        assertEquals(10, SimulatedPlayer.percentile(Arrays.asList(40L, 10L, 30L, 20L), 25));
        assertEquals(30, SimulatedPlayer.percentile(Arrays.asList(40L, 10L, 30L, 20L), 75));
    }

    private static String read(String file) throws IOException {
        String root = System.getProperty("repo.root");
        if (root == null) {
            throw new IllegalStateException("repo.root isn't set: run the tests through Gradle");
        }
        return new String(Files.readAllBytes(Paths.get(root, file)), StandardCharsets.UTF_8);
    }
}
