package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.ReputationTuning;
import io.github.rameshkumark24.bazaarboss.logic.day.KanakkuView;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.BadFaith;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/** DR22, Q5: selling a fake you didn't know was one costs a third of bad faith's, as its buyer finds out that evening. */
class Dr22AnUnknowingSaleCostsAThirdTest {

    private static final ReputationTuning NUMBERS = Packs.slice().tuning().reputation();

    @Test
    void aThird_andAtLeastOne() {
        assertEquals(-1, NUMBERS.foundOut(), "a third of " + NUMBERS.badFaith());
        assertEquals(-4, new ReputationTuning(50, 1, -12, 25, 3_000).foundOut());
        assertEquals(-1, new ReputationTuning(50, 1, -1, 25, 3_000).foundOut(), "never nothing");
    }

    @Test
    void onlyAMissedFake_soldAboveItsScrapValue_counts() {
        assertTrue(BadFaith.soldUnknownFake(true, false, 150, 151));
        assertFalse(BadFaith.soldUnknownFake(true, false, 150, 150), "worth it either way");
        assertFalse(BadFaith.soldUnknownFake(true, true, 150, 900), "known: that's bad faith itself (DR22)");
        assertFalse(BadFaith.soldUnknownFake(false, false, 150, 900), "genuine");
    }

    /** Nothing says so at the sale; the evening does, once, with its cost and its Lesson. */
    @Test
    void theBuyerFindsOutByTheEvening_notAtTheSale() {
        RecordingSink sink = new RecordingSink();
        Game game = sellingAMissedFake(sink);
        int before = Play.state(sink).player().reputation();

        DealResult sale = game.haggle().accept(game.turn()).view().deal();
        assertEquals(NUMBERS.fairDeal(), sale.reputationDelta(), "the sale looks like any other");
        assertFalse(sale.knownFake());

        game.haggle().continueToNext(game.turn());
        if (game.stall().current().trading()) {
            game.stall().closeForTheDay(game.turn());
        }
        GameState evening = Play.state(sink);
        assertEquals(before + NUMBERS.fairDeal() + NUMBERS.foundOut(), evening.player().reputation());
        KanakkuView kanakku = game.day().current().kanakku();
        assertEquals(NUMBERS.foundOut(), kanakku.foundOutChange());
        assertTrue(kanakku.deals().get(kanakku.deals().size() - 1).foundOut());
        assertTrue(kanakku.lessonLineIds().contains(LineId.EVENING_FOUND_OUT));

        game.stall().startNextDay(game.turn());
        assertEquals(evening.player().reputation(), Play.state(sink).player().reputation(), "once");
    }

    /** A game whose buyer is haggling for an item that's a fake nobody has inspected. */
    private static Game sellingAMissedFake(RecordingSink after) {
        for (long seed = 1; seed <= 40; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Saves.newGame(seed, sink);
            if (!Play.untilABuyer(game, sink, 12)) {
                continue;
            }
            long wanted = Play.haggling(sink).wantsItemId();
            ItemDef item = Packs.slice().item(Play.state(sink).godown().item(wanted).itemDefId());
            if (Play.state(sink).godown().item(wanted).fake()
                    || game.haggle().current().haggle().priceOnTable() <= item.scrapValue()) {
                continue;
            }
            String genuine = "(\"id\":" + wanted + ",\"itemDefId\":\"" + item.id()
                    + "\",\"condition\":\\d,\"giveawayClueId\":)null";
            return Play.edited(sink, after, json -> json.replaceFirst(genuine, "$1\"" + item.clues().get(0).id() + "\""));
        }
        throw new AssertionError("no buyer in 40 seeds");
    }
}
