package io.github.rameshkumark24.bazaarboss.logic.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import org.junit.jupiter.api.Test;

/**
 * The morning auction in the save (TRD §4.5; Phase 17): written and read back exactly, and held to its invariants,
 * so a damaged one is unreadable, never a crash on every launch (TRD §4.10).
 */
class AuctionSaveTest {

    private RecordingSink sink = new RecordingSink();

    @Test
    void anAuctionMidBidding_readsBackAsItWasWritten() {
        byte[] save = midBidding();
        LoadOutcome loaded = Saves.load(save);
        assertEquals(LoadOutcome.Kind.LOADED, loaded.kind(), loaded.problem());
        assertEquals(Saves.json(save), Saves.json(new SaveCodec().encode(loaded.state())), "every field, exactly");
    }

    @Test
    void aLeaderTheAuctionDoesntKnow_isUnreadable() {
        String json = Saves.json(midBidding()).replace("\"leader\":\"player\"", "\"leader\":\"kumar\"");
        assertUnreadable(json, "nobody it knows");
    }

    @Test
    void thePlayerLeadingPastTheirCash_isUnreadable() {
        String json = Saves.json(midBidding()).replaceFirst("\"cash\":\\d+", "\"cash\":1");
        assertUnreadable(json, "more than their cash");
    }

    @Test
    void anAuctionOutsideTheMorning_isUnreadable() {
        String json = Saves.json(midBidding()).replace("\"phase\":\"morning\"", "\"phase\":\"evening\"");
        assertUnreadable(json, "morning");
    }

    @Test
    void aResultOwedWhileTheAuctionRuns_isUnreadable() {
        String json = Saves.json(midBidding()).replace("\"owed\":[]", "\"owed\":[{\"kind\":\"auction\",\"lotSeq\":"
                + lotSeq() + "}]");
        assertUnreadable(json, "owed while the auction still runs");
    }

    /** A game whose next morning's auction is bidding, with the player leading: the first seed they can afford. */
    private byte[] midBidding() {
        for (long seed = 1; seed <= 50; seed++) {
            sink = new RecordingSink();
            Game game = Play.atTheStall(seed, sink);
            game.stall().closeForTheDay(game.turn());
            game.stall().startNextDay(game.turn());
            game.auction().open(game.turn());
            while (game.auction().current().auction().peeking()) {
                game.auction().tick(game.turn(), 100);
            }
            if (game.auction().current().auction().bids().get(0).refusal() != null) {
                continue;
            }
            long bid = game.auction().current().auction().bids().get(0).amount();
            assertTrue(game.auction().bid(game.turn(), bid).isOk());
            assertTrue(Saves.json(sink.last()).contains("\"leader\":\"player\""), Saves.json(sink.last()));
            return sink.last();
        }
        throw new AssertionError("no seed from 1 to 50 could bid");
    }

    private long lotSeq() {
        return Play.state(sink).day().auction().lotSeq();
    }

    private static void assertUnreadable(String json, String says) {
        LoadOutcome loaded = Saves.load(Saves.withJson(json));
        assertEquals(LoadOutcome.Kind.UNREADABLE, loaded.kind(), "loaded: " + loaded.kind());
        assertTrue(loaded.problem().contains(says), loaded.problem());
    }
}
