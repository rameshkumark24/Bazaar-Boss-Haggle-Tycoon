package io.github.rameshkumark24.bazaarboss.logic.game;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Rejected;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveCodec;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import io.github.rameshkumark24.bazaarboss.logic.testing.FakeClock;
import io.github.rameshkumark24.bazaarboss.logic.testing.MemorySaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.testing.Packs;
import io.github.rameshkumark24.bazaarboss.logic.testing.Play;
import io.github.rameshkumark24.bazaarboss.logic.testing.RecordingSink;
import io.github.rameshkumark24.bazaarboss.logic.testing.Saves;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** The use cases: one commit per command, the turn check (IN-1), and results owed across a restart (LC-3). */
class GameTest {

    private final RecordingSink sink = new RecordingSink();

    /**
     * A save that newer content resumes and writes again says so, as writtenBy does. Until the first release
     * every build is versionCode 1, so a debug build tells a newer save by its contentVersion alone
     * (TRD §4.10, step 4).
     */
    @Test
    void aSaveWrittenAgainByNewerContent_carriesThatContentVersion() throws Exception {
        Saves.newGame(42, sink);
        ContentPack newer = ContentPackReader.fromSources(Packs.source("items.json"), Packs.source("customers.json"),
                Packs.source("rivals.json"), Packs.source("teasers.json"), Packs.source("specials.json"),
                Packs.source("market.json").replace("\"contentVersion\": 1", "\"contentVersion\": 2"),
                Packs.source("tuning.json"));
        LoadOutcome loaded = new SaveLoader().load(new MemorySaveFiles().put(SaveFiles.Slot.GAME, sink.last()),
                newer, Saves.VERSION_CODE);
        RecordingSink after = new RecordingSink();
        Game game = Game.resume(loaded, newer, after, Saves.VERSION_CODE);
        game.haggle().walkAway(game.turn());
        assertEquals(2, new SaveCodec().decode(after.last()).contentVersion());
    }

    /**
     * A game restored from a backup is written as the save at once: otherwise the next launch finds no good
     * save, restores the same backup and says so again (TRD §4.10 step 2; Phase 13). A loaded save writes nothing.
     */
    @Test
    void aRestoredBackupIsSavedAtOnce_aLoadedSaveIsNot() throws Exception {
        Saves.newGame(42, sink);
        byte[] backup = sink.last();
        RecordingSink restoredSink = new RecordingSink();
        LoadOutcome restored = new SaveLoader().load(new MemorySaveFiles().put(SaveFiles.Slot.GAME,
                "damaged".getBytes(StandardCharsets.UTF_8)).put(SaveFiles.Slot.BAK1, backup), Saves.pack(),
                Saves.VERSION_CODE);
        assertEquals(LoadOutcome.Kind.RESTORED_FROM_BACKUP, restored.kind());
        Game.resume(restored, Saves.pack(), restoredSink, Saves.VERSION_CODE);
        assertEquals(1, restoredSink.commits());
        assertEquals(Saves.json(backup), Saves.json(restoredSink.last()));

        RecordingSink loadedSink = new RecordingSink();
        LoadOutcome loaded = new SaveLoader().load(new MemorySaveFiles().put(SaveFiles.Slot.GAME, backup),
                Saves.pack(), Saves.VERSION_CODE);
        Game.resume(loaded, Saves.pack(), loadedSink, Saves.VERSION_CODE);
        assertEquals(0, loadedSink.commits());
    }

    /**
     * Each launch records the day it was played: the date Welcome back shows after a restore, and a day played
     * for F18 when it's a later day. A clock set back changes neither (DR26). Nothing is written until the next
     * commit (TRD §4.10 step 5; Phase 13).
     */
    @Test
    void aLaunchOnALaterDayIsRecorded_andAnEarlierClockChangesNothing() {
        Game game = Saves.newGame(42, sink);
        int commits = sink.commits();
        FakeClock clock = FakeClock.sliceDay();
        game.comeBack().noteDay(clock);
        assertEquals(20_783L, game.state().stats().lastPlayedEpochDay());
        assertEquals(1, game.state().stats().daysPlayed());
        clock.advance(3 * Dates.MS_PER_DAY);
        game.comeBack().noteDay(clock);
        assertEquals(20_786L, game.state().stats().lastPlayedEpochDay());
        assertEquals(2, game.state().stats().daysPlayed());
        game.comeBack().noteDay(new FakeClock(FakeClock.SLICE_DAY_UTC_MS, FakeClock.IST_MS));
        assertEquals(20_786L, game.state().stats().lastPlayedEpochDay());
        assertEquals(2, game.state().stats().daysPlayed());
        assertEquals(20_783L, game.state().stats().firstPlayedEpochDay());
        assertEquals(commits, sink.commits());
    }

    @Test
    void aNewGameIsSavedAtOnce_withTheFirstSellerAsking() {
        Game game = Saves.newGame(42, sink);
        assertEquals(1, sink.commits());
        assertEquals(1, game.turn().value());
        HaggleStep step = game.haggle().current();
        assertEquals(Saves.pack().tuning().startingCash(), step.cash());
        HaggleView view = step.haggle();
        assertEquals(1, view.offers().size());
        assertEquals(LineId.REASON_OPENING, view.offers().get(0).reasonId());
        assertEquals(view.patienceMax(), view.patience());
        assertEquals(1, sink.commits(), "a query commits nothing");
    }

    @Test
    void aStaleTurnChangesNothing_andSavesNothing() {
        Game game = Saves.newGame(42, sink);
        TurnRef seen = game.turn();
        HaggleView.Quick chip = game.haggle().current().haggle().quick().get(1);
        assertTrue(game.haggle().quick(seen, chip).isOk());
        int commits = sink.commits();
        assertEquals(Rejected.STALE_TURN, game.haggle().quick(seen, chip).reason());
        assertEquals(Rejected.STALE_TURN, game.haggle().offer(seen, 500).reason());
        assertEquals(Rejected.STALE_TURN, game.haggle().accept(seen).reason());
        assertEquals(Rejected.STALE_TURN, game.haggle().walkAway(seen).reason());
        assertEquals(Rejected.STALE_TURN, game.haggle().continueToNext(seen).reason());
        assertEquals(commits, sink.commits());
    }

    @Test
    void aDoubleTapOnAcceptMakesOneDeal() {
        Game game = Saves.newGame(42, sink);
        TurnRef seen = game.turn();
        long table = game.haggle().current().haggle().priceOnTable();
        assertTrue(game.haggle().accept(seen).isOk());
        assertEquals(Rejected.STALE_TURN, game.haggle().accept(seen).reason());
        GameState saved = Saves.load(sink.last()).state();
        assertEquals(1, saved.stats().deals());
        assertEquals(1, saved.day().deals().size());
        assertEquals(Saves.pack().tuning().startingCash() - table, saved.player().cash());
    }

    @Test
    void aDealResultIsOwedUntilContinue_evenAcrossARestart() {
        Game game = Saves.newGame(42, sink);
        DealResult deal = game.haggle().accept(game.turn()).view().deal();
        Game restarted = Saves.resume(sink.last(), sink);
        DealResult again = restarted.haggle().current().deal();
        assertNotNull(again, "the deal result comes back first (F15 AC8)");
        assertEquals(deal.price(), again.price());
        assertEquals(deal.verdictPrice(), again.verdictPrice());
        StallStep stall = restarted.haggle().continueToNext(restarted.turn()).view();
        assertFalse(stall.haggling(), "Continue goes back to the stall (F6 AC3)");
        assertEquals(3, stall.waiting().size(), "Day 1 plans 5–8, and 3 wait at once (DR40)");
        GameState saved = Saves.load(sink.last()).state();
        assertTrue(saved.owed().isEmpty());
        assertEquals(1 + 3, saved.day().visits().size(), "the seller, done, and the three waiting");
        assertEquals(1, saved.stats().haggles());
    }

    @Test
    void aLessonIsOwedToo() {
        Game game = Saves.newGame(42, sink);
        Play.leave(game);
        assertEquals(LineId.LESSON_YOU_WALKED + ".m", game.haggle().current().walkedAway().lessonLineId());
        Game restarted = Saves.resume(sink.last(), sink);
        assertEquals(LineId.LESSON_YOU_WALKED + ".m", restarted.haggle().current().walkedAway().lessonLineId());
    }

    @Test
    void withNoHaggleOpen_haggleCommandsAreRefused_andContinueNeedsAResult() {
        Game game = Saves.newGame(42, sink);
        assertEquals(Rejected.NOT_AVAILABLE, game.haggle().continueToNext(game.turn()).reason());
        game.haggle().accept(game.turn());
        int commits = sink.commits();
        assertEquals(Rejected.NOT_AVAILABLE, game.haggle().offer(game.turn(), 500).reason());
        assertEquals(Rejected.NOT_AVAILABLE, game.haggle().accept(game.turn()).reason());
        assertEquals(Rejected.NOT_AVAILABLE, game.haggle().walkAway(game.turn()).reason());
        assertEquals(commits, sink.commits());
    }

    @Test
    void refusedOffersSaveNothing() {
        Game game = Saves.newGame(42, sink);
        long table = game.haggle().current().haggle().priceOnTable();
        assertEquals(Rejected.WORSE_THAN_TABLE, game.haggle().offer(game.turn(), table).reason());
        assertEquals(Rejected.TOO_LOW, game.haggle().offer(game.turn(), 0).reason());
        assertEquals(1, sink.commits());
    }

    /** F15 AC1: after a kill, the same seller, item, offers, mood and patience. */
    @Test
    void aResumedHaggleIsExactlyWhereItWas_andCarriesOnTheSame() {
        Game game = Saves.newGame(9, sink);
        game.haggle().quick(game.turn(), game.haggle().current().haggle().quick().get(1));
        HaggleView before = game.haggle().current().haggle();
        RecordingSink after = new RecordingSink();
        Game restarted = Saves.resume(sink.last(), after);
        HaggleView resumed = restarted.haggle().current().haggle();
        assertEquals(before.visitId(), resumed.visitId());
        assertEquals(before.itemDefId(), resumed.itemDefId());
        assertEquals(before.condition(), resumed.condition());
        assertEquals(before.priceOnTable(), resumed.priceOnTable());
        assertEquals(before.mood(), resumed.mood());
        assertEquals(before.moodWordId(), resumed.moodWordId());
        assertEquals(before.patience(), resumed.patience());
        assertEquals(before.offers().size(), resumed.offers().size());
        for (int i = 0; i < before.offers().size(); i++) {
            assertEquals(before.offers().get(i).price(), resumed.offers().get(i).price());
            assertEquals(before.offers().get(i).reasonId(), resumed.offers().get(i).reasonId());
        }
        long offer = before.offerMin();
        game.haggle().offer(game.turn(), offer);
        restarted.haggle().offer(restarted.turn(), offer);
        assertArrayEquals(sink.last(), after.last(), "the same move from the same save gives the same save");
    }

    /** TRD §4.3: the same seed and moves give the same save, byte for byte; another seed, another game. */
    @Test
    void theSameSeedAndMovesGiveTheSameSave() {
        RecordingSink same = new RecordingSink();
        RecordingSink otherSeed = new RecordingSink();
        play(Saves.newGame(7, sink));
        play(Saves.newGame(7, same));
        play(Saves.newGame(8, otherSeed));
        assertArrayEquals(sink.last(), same.last());
        assertFalse(Arrays.equals(sink.last(), otherSeed.last()));
    }

    private static void play(Game game) {
        game.haggle().accept(game.turn());
        Play.next(game);
        game.haggle().quick(game.turn(), game.haggle().current().haggle().quick().get(1));
    }

    @Test
    void saveHealthFollowsTheWriter() {
        Game game = Saves.newGame(42, sink);
        game.haggle().quick(game.turn(), game.haggle().current().haggle().quick().get(1));
        game.commitFailed(2, SaveProblem.STORAGE_FULL);
        assertFalse(game.saveHealth().isOk());
        assertEquals(SaveProblem.STORAGE_FULL, game.saveHealth().problem());
        game.committed(1);
        assertFalse(game.saveHealth().isOk(), "an older commit landing doesn't clear a newer failure");
        game.committed(3);
        assertTrue(game.saveHealth().isOk(), "the next commit that lands clears it (SV-5)");
    }

    @Test
    void warmingUpTheCodecCommitsNothing_andChangesNothing() {
        RecordingSink cold = new RecordingSink();
        Game warmed = Saves.newGame(11, sink);
        Game unwarmed = Saves.newGame(11, cold);
        warmed.warmUp();
        assertEquals(1, sink.commits());
        warmed.haggle().accept(warmed.turn());
        unwarmed.haggle().accept(unwarmed.turn());
        assertArrayEquals(cold.last(), sink.last());
    }

    @Test
    void onlyALoadedSaveResumes() {
        LoadOutcome unreadable = Saves.load("not a save".getBytes(StandardCharsets.US_ASCII));
        assertEquals(LoadOutcome.Kind.UNREADABLE, unreadable.kind());
        assertThrows(IllegalArgumentException.class, () -> Game.resume(unreadable, Saves.pack(), sink, 1));
    }
}
