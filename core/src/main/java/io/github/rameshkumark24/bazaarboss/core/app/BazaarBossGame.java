package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleScreen;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveFiles;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveFolder;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFiles;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveLoader;
import java.io.IOException;
import java.security.SecureRandom;

/**
 * The game: the shell around the slice's one screen (LLD §1; TRD §4.10). At start it waits for the process's
 * writer to finish anything an earlier game left, then loads the save: a first launch or an unreadable save
 * starts a new game, a newer save blocks the game untouched (F15 AC7). Every frame is drawn on demand; a font
 * or display size change rebuilds the styles and the screen, while the game and the flow carry on (LC-2).
 */
public class BazaarBossGame extends ApplicationAdapter {

    /** A new game waits this long for the writer before loading, and pause() drains it (TD-38). */
    static final long DRAIN_MS = 2_000;

    private final PlatformServices platform;
    private Fonts fonts;
    private Styles styles;
    private Stage stage;
    private SaveWriter writer;
    private ContentPack pack;
    /** Null while a newer save blocks the game. */
    private HaggleFlow flow;
    private HaggleScreen screen;
    private NewerSaveScreen blocked;
    /** A new game replaced a save nobody could read: the first screen says so. */
    private boolean unreadable;

    public BazaarBossGame(PlatformServices platform) {
        this.platform = platform;
    }

    @Override
    public void create() {
        Gdx.graphics.setContinuousRendering(false);
        fonts = new Fonts(Gdx.files.internal("fonts"));
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(new InputMultiplexer(new BackKeys(), stage));
        load();
        rebuild();
        platform.onConfigChange(this::rebuild);
        platform.onFocusChange(hasFocus -> {
            if (!hasFocus && flow != null) {
                flow.pause();
            }
        });
        if (flow != null) {
            platform.catchBack(true, this::back);
        }
    }

    /** The launch's load (TRD §4.10), after the writer has finished what an earlier game queued (LC-1, LC-2). */
    private void load() {
        writer = SaveWriter.shared(platform.filesDir(), platform.replace(), task -> Gdx.app.postRunnable(task));
        writer.awaitIdle(DRAIN_MS);
        FileSaveFiles files = new FileSaveFiles(new SaveFolder(platform.filesDir()));
        pack = ContentPackReader.slice();
        int version = platform.versions().versionCode;
        LoadOutcome loaded = new SaveLoader().load(files, pack, version);
        if (loaded.kind() == LoadOutcome.Kind.NEWER_SAVE) {
            return;
        }
        SaveSink sink = writer.sinkFor(new SaveWriter.Listener() {
            @Override
            public void committed(long seqUpTo) {
                flow.committed(seqUpTo);
            }

            @Override
            public void commitFailed(long seq, SaveProblem problem) {
                flow.commitFailed(seq, problem);
            }
        });
        Game game;
        switch (loaded.kind()) {
            case LOADED:
                game = Game.resume(loaded, pack, sink, version);
                break;
            case UNREADABLE:
                setAside(files);
                unreadable = true;
                game = Game.newGame(pack, new SystemClock(), sink, new SecureRandom().nextLong(), version);
                break;
            case FIRST_LAUNCH:
                game = Game.newGame(pack, new SystemClock(), sink, new SecureRandom().nextLong(), version);
                break;
            default:
                throw new IllegalStateException("the slice's loader doesn't return " + loaded.kind());
        }
        game.warmUp();
        flow = new HaggleFlow(game);
    }

    /** An unreadable save goes to broken/, kept for a report, before a new game takes its place (TRD §4.10). */
    private static void setAside(FileSaveFiles files) {
        try {
            files.moveToBroken(SaveFiles.Slot.GAME);
        } catch (IOException e) {
            // The new game's first commit replaces it; only the copy for a report is lost.
            Gdx.app.error("BazaarBoss", "couldn't move the unreadable save to broken/", e);
        }
    }

    /** Styles for the density and font scale now, and the screen built with them from the flow. */
    private void rebuild() {
        stage.clear();
        if (styles != null) {
            styles.dispose();
        }
        styles = new Styles(fonts, platform.density(), TextSize.forFontScale(platform.fontScale()));
        ((ScreenViewport) stage.getViewport()).setUnitsPerPixel(1f / styles.density);
        stage.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        if (flow == null) {
            blocked = new NewerSaveScreen(styles);
            stage.addActor(blocked);
        } else {
            screen = new HaggleScreen(styles, flow, platform, pack.steps());
            stage.addActor(screen);
            if (unreadable) {
                screen.inform(Strings.UNREADABLE);
                unreadable = false;
            }
        }
        Gdx.graphics.requestRendering();
    }

    private void back() {
        if (screen != null) {
            screen.back();
        } else {
            Gdx.app.exit();
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void render() {
        if (screen != null) {
            screen.setInsets(platform.safeInsets());
        } else if (blocked != null) {
            blocked.setInsets(platform.safeInsets());
        }
        ScreenUtils.clear(Palette.SURFACE);
        stage.act(RenderOnDemand.actTime(Gdx.graphics.getDeltaTime()));
        stage.draw();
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
