package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import org.junit.jupiter.api.Test;

/** F3 AC2 on screen: a returning regular's first line names the item of the last deal, whole, in every voice. */
class RegularsWordsTest {

    @Test
    void f03_aRegularsFirstLine_namesTheItemOfTheLastDeal() {
        HaggleView view = aRegularReturns();
        for (Voice voice : Voice.values()) {
            Content.useVoice(voice);
            String said = HaggleMiddle.said(view, view.offers().get(0));
            assertFalse(said.contains("{"), voice + ": " + said);
            assertTrue(said.contains(Strings.text(view.rememberedItemLineId())), voice + ": " + said);
        }
        Content.useVoice(Voice.ENGLISH);
        assertTrue(HaggleMiddle.whoLine(view.buying(), view.customerLineId()).startsWith("Regular "));
    }

    /** The first haggle, in some game, with a regular the player has dealt with before. */
    private static HaggleView aRegularReturns() {
        for (long seed = 1; seed <= 40; seed++) {
            Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> { }, seed, 1);
            for (int step = 0; step < 400; step++) {
                if (game.haggling()) {
                    HaggleView view = game.haggle().current().haggle();
                    if (view != null && view.rememberedItemLineId() != null) {
                        return view;
                    }
                    if (view == null) {
                        game.haggle().continueToNext(game.turn());
                    } else if (!view.acceptAvailable() || !game.haggle().accept(game.turn()).isOk()) {
                        game.haggle().walkAway(game.turn());
                    }
                } else if (game.kanakkuOpen()) {
                    game.day().close(game.turn());
                } else if (game.stall().current().evening()) {
                    game.stall().startNextDay(game.turn());
                } else if (game.stall().current().morning()) {
                    game.stall().openStall(game.turn());
                } else {
                    game.stall().serve(game.turn(), game.stall().current().waiting().get(0).visitId());
                }
            }
        }
        throw new AssertionError("no regular came back in 40 games");
    }
}
