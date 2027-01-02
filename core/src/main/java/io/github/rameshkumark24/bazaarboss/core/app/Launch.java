package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Gdx;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveFiles;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveFolder;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.core.persist.SeenSaveMarker;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import io.github.rameshkumark24.bazaarboss.logic.game.TimeOfDay;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Clock;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * The launch (TRD §4.10; APP-FLOW §1.3): it waits for the process's writer to finish anything an earlier game
 * left, then loads the save. On a first launch the new game waits for a voice to be tapped (F1; Phase 22); an
 * unreadable save starts one at once, and a newer save blocks the game untouched (F15 AC7). What it shows first comes
 * from the load's outcome alone ({@link LaunchRouter}): the cards
 * stay here until each is dismissed, so a rebuild shows the rest again. The first frame drawn clears the loading
 * marker (SV-6).
 */
final class Launch {

    private final PlatformServices platform;
    private final SaveWriter writer;
    private FileSaveFiles files;
    private ContentPack pack;
    /** The screen this launch opens on; the game, from the moment a voice is tapped. */
    private LaunchRouter.First first;
    /** Every screen's flow, all sharing the game; null while there's no game. */
    private Flows flows;
    /** What the loader found wrong, or in a newer save: for a report, and Write to us. Null when all was well. */
    private String found;
    /** The launch cards not yet dismissed, in order. */
    private final List<LaunchRouter.Card> cards = new ArrayList<>();
    /** The restored backup's last write, and the last day played, as the cards say them (CL-3). */
    private String restoredTime = "";
    private String welcomeDate = "";
    private final Clock clock;
    /** Null on the voice picker, and while a newer save blocks it. */
    private Game game;
    /** Whether the first frame has cleared the loading marker. */
    private boolean loadEnded;

    Launch(PlatformServices platform, SaveWriter writer) {
        this(platform, writer, new SystemClock());
    }

    /** The same on this clock: a test's, which never moves. */
    Launch(PlatformServices platform, SaveWriter writer, Clock clock) {
        this.platform = platform;
        this.writer = writer;
        this.clock = clock;
    }

    /** The launch's load (TRD §4.10), after the writer has finished what an earlier game queued (LC-1, LC-2). */
    void load() {
        writer.awaitIdle(BazaarBossGame.DRAIN_MS);
        files = new FileSaveFiles(new SaveFolder(platform.filesDir()));
        // The pack tools:buildContent wrote, read by the parser the validator used (LLD §5).
        pack = ContentPackReader.readBuilt(Gdx.files.internal("content/pack.json").readString("UTF-8"));
        LoadOutcome loaded = new SaveLoader().load(files, pack, platform.versions().versionCode);
        first = LaunchRouter.first(loaded.kind());
        found = loaded.problem();
        if (first == LaunchRouter.First.GAME) {
            cards.addAll(LaunchRouter.cards(loaded.kind(), new SeenSaveMarker(platform.noBackupDir()).present()));
            play(sink -> start(loaded, sink));
        }
    }

    /**
     * A voice was tapped on the picker (F1): the new game is made, and saved, only now, so a game killed on the picker
     * opens on it again. Its first customer is haggling already.
     */
    void startNewGame() {
        Check.state(first == LaunchRouter.First.VOICE_PICKER, "a new game starts from the voice picker, once");
        first = LaunchRouter.First.GAME;
        play(this::newGame);
    }

    /** The game this makes is on: its flows are made and hear of each save, and today is noted. */
    private void play(Function<SaveSink, Game> made) {
        // The writer's answers reach the game once, then each flow (Phase 15a), connected once they exist.
        SaveResults results = new SaveResults();
        game = made.apply(writer.sinkFor(results, platform::post));
        welcomeDate = Dates.format(game.lastPlayedEpochDay());
        game.comeBack().noteDay(clock);
        markSeen(new SeenSaveMarker(platform.noBackupDir()));
        game.warmUp();
        flows = new Flows(game, results);
        flows.stall.onNewDay(() -> game.comeBack().noteDay(clock));
        // A day's end rotates the backups, after its last commit: the writer's queue keeps the order (SV-8).
        flows.stall.onDayEnded(() -> writer.rotateBackups(false, new RotationLog(), platform::post));
    }

    /** The game this load gives: the saved one, a backup's, or a new one in place of one nobody can read. */
    private Game start(LoadOutcome loaded, SaveSink sink) {
        int version = platform.versions().versionCode;
        switch (loaded.kind()) {
            case LOADED:
            case REPAIRED:
                Game saved = Game.resume(loaded, pack, sink, version);
                // The backups move on only when the save changed since bak1 (SV-8; TRD §4.10).
                writer.rotateBackups(true, new RotationLog(), platform::post);
                return saved;
            case RESTORED_FROM_BACKUP:
                restoredTime = Dates.formatTime(loaded.backupWrittenAtMs(),
                        clock.zoneOffsetMs(loaded.backupWrittenAtMs()));
                return Game.resume(loaded, pack, sink, version);
            case UNREADABLE:
                // The loader has moved the files into broken/, kept for a report (TRD §4.10 step 3).
                return newGame(sink);
            default:
                throw new IllegalStateException("no game comes of this load: " + loaded.kind());
        }
    }

    private Game newGame(SaveSink sink) {
        return Game.newGame(pack, clock, sink, new SecureRandom().nextLong(), platform.versions().versionCode);
    }

    /** The market day's hour, for the light behind every screen (F23): morning while there's no game. */
    TimeOfDay timeOfDay() {
        return game == null ? TimeOfDay.MORNING : game.timeOfDay();
    }

    /** The game is back on screen, perhaps days later: the phone's date again (LC-7; Phase 20a). */
    void backOnScreen() {
        if (game != null) {
            game.comeBack().noteDay(clock);
            flows.stall.dayNoted();
        }
    }

    /** A tap, anywhere: the time near one is play (F18; MS-4). */
    void tapped() {
        if (game != null) {
            game.records().noteTap(clock);
        }
    }

    /** The game goes to the background: play stops until the next tap (MS-4). */
    void leaving() {
        if (game != null) {
            game.records().noteLeft(clock);
        }
    }

    ContentPack pack() {
        return pack;
    }

    /** The screen this launch opens on: the voice picker until a voice is tapped, then the game (APP-FLOW §1.3). */
    LaunchRouter.First first() {
        return first;
    }

    /** Every screen's flow; null on the voice picker, and while a newer save blocks the game. */
    Flows flows() {
        return flows;
    }

    /** Share my stats' exact words now (F18), the best deal's item in the chosen voice. */
    String statsText() {
        return game.records().statsText(Strings::text, platform.versions().shown());
    }

    /** What the loader found wrong at this launch, or in a newer save; null when all was well (LLD §4.3). */
    String found() {
        return found;
    }

    /**
     * The launch cards still to dismiss, before the screen's own card.
     *
     * @param after shows the screen's own card again, once the last has gone
     * @param report opens a report of lost progress, from the card that says no copy could be read (F19)
     */
    void showCards(Styles styles, ModalQueue modals, Runnable after, Runnable report) {
        modals.afterLaunch(after);
        for (LaunchRouter.Card card : cards) {
            modals.launch(LaunchCards.of(styles, card, restoredTime, welcomeDate, () -> cardDone(modals), () -> {
                cardDone(modals);
                report.run();
            }));
        }
    }

    private void cardDone(ModalQueue modals) {
        cards.remove(0);
        modals.launchDone();
        Gdx.graphics.requestRendering();
    }

    /** The first frame is up, so the load finished: the next launch starts from the save again (SV-6). Once. */
    void firstFrameDrawn() {
        if (loadEnded) {
            return;
        }
        loadEnded = true;
        try {
            files.endLoad();
        } catch (IOException e) {
            // The next launch takes this one for dead: it tries the save once more, then a backup. Never a crash.
            Gdx.app.error("BazaarBoss", "couldn't clear the loading marker", e);
        }
    }

    /** This install has had a save: a later launch without the marker came through a restore (TRD §4.10 step 5). */
    private static void markSeen(SeenSaveMarker seen) {
        try {
            seen.write();
        } catch (IOException e) {
            // Welcome back shows again next launch: wrong once more, never a lost game.
            Gdx.app.error("BazaarBoss", "couldn't write the seen-save marker", e);
        }
    }

    /** A rotation's result: a failure leaves the older backups as they were, and the next one tries again. */
    private static final class RotationLog implements SaveWriter.RotationListener {
        @Override
        public void rotated(boolean changed) {
            Gdx.app.log("BazaarBoss", changed ? "backups rotated" : "backups unchanged: the save is bak1's");
        }

        @Override
        public void rotationFailed(SaveProblem problem) {
            Gdx.app.error("BazaarBoss", "the backups didn't rotate: " + problem);
        }
    }
}
