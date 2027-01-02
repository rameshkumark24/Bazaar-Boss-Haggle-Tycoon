package io.github.rameshkumark24.bazaarboss.sim;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleStep;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

/**
 * F2 AC14 over whole games, with every item, customer and regular the game has: the slider never starts at a price that
 * loses against the market (BUILD-PLAN K54), but for the two exceptions the PRD names.
 */
class F2Ac14FirstOfferTest {

    private static final int DAYS = 40;

    private int starts;
    private int onePatience;
    private int loved;

    @Test
    void f2_ac14_theFirstOfferNeverLosesAgainstTheMarket() throws IOException, ContentFormatException {
        ContentPack pack = ContentPackReader.fromSources(read("content/items.json"), read("content/customers.json"),
                read("content/rivals.json"), read("content/teasers.json"), read("content/specials.json"),
                read("content/market.json"), read("content/tuning.json"));
        for (Haggler haggler : Haggler.all(pack)) {
            SimulatedPlayer.play(pack, haggler, SimulatedPlayer.Purse.CAREFUL, 1, DAYS, this::check);
            SimulatedPlayer.play(pack, haggler, SimulatedPlayer.Purse.WASTEFUL, 2, DAYS, this::check);
        }
        assertTrue(starts > 5_000, "haggles seen at their first offer: " + starts);
        assertTrue(onePatience > 0, "a rushed customer with patience for one offer");
        assertTrue(loved * 50 < starts, "a collector's loved item is rare: " + loved + " of " + starts);
    }

    private void check(HaggleStep step) {
        HaggleView view = step.haggle();
        if (view == null || !view.offerAvailable()
                || view.offers().stream().anyMatch(HaggleView.Line::byPlayer)) {
            return;
        }
        starts++;
        long start = view.startingOffer();
        String where = view.customerLineId() + ", " + view.itemDefId() + ": " + start + " against "
                + view.marketPrice();
        if (view.patience() <= 1) {
            onePatience++;
        } else if (view.buying() && start > view.marketPrice()) {
            assertTrue(view.lowball(view.marketPrice()), where);
            loved++;
        } else {
            assertTrue(view.buying() || start >= view.marketPrice(), where);
        }
    }

    private static String read(String file) throws IOException {
        String root = System.getProperty("repo.root");
        if (root == null) {
            throw new IllegalStateException("repo.root isn't set: run the tests through Gradle");
        }
        return new String(Files.readAllBytes(Paths.get(root, file)), StandardCharsets.UTF_8);
    }
}
