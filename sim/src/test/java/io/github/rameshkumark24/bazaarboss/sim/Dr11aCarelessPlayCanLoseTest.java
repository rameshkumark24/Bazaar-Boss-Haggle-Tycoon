package io.github.rameshkumark24.bazaarboss.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/**
 * DR11a's gate, beside DR11's (PRD F2 AC12; Phase 12a): over the real content, careless play can lose the deal.
 * The only habits that close every deal with every personality are the two that take the customer's own price:
 * {@code honest} takes the first one, and {@code last-price-first} the firm one. Every other habit loses at
 * least one customer somewhere: creeping, splitting, a quick push or an insult can make a customer walk.
 */
class Dr11aCarelessPlayCanLoseTest {

    @Test
    void dr11a_onlyTakingTheCustomersOwnPriceClosesEveryDeal() throws IOException, ContentFormatException {
        ContentPack pack = ContentPackReader.fromSources(read("content/items.json"), read("content/customers.json"),
                read("content/rivals.json"), read("content/teasers.json"), read("content/specials.json"),
                read("content/market.json"), read("content/tuning.json"));
        TournamentResult full = BotTournament.run(pack, BotTournament.SEEDS);
        assertEquals(Arrays.asList("honest", "last-price-first"), full.alwaysCloses(), "\n" + full.csv());
    }

    private static String read(String file) throws IOException {
        String root = System.getProperty("repo.root");
        if (root == null) {
            throw new IllegalStateException("repo.root isn't set: run the tests through Gradle");
        }
        return new String(Files.readAllBytes(Paths.get(root, file)), StandardCharsets.UTF_8);
    }
}
