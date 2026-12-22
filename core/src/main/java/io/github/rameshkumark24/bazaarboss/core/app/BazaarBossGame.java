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
import io.github.rameshkumark24.bazaarboss.core.auction.AuctionFlow;
import io.github.rameshkumark24.bazaarboss.core.auction.AuctionScreen;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleScreen;
import io.github.rameshkumark24.bazaarboss.core.haggle.InspectScreen;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsRows;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsScreen;
import io.github.rameshkumark24.bazaarboss.core.stall.StallFlow;
import io.github.rameshkumark24.bazaarboss.core.stall.StallScreen;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.util.Collections;
import java.util.List;

/**
 * The game: the shell around the screens (LLD §1). The launch loads the save and holds the cards it shows first
 * ({@link Launch}; TRD §4.10). The screens are a stack ({@link ScreenRouter}): the stall, a customer's haggle over
 * it while one is served, and Settings over either (Phase 14), under one layer of cards ({@link ModalQueue}); back
 * goes to one table ({@link BackDispatcher}). Every frame is drawn on demand; a
 * font or display size change rebuilds the styles and the screens, while the game and the flow carry on (LC-2).
 */
public class BazaarBossGame extends ApplicationAdapter {

    /** A new game waits this long for the writer before loading, and pause() drains it (TD-38). */
    static final long DRAIN_MS = 2_000;

    private final PlatformServices platform;
    private Fonts fonts;
    private Styles styles;
    private Stage stage;
    private SaveWriter writer;
    private Launch launch;
    private ContentPack pack;
    /** Null while a newer save blocks the game. */
    private HaggleFlow flow;
    private StallFlow stall;
    private AuctionFlow auction;
    /** The screens and their cards; hidden while a devtools overlay takes the whole screen. */
    private WidgetGroup app;
    private ScreenRouter router;
    private ModalQueue modals;
    private BackDispatcher dispatcher;
    private StallScreen stallScreen;
    /** The newer-save block, while it stands; null otherwise. */
    private NewerSaveScreen newerSave;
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
        writer = SaveWriter.shared(platform.filesDir(), platform.replace(), platform::post);
        launch = new Launch(platform, writer);
        launch.load();
        pack = launch.pack();
        flow = launch.flow();
        stall = launch.stall();
        auction = launch.auction();
        if (flow != null) {
            // The morning's auction over the stall; Leave or its result's Continue brings the stall back (Phase 17).
            stall.onAuction(() -> {
                auction.begin();
                openAuction();
            });
            auction.onBackAtStall(step -> {
                stall.backAtStall(step);
                router.pop();
                Gdx.graphics.requestRendering();
            });
            // Serving a customer opens their haggle over the stall; its Continue brings the stall back (F6 AC3).
            stall.onServe(() -> {
                flow.begin();
                openHaggle();
            });
            flow.onBackAtStall(step -> {
                stall.backAtStall(step);
                router.pop();
            });
            // Inspect over the haggle; closing it brings the haggle back, which takes the display (Phase 15).
            flow.onInspect(this::openInspect, () -> {
                router.pop();
                Gdx.graphics.requestRendering();
            });
        }
        rebuild();
        platform.onConfigChange(this::rebuild);
        platform.onFocusChange(hasFocus -> {
            if (!hasFocus && flow != null) {
                flow.pause();
                // The shade down, a dialog, split screen: the auction pauses, so nobody bids meanwhile (LC-6).
                auction.pause();
            }
        });
        platform.catchBack(true, this::back);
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
            newerSave = new NewerSaveScreen(styles, platform, launch.newerSaveFound());
            router.root(newerSave);
        } else {
            stallScreen = new StallScreen(styles, stall, platform, modals, this::openSettings);
            router.root(stallScreen);
            if (devTools != null) {
                stallScreen.onCashLongPress(() -> devTools.open(new Dev()));
            }
            // Where the save says (APP-FLOW §1.3): a haggle in progress, or a result owed, over the stall; or the
            // morning's auction, paused as it comes back (F5 AC8), or its result (Phase 17).
            if (flow.active()) {
                openHaggle();
                if (flow.inspecting()) {
                    openInspect();
                }
            } else if (auction.active()) {
                openAuction();
            }
            if (open.contains(ScreenRouter.Kind.SETTINGS)) {
                openSettings();
            }
            launch.showCards(styles, modals, () -> router.top().shown());
        }
        dispatcher = new BackDispatcher(router, modals, () -> stallScreen.askLeave(), () -> flow.backFromHaggle(),
                () -> flow.closeInspect(), () -> newerSave.back());
        if (auction != null) {
            dispatcher.row(ScreenRouter.Kind.AUCTION, auction::back);
        }
        Gdx.graphics.requestRendering();
    }

    /** The served customer's haggle over the stall, showing its own card, if any, once it's on top. */
    private void openHaggle() {
        HaggleScreen haggle = new HaggleScreen(styles, flow, platform, pack.steps(), modals, this::openSettings);
        if (devTools != null) {
            haggle.onCashLongPress(() -> devTools.open(new Dev()));
        }
        router.push(haggle);
        haggle.shown();
        Gdx.graphics.requestRendering();
    }

    /** The morning's auction over the stall, showing its own card, if any, once it's on top (APP-FLOW row 5). */
    private void openAuction() {
        AuctionScreen screen = new AuctionScreen(styles, auction, platform, modals, this::openSettings);
        router.push(screen);
        screen.shown();
        Gdx.graphics.requestRendering();
    }

    /** Inspect over the haggle, showing the haggle's item once it's on top (APP-FLOW row 4; Phase 15). */
    private void openInspect() {
        InspectScreen inspect = new InspectScreen(styles, flow, platform, modals, this::openSettings);
        router.push(inspect);
        inspect.shown();
        Gdx.graphics.requestRendering();
    }

    /** Settings over the stall, or over the haggle, which stays paused under it (APP-FLOW row 9; F16 AC1). */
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
        launch.firstFrameDrawn();
        if (RenderOnDemand.needsAnotherFrame(app)) {
            Gdx.graphics.requestRendering();
        }
        frameTimes.add(System.nanoTime() - started);
    }

    /** Going to the background: what's queued reaches the disk, for at most 2 s (TD-38). */
    @Override
    public void pause() {
        if (auction != null) {
            // To the background: the auction pauses, and is saved paused before the drain (F5 AC8).
            auction.pause();
        }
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
