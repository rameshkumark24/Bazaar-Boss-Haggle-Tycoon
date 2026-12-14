package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleScreen;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveFiles;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveFolder;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.core.persist.SeenSaveMarker;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsRows;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsScreen;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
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
import java.util.Collections;
import java.util.List;

/**
 * The game: the shell around the screens (LLD §1; TRD §4.10). At start it waits for the process's writer to
 * finish anything an earlier game left, then loads the save: a first launch or an unreadable save starts a new
 * game, a newer save blocks the game untouched (F15 AC7). What the launch shows first comes from the load's
 * outcome alone ({@link LaunchRouter}; APP-FLOW §1.3). The screens are a stack ({@link ScreenRouter}) under
 * one layer of cards ({@link ModalQueue}), and back goes to one table ({@link BackDispatcher}). Every frame is
 * drawn on demand; a font or display size change rebuilds the styles and the screens, while the game and the
 * flow carry on (LC-2).
 */
public class BazaarBossGame extends ApplicationAdapter {

    /** A new game waits this long for the writer before loading, and pause() drains it (TD-38). */
    static final long DRAIN_MS = 2_000;

    private final PlatformServices platform;
    private Fonts fonts;
    private Styles styles;
    private Stage stage;
    private SaveWriter writer;
    private FileSaveFiles files;
    /** Whether the first frame has cleared the loading marker (SV-6). */
    private boolean loadEnded;
    private ContentPack pack;
    /** Null while a newer save blocks the game. */
    private HaggleFlow flow;
    /** The screens and their cards; hidden while a devtools overlay takes the whole screen. */
    private WidgetGroup app;
    private ScreenRouter router;
    private ModalQueue modals;
    private BackDispatcher dispatcher;
    private HaggleScreen haggleScreen;
    /** The newer-save block, while it stands; null otherwise. */
    private NewerSaveScreen newerSave;
    /** What the loader found in a newer save, for Write to us. */
    private String newerSaveFound;
    /** The launch cards not yet dismissed, in order: a rebuild shows them again (APP-FLOW §1.3). */
    private final List<LaunchRouter.Card> launchCards = new ArrayList<>();
    /** The restored backup's last write, and the last day played, as the cards say them (CL-3). */
    private String restoredTime = "";
    private String welcomeDate = "";
    /** Debug builds and the desktop window only; null in a release build. */
    private DevTools devTools;
    private Actor devOverlay;
    /** The render's own time on the CPU, for the dev menu. */
    private final FrameTimes frameTimes = new FrameTimes();

    public BazaarBossGame(PlatformServices platform) {
        this.platform = platform;
    }

    /** Plugs the dev menu in, before the game starts: debug builds and the desktop window only (LLD §1). */
    public void setDevTools(DevTools tools) {
        devTools = tools;
    }

    @Override
    public void create() {
        Gdx.graphics.setContinuousRendering(false);
        fonts = new Fonts(Gdx.files.internal("fonts"));
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(new InputMultiplexer(new BackKeys(), stage));
        // English until the voice picker arrives (Phase 22); the dev menu switches it in debug builds.
        Strings.load(Voice.ENGLISH);
        load();
        rebuild();
        platform.onConfigChange(this::rebuild);
        platform.onFocusChange(hasFocus -> {
            if (!hasFocus && flow != null) {
                flow.pause();
            }
        });
        platform.catchBack(true, this::back);
    }

    /** The launch's load (TRD §4.10), after the writer has finished what an earlier game queued (LC-1, LC-2). */
    private void load() {
        writer = SaveWriter.shared(platform.filesDir(), platform.replace(), platform::post);
        writer.awaitIdle(DRAIN_MS);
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
        launchCards.addAll(LaunchRouter.cards(loaded.kind(), seen.present()));
        SaveSink sink = writer.sinkFor(new SaveWriter.Listener() {
            @Override
            public void committed(long seqUpTo) {
                flow.committed(seqUpTo);
            }

            @Override
            public void commitFailed(long seq, SaveProblem problem) {
                flow.commitFailed(seq, problem);
            }
        }, platform::post);
        SystemClock clock = new SystemClock();
        Game game;
        switch (loaded.kind()) {
            case LOADED:
            case REPAIRED:
                game = Game.resume(loaded, pack, sink, version);
                // The backups move on only when the save changed since bak1 (SV-8; TRD §4.10).
                writer.rotateBackups(true, new RotationLog(), platform::post);
                break;
            case RESTORED_FROM_BACKUP:
                game = Game.resume(loaded, pack, sink, version);
                restoredTime = Dates.formatTime(loaded.backupWrittenAtMs(),
                        clock.zoneOffsetMs(loaded.backupWrittenAtMs()));
                break;
            case UNREADABLE:
                // The loader has moved the files into broken/, kept for a report (TRD §4.10 step 3).
            case FIRST_LAUNCH:
                game = Game.newGame(pack, clock, sink, new SecureRandom().nextLong(), version);
                break;
            default:
                throw new IllegalStateException("a newer save never reaches a game: " + loaded.kind());
        }
        welcomeDate = Dates.format(game.lastPlayedEpochDay());
        game.notePlayed(clock);
        markSeen(seen);
        game.warmUp();
        flow = new HaggleFlow(game);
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

    /**
     * Styles for the density and font scale now, and the screens built with them from the flow: the stage holds
     * the screens' layer under the cards' layer, and the router's stack is made again as it stood.
     */
    private void rebuild() {
        List<ScreenRouter.Kind> open = router == null ? Collections.<ScreenRouter.Kind>emptyList() : router.kinds();
        stage.clear();
        devOverlay = null;
        if (styles != null) {
            styles.dispose();
        }
        styles = new Styles(fonts, platform.density(), TextSize.forFontScale(platform.fontScale()));
        ((ScreenViewport) stage.getViewport()).setUnitsPerPixel(1f / styles.density);
        stage.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        app = new WidgetGroup();
        app.setFillParent(true);
        WidgetGroup screens = new WidgetGroup();
        screens.setFillParent(true);
        modals = new ModalQueue(new ModalLayer(styles));
        app.addActor(screens);
        app.addActor(modals.layer());
        stage.addActor(app);
        router = new ScreenRouter(screens);
        router.onChange(modals::clear);
        if (flow == null) {
            newerSave = new NewerSaveScreen(styles, platform, newerSaveFound);
            router.root(newerSave);
        } else {
            haggleScreen = new HaggleScreen(styles, flow, platform, pack.steps(), modals, this::openSettings);
            router.root(haggleScreen);
            if (open.contains(ScreenRouter.Kind.SETTINGS)) {
                openSettings();
            }
            if (devTools != null) {
                haggleScreen.onCashLongPress(() -> devTools.open(new Dev()));
            }
            showLaunchCards();
        }
        dispatcher = new BackDispatcher(router, modals, () -> flow.backFromHaggle(), () -> newerSave.back());
        Gdx.graphics.requestRendering();
    }

    /** The launch cards still to dismiss, before the haggle's own card; it shows its own again after. */
    private void showLaunchCards() {
        modals.afterLaunch(() -> router.top().shown());
        for (LaunchRouter.Card card : launchCards) {
            modals.launch(LaunchCards.of(styles, card, restoredTime, welcomeDate, this::launchCardDone));
        }
    }

    private void launchCardDone() {
        launchCards.remove(0);
        modals.launchDone();
        Gdx.graphics.requestRendering();
    }

    /** Settings over the haggle, which stays paused under it (APP-FLOW row 9; F16 AC1). */
    private void openSettings() {
        router.push(new SettingsScreen(styles, platform, modals,
                SettingsRows.of(platform.versions(), Game.saveFormat()), router::pop));
        Gdx.graphics.requestRendering();
    }

    private void back() {
        if (devOverlay != null) {
            new Dev().close();
        } else {
            dispatcher.back();
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void render() {
        long started = System.nanoTime();
        Insets insets = platform.safeInsets();
        router.top().setInsets(insets);
        float d = styles.density;
        modals.setSafeArea(insets.left / d, insets.bottom / d, insets.right / d, insets.top / d);
        ScreenUtils.clear(Palette.SURFACE);
        stage.act(RenderOnDemand.actTime(Gdx.graphics.getDeltaTime()));
        stage.draw();
        if (!loadEnded) {
            loadEnded = true;
            endLoad();
        }
        if (RenderOnDemand.needsAnotherFrame(app)) {
            Gdx.graphics.requestRendering();
        }
        frameTimes.add(System.nanoTime() - started);
    }

    /** The first frame is up, so the load finished: the next launch starts from the save again (SV-6). */
    private void endLoad() {
        try {
            files.endLoad();
        } catch (IOException e) {
            // The next launch starts from the file after the one loaded: a backup, never a crash.
            Gdx.app.error("BazaarBoss", "couldn't clear the loading marker", e);
        }
    }

    /** Going to the background: what's queued reaches the disk, for at most 2 s (TD-38). */
    @Override
    public void pause() {
        if (writer != null) {
            writer.awaitIdle(DRAIN_MS);
        }
    }

    @Override
    public void resume() {
        Gdx.graphics.requestRendering();
    }

    /** The writer is the process's and outlives this game (TD-28); everything else goes. */
    @Override
    public void dispose() {
        stage.dispose();
        styles.dispose();
        fonts.dispose();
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

    /** The dev menu's hold on the game: its overlay, and the voice (debug builds and the desktop window). */
    private final class Dev implements DevContext {
        @Override
        public Styles styles() {
            return styles;
        }

        @Override
        public ContentPack pack() {
            return pack;
        }

        @Override
        public FrameTimes frameTimes() {
            return frameTimes;
        }

        @Override
        public Insets safeInsets() {
            return platform.safeInsets();
        }

        @Override
        public void show(Actor overlay, boolean wholeScreen) {
            close();
            devOverlay = overlay;
            app.setVisible(!wholeScreen);
            stage.addActor(overlay);
            Gdx.graphics.requestRendering();
        }

        @Override
        public void close() {
            if (devOverlay != null) {
                devOverlay.remove();
                devOverlay = null;
            }
            app.setVisible(true);
            Gdx.graphics.requestRendering();
        }

        @Override
        public Voice voice() {
            return Strings.voice();
        }

        @Override
        public void useVoice(Voice voice) {
            Strings.load(voice);
            rebuild();
        }
    }

    /**
     * Back as a key: below Android 13, and Escape on the desktop. On Android 13+ back comes through the
     * launcher's callback, and a key would count twice (TD-35).
     */
    private final class BackKeys extends InputAdapter {
        @Override
        public boolean keyDown(int keycode) {
            if (platform.backComesAsKey() && (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE)) {
                back();
                return true;
            }
            return false;
        }
    }
}
