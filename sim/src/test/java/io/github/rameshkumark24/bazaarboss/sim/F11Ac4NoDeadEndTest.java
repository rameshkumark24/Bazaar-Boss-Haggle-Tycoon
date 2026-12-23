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

/**
 * F11 AC4 and DR4, with the game's own content: thousands of whole market days, every habit with every way with money,
 * and nobody is ever left with nothing to do (Phase 20). And K26: every morning's lot finds a bidder. And F7 AC5: the
 * shop comes when the PRD promises it (K31).
 */
class F11Ac4NoDeadEndTest {

    private static MarketDays market;
    private static LotPrices lots;

    @BeforeAll
    static void playTheDays() throws IOException, ContentFormatException {
        ContentPack pack = ContentPackReader.fromSources(read("content/items.json"), read("content/customers.json"),
                read("content/rivals.json"), read("content/teasers.json"), read("content/specials.json"),
                read("content/market.json"), read("content/tuning.json"));
        market = MarketDays.run(pack, MarketDays.GAMES, MarketDays.DAYS);
        lots = LotPrices.run(pack, LotPrices.LOTS);
    }

    @Test
    void f11_ac4_noGameReachesADeadEnd() {
        assertEquals((Habits.ALL.size() + 1) * SimulatedPlayer.Purse.values().length, market.rows().size());
        for (MarketDays.Row row : market.rows()) {
            String who = row.purse.id() + " " + row.haggler;
            assertEquals(0, row.deadEnds, who);
            assertEquals(MarketDays.GAMES * MarketDays.DAYS, row.days, who + " played every day");
        }
        assertTrue(market.noDeadEnd());
    }

    /** The wasteful go broke again and again, with a loan open too, so the floor was tried and not only passed by. */
    @Test
    void theFloorIsReallyTried() {
        int broke = 0;
        int loans = 0;
        int added = 0;
        int cheapDays = 0;
        for (MarketDays.Row row : market.rows()) {
            broke += row.timesBroke;
            loans += row.loans;
            added += row.addedToLoans;
            cheapDays += row.cheapSellerDays;
        }
        assertTrue(broke > 100, "broke only " + broke + " times");
        assertTrue(loans > 100, "only " + loans + " loans");
        assertTrue(added > 10, "with a loan open and nothing left (K10), only " + added + " times");
        assertTrue(cheapDays > 100, "only " + cheapDays + " cheap-seller days");
    }

    /** F7 AC5 and Q9 (K31): a careful player who closes deals has the shop after 30 to 45 minutes of play. */
    @Test
    void f7_ac5_theShopComesInHalfAnHourToThreeQuarters() {
        assertTrue(market.onPace(), market.paceVerdict());
    }

    /** K26: bidding never opens above what a rival could spend, so a lot is never left unsold. */
    @Test
    void k26_everyLotSells() {
        assertEquals(0, lots.unsold());
    }

    /** The committed reports are today's: rerun `./gradlew sim:run` after changing the rules or the numbers. */
    @Test
    void theCommittedReportsAreTodays() throws IOException {
        assertEquals(market.csv(), read("sim/reports/market-days.csv").replace("\r\n", "\n"),
                "sim/reports/market-days.csv is stale: run ./gradlew sim:run");
        assertEquals(lots.csv(), read("sim/reports/lot-prices.csv").replace("\r\n", "\n"),
                "sim/reports/lot-prices.csv is stale: run ./gradlew sim:run");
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
