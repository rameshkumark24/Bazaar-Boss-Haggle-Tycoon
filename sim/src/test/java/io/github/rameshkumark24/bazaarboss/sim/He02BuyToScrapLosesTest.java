package io.github.rameshkumark24.bazaarboss.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.Habits;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** HE-2: buying from sellers only to scrap loses money, on every item, with the game's own content (Phase 18). */
class He02BuyToScrapLosesTest {

    private static BuyToScrap result;

    @BeforeAll
    static void buyAndScrap() throws IOException, ContentFormatException {
        ContentPack pack = ContentPackReader.fromSources(read("content/items.json"), read("content/customers.json"),
                read("content/rivals.json"), read("content/teasers.json"), read("content/specials.json"),
                read("content/market.json"), read("content/tuning.json"));
        result = BuyToScrap.run(pack, BotTournament.SEEDS);
    }

    @Test
    void he02_everyWayOfBuying_losesOnEveryItem() {
        assertEquals(Habits.ALL.size() + 1, result.rows().size());
        for (BuyToScrap.Row row : result.rows()) {
            assertTrue(row.bought > 0, row.bot + " bought nothing, so it proves nothing");
            assertTrue(row.bestItem < 0, row.bot + " made " + row.bestItem + " on an item");
            assertTrue(row.result() < 0, row.bot);
        }
        assertTrue(result.loses());
    }

    /** Nobody buys below a seller's walk-away price (DR8), so the last row is the best any player could do. */
    @Test
    void theBotAtTheLine_isTheHardestCase() {
        BuyToScrap.Row line = result.rows().get(result.rows().size() - 1);
        assertEquals(BuyToScrap.AT_THE_LINE, line.bot);
        for (BuyToScrap.Row row : result.rows()) {
            assertTrue(row.bestItem <= line.bestItem, row.bot);
        }
    }

    /** The committed report is today's: rerun `./gradlew sim:run` after changing the rules or the numbers. */
    @Test
    void theCommittedReportIsTodays() throws IOException {
        assertEquals(result.csv(), read("sim/reports/buy-to-scrap.csv").replace("\r\n", "\n"),
                "sim/reports/buy-to-scrap.csv is stale: run ./gradlew sim:run");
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
