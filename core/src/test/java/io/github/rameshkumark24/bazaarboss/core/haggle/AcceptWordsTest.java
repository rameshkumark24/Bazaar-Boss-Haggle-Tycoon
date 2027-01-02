package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * What Accept says under its price (F23 AC11; Phase 30i), against what the screen itself shows: the market price of
 * what's bought, and what the player paid for what they sell. Every kind of words comes up over these games.
 */
class AcceptWordsTest {

    private static final int GAMES = 150;
    private static final int STEPS = 120;

    private final Set<String> kinds = new TreeSet<>();

    @BeforeEach
    void english() {
        Content.useVoice(Voice.ENGLISH);
    }

    @Test
    void itSaysWhatTheirPriceGainsOrLoses_inWordsForEachKind() {
        for (long seed = 1; seed <= GAMES; seed++) {
            Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> { }, seed, 1);
            for (int step = 0; step < STEPS; step++) {
                HaggleView view = game.haggling() ? game.haggle().current().haggle() : null;
                if (view != null) {
                    assertEquals(words(view), HagglePanel.acceptWords(view), "seed " + seed + ", step " + step);
                }
                onward(game, view, seed % 2 == 0);
            }
        }
        // A found-out fake is never at its scrap value or under it: no seller goes that low (HE-2).
        Set<String> every = new TreeSet<>(Arrays.asList("too much", "saved", "market price", "profit",
                "loss", "no profit", "a fake, too much"));
        assertEquals(every, kinds);
    }

    /** Worked out from the haggle's own figures, and not from its gain. */
    private String words(HaggleView view) {
        long price = view.priceOnTable();
        long against = view.buying() ? view.marketPrice() : view.paid();
        String difference = IndianNumberFormat.rupees(Math.abs(price - against));
        if (!view.buying()) {
            kinds.add(price > against ? "profit" : price < against ? "loss" : "no profit");
            return price > against ? "+" + difference + " profit"
                    : price < against ? "−" + difference + " loss" : "No profit";
        }
        String fake = view.knownFake() ? "a fake, " : "";
        if (price == against) {
            kinds.add(fake + "market price");
            return "Market price";
        }
        kinds.add(fake + (price > against ? "too much" : "saved"));
        return difference + (price > against ? " too much" : " saved");
    }

    /** One step of a game: a look for clues if they're careful, offers while there are any, then whatever's left. */
    private static void onward(Game game, HaggleView view, boolean careful) {
        if (view != null) {
            boolean moved = careful && view.inspectAvailable() && game.haggle().inspect(game.turn()).isOk()
                    || view.offerAvailable() && game.haggle().offer(game.turn(), view.startingOffer()).isOk()
                    || view.acceptAvailable() && game.haggle().accept(game.turn()).isOk();
            assertTrue(moved || game.haggle().walkAway(game.turn()).isOk());
        } else if (game.haggling()) {
            game.haggle().continueToNext(game.turn());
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
