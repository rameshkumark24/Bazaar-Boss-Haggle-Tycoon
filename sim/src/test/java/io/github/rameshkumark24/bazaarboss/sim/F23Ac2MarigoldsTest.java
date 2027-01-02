package io.github.rameshkumark24.bazaarboss.sim;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Marigolds;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/**
 * F23 AC2 over whole games: the marigolds tell a good bargain from an easy one. A player who reads each customer gets
 * two or three on most deals and hardly ever none; one who plays everyone the same way mostly gets one.
 */
class F23Ac2MarigoldsTest {

    private static final int DAYS = 40;
    private static final int GAMES = 4;

    @Test
    void f23_ac2_readingEachCustomerEarnsMore() throws IOException, ContentFormatException {
        ContentPack pack = ContentPackReader.fromSources(read("content/items.json"), read("content/customers.json"),
                read("content/rivals.json"), read("content/teasers.json"), read("content/specials.json"),
                read("content/market.json"), read("content/tuning.json"));
        int[] reader = null;
        int[] every = new int[Marigolds.MOST + 1];
        double bestOfTheRest = 0;
        for (Haggler haggler : Haggler.all(pack)) {
            int[] deals = deals(pack, haggler);
            for (int n = 0; n < deals.length; n++) {
                every[n] += deals[n];
            }
            if (haggler.id().equals("reader")) {
                reader = deals;
            } else {
                bestOfTheRest = Math.max(bestOfTheRest, average(deals));
            }
        }
        assertTrue(Arrays.stream(every).allMatch(n -> n > 0), "a number never comes up: " + Arrays.toString(every));
        assertTrue(reader != null && reader[0] * 50 <= Arrays.stream(reader).sum(),
                "reading each customer still earns none: " + Arrays.toString(reader));
        assertTrue(reader[2] + reader[3] > reader[0] + reader[1],
                "reading each customer should earn two or three most of the time: " + Arrays.toString(reader));
        assertTrue(average(reader) > bestOfTheRest,
                "the reader averages " + average(reader) + ", another player " + bestOfTheRest);
    }

    /** How many of this player's deals got each number of marigolds. */
    private static int[] deals(ContentPack pack, Haggler haggler) {
        int[] deals = new int[Marigolds.MOST + 1];
        for (int seed = 1; seed <= GAMES; seed++) {
            SimulatedPlayer.play(pack, haggler, SimulatedPlayer.Purse.CAREFUL, seed, DAYS, step -> {
                if (step.deal() != null) {
                    deals[step.deal().marigolds()]++;
                }
            });
        }
        return deals;
    }

    private static double average(int[] deals) {
        double sum = 0;
        for (int n = 0; n < deals.length; n++) {
            sum += n * deals[n];
        }
        return sum / Arrays.stream(deals).sum();
    }

    private static String read(String file) throws IOException {
        String root = System.getProperty("repo.root");
        if (root == null) {
            throw new IllegalStateException("repo.root isn't set: run the tests through Gradle");
        }
        return new String(Files.readAllBytes(Paths.get(root, file)), StandardCharsets.UTF_8);
    }
}
