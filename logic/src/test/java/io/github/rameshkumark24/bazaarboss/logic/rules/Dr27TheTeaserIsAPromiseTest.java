package io.github.rameshkumark24.bazaarboss.logic.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.TeaserDef;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Visit;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItem;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** DR27: what tomorrow's teaser names happens the next in-game day (PRD F10 AC3). */
class Dr27TheTeaserIsAPromiseTest {

    /** Whatever the teaser, the next day's first customer is the one it named, with what it named. */
    @Test
    void dr27_whatTheTeaserNames_happensTheNextDay() {
        Set<String> kept = new HashSet<>();
        for (long seed = 1; seed <= 80; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Play.toTheEvening(seed, sink, 20);
            TeaserDef teaser = pending(sink);
            assertEquals(teaser.lineId(), game.day().current().kanakku().teaserLineId(), "seed " + seed);

            game.stall().startNextDay(game.turn());
            assertEquals(teaser, pending(sink), "the morning still holds the promise");
            game.stall().openStall(game.turn());

            GameState opened = Play.state(sink);
            Visit first = opened.day().waiting().get(0);
            assertEquals(teaser.customerTypeId(), first.customerTypeId(), "seed " + seed + ", " + teaser.id());
            if (teaser.wants()) {
                assertEquals(Direction.BUYS, first.direction(), "seed " + seed);
                OwnedItem wanted = opened.godown().item(first.wantsItemId());
                assertEquals(teaser.wantsCategoryId(), Packs.slice().item(wanted.itemDefId()).categoryId());
                assertEquals(first.id(), wanted.reservedByVisit().longValue(), "it's held for them");
            } else {
                assertEquals(teaser.bringsItemId(), first.itemDefId(), "seed " + seed);
            }
            assertNull(opened.records().pendingTeaserId(), "kept, so nothing is pending until the next evening");
            kept.add(teaser.wants() ? "wants" : "brings");
        }
        assertEquals(2, kept.size(), "both kinds of teaser come up in 80 evenings: " + kept);
    }

    /** A promise the player can't be part of is never made: someone wants only what they have to sell. */
    @Test
    void dr27_nobodyWantsWhatThePlayerDoesntHave() {
        for (long seed = 1; seed <= 40; seed++) {
            RecordingSink sink = new RecordingSink();
            Play.toTheEvening(seed, sink, 0);
            assertTrue(Play.state(sink).godown().items().isEmpty(), "nothing was bought");
            assertTrue(!pending(sink).wants(), "seed " + seed + ": " + pending(sink).id());
        }
    }

    /** The one way to break it is the player's own: with the last of it scrapped, the customer comes as on any day. */
    @Test
    void dr27_withTheItemScrappedSince_theDayStillOpens() {
        for (long seed = 1; seed <= 80; seed++) {
            RecordingSink sink = new RecordingSink();
            Game game = Play.toTheEvening(seed, sink, 20);
            TeaserDef teaser = pending(sink);
            if (!teaser.wants()) {
                continue;
            }
            Set<Long> all = new HashSet<>();
            for (OwnedItem item : Play.state(sink).godown().items()) {
                all.add(item.id());
            }
            game.day().close(game.turn());
            assertTrue(game.stock().scrap(game.turn(), new java.util.ArrayList<>(all)).isOk());
            game.stall().startNextDay(game.turn());
            assertTrue(game.stall().openStall(game.turn()).isOk());
            assertTrue(!Play.state(sink).day().waiting().isEmpty(), "customers come all the same");
            return;
        }
        throw new AssertionError("no evening in 80 said someone wants something");
    }

    private static TeaserDef pending(RecordingSink sink) {
        TeaserDef teaser = Packs.slice().teaser(Play.state(sink).records().pendingTeaserId());
        assertNotNull(teaser, "every evening has a teaser");
        return teaser;
    }
}
