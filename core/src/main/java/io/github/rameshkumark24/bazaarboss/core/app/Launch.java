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
import io.github.rameshkumark24.bazaarboss.logic.kernel.Dates;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/**
 * The launch (TRD §4.10; APP-FLOW §1.3): it waits for the process's writer to finish anything an earlier game
 * left, then loads the save. A first launch or an unreadable save starts a new game, a newer save blocks the game
 * untouched (F15 AC7). What it shows first comes from the load's outcome alone ({@link LaunchRouter}): the cards
 * stay here until each is dismissed, so a rebuild shows the rest again. The first frame drawn clears the loading
 * marker (SV-6).
 */
final class Launch {

    private final PlatformServices platform;
    private final SaveWriter writer;
    private FileSaveFiles files;
    private ContentPack pack;
    /** Every screen's flow, all sharing the game; null while a newer save blocks it. */
    private Flows flows;
    /** What the loader found in a newer save, for Write to us. */
    private String newerSaveFound;
    /** The launch cards not yet dismissed, in order. */
    private final List<LaunchRouter.Card> cards = new ArrayList<>();
    /** The restored backup's last write, and the last day played, as the cards say them (CL-3). */
    private String restoredTime = "";
    private String welcomeDate = "";
    private final SystemClock clock = new SystemClock();
    /** Null while a newer save blocks it. */
    private Game game;
    /** Whether the first frame has cleared the loading marker. */
    private boolean loadEnded;

    Launch(PlatformServices platform, SaveWriter writer) {
        this.platform = platform;
        this.writer = writer;
    }

    /** The launch's load (TRD §4.10), after the writer has finished what an earlier game queued (LC-1, LC-2). */
    void load() {
        writer.awaitIdle(BazaarBossGame.DRAIN_MS);
        files = new FileSaveFiles(new SaveFolder(platform.filesDir()));
        // The pack tools:buildContent wrote, read by the parser the validator used (LLD §5).
        pack = ContentPackReader.readBuilt(Gdx.files.internal("content/pack.json").readString("UTF-8"));
        int version = platform.versions().versionCode;
        LoadOutcome loaded = new SaveLoader().load(files, pack, version);
        if (LaunchRouter.blocks(loaded.kind())) {
            newerSaveFound = loaded.problem();
            return;
        }
        SeenSaveMarker seen = new SeenSaveMarker(platform.noBackupDir());
        cards.addAll(LaunchRouter.cards(loaded.kind(), seen.present()));
        // The writer's answers reach the game once, then each flow (Phase 15a), connected once they exist.
        SaveResults results = new SaveResults();
        game = start(loaded, writer.sinkFor(results, platform::post), version);
        welcomeDate = Dates.format(game.lastPlayedEpochDay());
        game.comeBack().noteDay(clock);
        markSeen(seen);
        game.warmUp();
        flows = new Flows(game, results);
        flows.stall.onNewDay(() -> game.comeBack().noteDay(clock));
        // A day's end rotates the backups, after its last commit: the writer's queue keeps the order (SV-8).
        flows.stall.onDayEnded(() -> writer.rotateBackups(false, new RotationLog(), platform::post));
    }

    /** The game this load gives: the saved one, a backup's, or a new one. */
    private Game start(LoadOutcome loaded, SaveSink sink, int version) {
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
            case FIRST_LAUNCH:
                return Game.newGame(pack, clock, sink, new SecureRandom().nextLong(), version);
            default:
                throw new IllegalStateException("a newer save never reaches a game: " + loaded.kind());
        }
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

    /** Every screen's flow; null while a newer save blocks the game. */
    Flows flows() {
        return flows;
    }

    /** Share my stats' exact words now (F18), the best deal's item in the chosen voice. */
    String statsText() {
        return game.records().statsText(Strings::text, platform.versions().shown());
    }

    /** What the loader found in a newer save; null otherwise. */
    String newerSaveFound() {
        return newerSaveFound;
    }

    /** The launch cards still to dismiss, before the screen's own card; {@code after} shows its own again. */
    void showCards(Styles styles, ModalQueue modals, Runnable after) {
        modals.afterLaunch(after);
        for (LaunchRouter.Card card : cards) {
            modals.launch(LaunchCards.of(styles, card, restoredTime, welcomeDate, () -> cardDone(modals)));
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
            // The next launch starts from the file after the one loaded: a backup, never a crash.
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
