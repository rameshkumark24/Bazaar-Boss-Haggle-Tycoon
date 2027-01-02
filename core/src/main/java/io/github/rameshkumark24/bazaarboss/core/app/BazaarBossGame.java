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
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.audio.Cues;
import io.github.rameshkumark24.bazaarboss.core.audio.GameSounds;
import io.github.rameshkumark24.bazaarboss.core.persist.PreferencesSettings;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.core.persist.SettingsStore;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.Backdrop;
import io.github.rameshkumark24.bazaarboss.core.ui.style.ArtWorker;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;

/**
 * The game: the shell around the screens (LLD §1): the lifecycle, the stage, the styles, the frame and the dev
 * hook. The launch loads the save and holds the cards it shows first ({@link Launch}; TRD §4.10); the screens, what
 * opens each and what back does are {@link Screens}'s. Every frame is drawn on demand; a font or display size
 * change rebuilds the styles and the screens, while the game and the flows carry on (LC-2).
 */
public class BazaarBossGame extends ApplicationAdapter {

    /** A new game waits this long for the writer before loading, and pause() drains it (TD-38). */
    static final long DRAIN_MS = 2_000;

    private final PlatformServices platform;
    private Fonts fonts;
    private Styles styles;
    private Stage stage;
    /** The light behind every screen (F23): one for the game, so a rebuild keeps it. */
    private Backdrop backdrop;
    private PlayerSettings settings;
    private GameSounds sounds;
    private Sharing sharing;
    private SaveWriter writer;
    private SettingsStore store;
    private StartOver startOver;
    private Launch launch;
    private Screens screens;
    /** The screens and their cards; hidden while a devtools overlay takes the whole screen. */
    private WidgetGroup app;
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
        backdrop = new Backdrop(new Motion(platform::animatorScale), ArtWorker.get(), platform::post);
        Gdx.input.setInputProcessor(new InputMultiplexer(new Taps(), new BackKeys(), stage));
        store = new PreferencesSettings(Gdx.app.getPreferences(PreferencesSettings.NAME));
        writer = SaveWriter.shared(platform.filesDir(), platform.replace(), platform::post);
        startOver = new StartOver(platform, writer, store, this::open);
        sounds = new GameSounds();
        sharing = new Sharing(platform, fonts);
        open();
        sounds.load(ArtWorker.whenIdle(), platform::post);
        platform.onConfigChange(this::rebuild);
        platform.onFocusChange(hasFocus -> {
            if (!hasFocus) {
                screens.focusLost();
            }
        });
        platform.catchBack(true, this::back);
        platform.tellScreenReader(Strings.text(UiLine.SCREEN_READER));
    }

    /**
     * The settings, the launch and the screens, from what's on the phone: as the game starts, and again after Start
     * over, when nothing is (F17 AC3).
     */
    private void open() {
        // The voice and the text size the player chose, before anything is drawn (F16).
        settings = new PlayerSettings(store, Strings::load);
        settings.onNewLook(this::rebuild);
        launch = new Launch(platform, writer);
        launch.load();
        screens = new Screens(platform, launch, settings, sharing,
                new Cues(settings, sounds, ms -> Gdx.input.vibrate(ms), TimeUtils::millis), startOver,
                devTools == null ? null : () -> devTools.open(new Dev()));
        rebuild();
    }

    /** Styles for the density and text size now, and the screens made again with them, on a clean stage (DV-7). */
    private void rebuild() {
        stage.clear();
        devOverlay = null;
        if (styles != null) {
            styles.dispose();
        }
        WindowSize window = window();
        styles = new Styles(fonts, window.density, settings.textSize(platform.fontScale()),
                new Motion(platform::animatorScale), settings.now().genieOn() ? platform::post : null);
        ((ScreenViewport) stage.getViewport()).setUnitsPerPixel(1f / styles.density);
        stage.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        app = new WidgetGroup();
        app.setFillParent(true);
        stage.addActor(app);
        app.addActor(backdrop);
        screens.build(styles, app);
        screens.window(window.tooSmall);
        Gdx.graphics.requestRendering();
    }

    private WindowSize window() {
        return WindowSize.of(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), platform.density());
    }

    private void back() {
        if (devOverlay != null) {
            new Dev().close();
        } else {
            screens.back();
        }
    }

    /** Split screen, or a foldable's other screen (DV-6): one under 300 dp wide needs its own styles, scaled down. */
    @Override
    public void resize(int width, int height) {
        WindowSize window = window();
        if (window.density != styles.density) {
            rebuild();
        } else {
            stage.getViewport().update(width, height, true);
            screens.window(window.tooSmall);
        }
    }

    @Override
    public void render() {
        long started = System.nanoTime();
        screens.setInsets(platform.safeInsets(), styles.density);
        ScreenUtils.clear(Palette.SURFACE);
        backdrop.show(launch.timeOfDay());
        stage.act(RenderOnDemand.actTime(Gdx.graphics.getDeltaTime()));
        stage.draw();
        launch.firstFrameDrawn();
        if (RenderOnDemand.needsAnotherFrame(app)) {
            Gdx.graphics.requestRendering();
        }
        frameTimes.add(System.nanoTime() - started);
    }

    /** Going to the background: play stops (MS-4), and what's queued reaches the disk, for at most 2 s (TD-38). */
    @Override
    public void pause() {
        if (launch != null) {
            launch.leaving();
        }
        if (screens != null) {
            screens.toBackground();
        }
        if (writer != null) {
            writer.awaitIdle(DRAIN_MS);
        }
    }

    /** libGDX passes this on even before {@link #create}, to a game left and come back to as it opens (SECURITY S-2). */
    @Override
    public void resume() {
        if (launch == null) {
            return;
        }
        launch.backOnScreen();
        Gdx.graphics.requestRendering();
    }

    /** The writer is the process's and outlives this game (TD-28); everything else goes, if it was ever made. */
    @Override
    public void dispose() {
        if (sharing == null) {
            return;
        }
        stage.dispose();
        backdrop.dispose();
        styles.dispose();
        fonts.dispose();
        sounds.dispose();
    }

    /** The dev menu's hold on the game: its overlay, and the voice (debug builds and the desktop window). */
    private final class Dev implements DevContext {
        @Override
        public Styles styles() {
            return styles;
        }

        @Override
        public ContentPack pack() {
            return launch.pack();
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
            settings.changeVoice(voice);
        }
    }

    /** Every tap, before whatever it lands on hears it: time near one is play (F18; MS-4). */
    private final class Taps extends InputAdapter {
        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            launch.tapped();
            return false;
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
