package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.haggle.VisitFactory;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * What it's worth (PRD F2 AC2, AC5; Phase 12a): the haggle shows the item's market price, its worth in its
 * condition, and the result says which side of it the price fell. Never the walk-away price (DR7).
 */
class DealAgainstTheMarketTest {

    private static final ContentPack PACK = Saves.pack();

    @Test
    void buying_theHaggleShowsTheSellersItemAtItsWorth_andTheResultComparesThePrice() {
        for (long seed = 1; seed <= 30; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            Visit seller = Play.haggling(sink);
            long worth = VisitFactory.worth(PACK.item(seller.itemDefId()), seller.brings().condition(),
                    PACK.tuning());
            HaggleView view = game.haggle().current().haggle();
            assertEquals(worth, view.marketPrice(), "seed " + seed);
            DealResult deal = game.haggle().accept(game.turn()).view().deal();
            assertTrue(deal.bought());
            assertEquals(worth, deal.marketPrice());
            assertEquals(worth - deal.price(), deal.marketGain(), "below the market is the buyer's gain");
            assertEquals(worth, last(Play.state(sink)).marketPrice(), "the deal keeps it, for the result");
        }
    }

    @Test
    void selling_theHaggleShowsYourItemAtItsWorth_andTheResultComparesThePrice() {
        for (long seed = 1; seed <= 30; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            assertTrue(Play.untilABuyer(game, sink, 30), "seed " + seed);
            Visit buyer = Play.haggling(sink);
            OwnedItem item = Play.state(sink).godown().find(buyer.wantsItemId());
            long worth = VisitFactory.worth(PACK.item(item.itemDefId()), item.condition(), PACK.tuning());
            assertEquals(worth, game.haggle().current().haggle().marketPrice(), "seed " + seed);
            DealResult deal = game.haggle().accept(game.turn()).view().deal();
            assertFalse(deal.bought());
            assertEquals(worth, deal.marketPrice(), "the sold item's worth, though it has left the godown");
            assertEquals(deal.price() - worth, deal.marketGain(), "above the market is the seller's gain");
        }
    }

    private static DealRecord last(GameState state) {
        List<DealRecord> deals = state.day().deals();
        return deals.get(deals.size() - 1);
    }
}
