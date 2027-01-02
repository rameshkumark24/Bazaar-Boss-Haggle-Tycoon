package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.audio.Cues;
import io.github.rameshkumark24.bazaarboss.core.persist.PreferencesSettings;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.core.persist.SeenSaveMarker;
import io.github.rameshkumark24.bazaarboss.core.persist.SettingsStore;
import io.github.rameshkumark24.bazaarboss.core.persist.TestWriters;
import io.github.rameshkumark24.bazaarboss.core.platform.Sfx;
import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import io.github.rameshkumark24.bazaarboss.core.report.LineReports;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.share.PlainSharing;
import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.testing.MapPreferences;
import io.github.rameshkumark24.bazaarboss.core.testing.RecordingPlatform;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Genie;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.TapListener;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The app as a launch makes it, on the JVM: the real launch, flows, screens, router and cards, over real save files,
 * with nothing drawn. So a test can press back on a screen, or kill the game there, and see where the player lands
 * (APP-FLOW §1.3, §1.7). What a screen looks like still takes the emulator (LLD §7.6).
 */
final class WholeApp implements AutoCloseable {

    private final FakeGl gl = new FakeGl();
    private final Files filesBefore = Gdx.files;
    private final RecordingPlatform phone;
    private final SaveWriter writer;
    private final Styles styles;
    /** The same with the genie turned off (F22): only an app in the real faces has it. */
    private final Styles withoutGenie;
    private MapPreferences preferences = new MapPreferences();
    private SettingsStore store;
    private StartOver startOver;
    private PlayerSettings settings;
    private Launch launch;
    private Screens screens;
    private Group layers;
    private Stage stage;
    /** What this phone's player has heard and felt since the launch, in order. */
    private final List<SoundId> heard = new ArrayList<>();
    private final List<Integer> pulses = new ArrayList<>();
    /** How many times whatever was playing was stopped. */
    private int hushed;

    /** @param folder this phone's files */
    WholeApp(File folder) {
        this(folder, null);
    }

    /** @param realFacesAt the game's own faces at this text size, for a test that measures words; null: a made-up one */
    WholeApp(File folder, TextSize realFacesAt) {
        try {
            styles = realFacesAt == null ? FakeGl.styles(folder) : FakeGl.realStyles(realFacesAt);
            withoutGenie = realFacesAt == null ? null : FakeGl.withoutGenie(realFacesAt);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        File assets = new File(System.getProperty("repo.root"), "assets");
        Gdx.files = (Files) Proxy.newProxyInstance(Files.class.getClassLoader(), new Class<?>[] {Files.class},
                (proxy, method, args) -> new FileHandle(new File(assets, (String) args[0])));
        phone = new RecordingPlatform(folder);
        writer = TestWriters.on(phone);
    }

    /** This save on the phone before it launches, in place of the one there. */
    WholeApp holding(byte[] save) {
        settle();
        File file = new File(phone.filesDir(), "save/game.json");
        try {
            java.nio.file.Files.createDirectories(file.toPath().getParent());
            java.nio.file.Files.write(file.toPath(), save);
            // This install's own save: without the marker, the launch would take it for a restored one.
            new SeenSaveMarker(phone.noBackupDir()).write();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return this;
    }

    /** A launch, from what the phone's files hold: the game before it, if any, was killed where it stood. */
    WholeApp launch() {
        settle();
        preferences = preferences.afterARestart();
        store = new PreferencesSettings(preferences);
        startOver = new StartOver(phone, writer, store, this::open);
        open();
        return this;
    }

    /** What the game's own open() does: the settings, the launch and the screens, from what the phone holds. */
    private void open() {
        settings = new PlayerSettings(store, Strings::load);
        launch = new Launch(phone, writer, Clocks.SLICE_DAY);
        launch.load();
        launch.firstFrameDrawn();
        heard.clear();
        pulses.clear();
        hushed = 0;
        screens = new Screens(phone, launch, settings, PlainSharing.on(phone, () -> 0),
                new Cues(settings, new Ears(), pulses::add), startOver, null);
        rebuild();
    }

    /** Every screen made again, as after a new text size (DV-7). */
    void rebuild() {
        layers = new Group();
        stage = new Stage(new ScreenViewport(), FakeGl.batch(() -> { }));
        stage.addActor(layers);
        screens.build(settings.now().genieOn() ? styles : withoutGenie, layers);
    }

    /** The window is too small to play in, as half of a split screen is, or big enough again (DV-6). */
    void window(boolean tooSmall) {
        screens.window(tooSmall);
        settle();
    }

    /** The phone's screen is this big, in dp, and the game has laid itself out on it. */
    void size(int width, int height) {
        stage.getViewport().update(width, height, true);
        layers.setSize(width, height);
        // A wrapped line settles once it knows its width: the game draws another frame until all have.
        for (int frame = 0; frame < 4; frame++) {
            stage.draw();
        }
    }

    /** The screen's middle, dragged to its end by the player. Needs {@link #size} first. */
    void scrollToTheEnd() {
        for (Actor child : ((Group) screen()).getChildren()) {
            if (child instanceof ScrollPane) {
                ScrollPane middle = (ScrollPane) child;
                middle.setScrollY(middle.getMaxY());
                middle.updateVisualScroll();
                stage.draw();
                return;
            }
        }
        throw new AssertionError("nothing scrolls on " + top());
    }

    /** Every word on the screen the player sees, in no order: its labels, and its buttons by name. */
    List<String> words() {
        List<String> words = new ArrayList<>();
        read(screen(), words);
        Collections.sort(words);
        return words;
    }

    /** Every word on the card that's up, from the top. */
    List<String> cardWords() {
        List<String> words = new ArrayList<>();
        read(card(), words);
        return words;
    }

    private static void read(Actor actor, List<String> words) {
        if (!actor.isVisible()) {
            return;
        }
        if (actor instanceof GameButton) {
            words.add(((GameButton) actor).accessibleName());
        } else if (actor instanceof DfLabel) {
            words.add(((DfLabel) actor).getText().toString());
        } else if (actor instanceof Group) {
            for (Actor child : ((Group) actor).getChildren()) {
                read(child, words);
            }
        }
    }

    /** How far up the screen what says this is, in dp from the bottom. */
    float heightOf(String says) {
        Actor found = saying(screen(), says);
        if (found == null) {
            throw new AssertionError("nothing says “" + says + "” on " + top());
        }
        return found.localToStageCoordinates(new Vector2()).y;
    }

    boolean smallWindowUp() {
        return ((SmallWindow) layers.getChild(0)).isUp();
    }

    /** This long goes by on the stage, a frame at a time, and each step it takes is saved. */
    void time(float seconds) {
        for (float gone = 0; gone < seconds; gone += 0.05f) {
            stage.act(0.05f);
            settle();
        }
    }

    /** Back, once: as the key or the gesture brings it. */
    void back() {
        backAlone();
        settle();
    }

    /** Back, with nothing more reaching the disk. */
    void backAlone() {
        screens.back();
    }

    /** What's queued reaches the disk, and the flows hear of it, until nothing more comes of it. */
    void settle() {
        for (int i = 0; i < 3; i++) {
            if (!writer.awaitIdle(BazaarBossGame.DRAIN_MS)) {
                throw new AssertionError("the writer never finished");
            }
            phone.frame();
        }
    }

    Flows flows() {
        return launch.flows();
    }

    RecordingPlatform phone() {
        return phone;
    }

    PlayerSettings settings() {
        return settings;
    }

    List<SoundId> heard() {
        return heard;
    }

    List<Integer> pulses() {
        return pulses;
    }

    int hushed() {
        return hushed;
    }

    int exits() {
        return gl.exits();
    }

    /** The screen the player sees, under any card. */
    ScreenRouter.Kind top() {
        return ((ScreenRouter.Screen) screen()).kind();
    }

    /** The one on top is its layer's last; one still fading out lies under it. */
    private Actor screen() {
        return ((Group) layer(0)).getChildren().peek();
    }

    /** The screens, 0, or the cards over them, 1, under the small window's card. */
    private Actor layer(int index) {
        return ((Group) layers.getChild(0)).getChild(index);
    }

    boolean cardUp() {
        return cards().isShowing();
    }

    /** Fails unless this line is on the card that's up. */
    void says(String lineId) {
        if (!cardUp() || saying(card(), Strings.text(lineId)) == null) {
            throw new AssertionError("no card says “" + Strings.text(lineId) + "” over " + top());
        }
    }

    /**
     * A tap on what says this, on the screen or on the card over it: a button, by its label or an icon's name, or a row
     * or a tile, by any of its words.
     */
    void tap(String says) {
        tapAlone(says);
        settle();
    }

    /** The tap, with what it asked of the disk still to come. */
    void tapAlone(String says) {
        Actor found = saying(cardUp() ? card() : screen(), says);
        while (found != null && !taps(found)) {
            found = found.getParent();
        }
        if (found == null) {
            throw new AssertionError("nothing to tap says “" + says + "” on " + top());
        }
        tapOn(found);
    }

    private static void tapOn(Actor found) {
        for (InputEvent.Type type : new InputEvent.Type[] {InputEvent.Type.touchDown, InputEvent.Type.touchUp}) {
            InputEvent event = new InputEvent();
            event.setType(type);
            event.setTouchFocus(false);
            found.fire(event);
        }
    }

    /** Each voiced line the player can see on the screen or its card: its words, by the ID a report would name. */
    Map<String, String> voicedLines() {
        Map<String, String> lines = new TreeMap<>();
        for (DfLabel label : labels()) {
            if (label.lineId() != null) {
                lines.put(label.lineId(), label.getText().toString());
            }
        }
        return lines;
    }

    /** The words on the screen and its card that no report could name: what isn't a voiced line. */
    List<String> unvoicedWords() {
        List<String> words = new ArrayList<>();
        for (DfLabel label : labels()) {
            if (label.lineId() == null) {
                words.add(label.getText().toString());
            }
        }
        return words;
    }

    /** The labels that show a voiced line, laid out. */
    List<DfLabel> voicedLabels() {
        List<DfLabel> voiced = new ArrayList<>();
        for (DfLabel label : labels()) {
            if (label.lineId() != null) {
                voiced.add(label);
            }
        }
        return voiced;
    }

    Styles styles() {
        return styles;
    }

    /** Every genie the player can see, on the screen and on the card over it (F22). */
    List<Genie> genies() {
        List<Genie> genies = new ArrayList<>();
        find(screen(), genies);
        if (cardUp()) {
            find(card(), genies);
        }
        return genies;
    }

    private static void find(Actor actor, List<Genie> genies) {
        if (actor.isVisible() && actor instanceof Genie) {
            genies.add((Genie) actor);
        } else if (actor.isVisible() && actor instanceof Group) {
            for (Actor child : ((Group) actor).getChildren()) {
                find(child, genies);
            }
        }
    }

    /** A tap on the one genie there is. False if it takes none. */
    boolean tapGenie() {
        Genie genie = genies().get(0);
        if (!taps(genie)) {
            return false;
        }
        tapOn(genie);
        settle();
        return true;
    }

    private List<DfLabel> labels() {
        List<DfLabel> labels = new ArrayList<>();
        collect(screen(), labels);
        if (cardUp()) {
            collect(card(), labels);
        }
        return labels;
    }

    private static void collect(Actor actor, List<DfLabel> labels) {
        if (actor instanceof DfLabel) {
            labels.add((DfLabel) actor);
        } else if (actor instanceof Group && actor.isVisible()) {
            for (Actor child : ((Group) actor).getChildren()) {
                collect(child, labels);
            }
        }
    }

    /**
     * A finger down on what says this, held for a long press, then lifted. Needs {@link #size} first: it goes by where
     * things are, as a finger does. True if something heard the long press.
     */
    boolean longPress(String says) {
        Actor on = saying(cardUp() ? card() : screen(), says);
        if (on == null) {
            throw new AssertionError("nothing says “" + says + "” on " + top());
        }
        Vector2 at = on.localToStageCoordinates(new Vector2(on.getWidth() / 2, on.getHeight() / 2));
        Vector2 finger = stage.stageToScreenCoordinates(new Vector2(at));
        stage.touchDown((int) finger.x, (int) finger.y, 0, 0);
        boolean heard = false;
        Group over = (Group) layers.getChild(0);
        for (EventListener listener : over.getListeners()) {
            if (listener instanceof LineReports) {
                heard = ((LineReports) listener).longPress(over, at.x, at.y);
            }
        }
        stage.touchUp((int) finger.x, (int) finger.y, 0, 0);
        settle();
        return heard;
    }

    /** The card that's up: one fading out is still under it. */
    private Actor card() {
        return cards().getChildren().peek();
    }

    private ModalLayer cards() {
        return (ModalLayer) layer(1);
    }

    private static boolean taps(Actor actor) {
        for (EventListener listener : actor.getListeners()) {
            if (listener instanceof TapListener) {
                return true;
            }
        }
        return false;
    }

    private static Actor saying(Actor in, String says) {
        if (in instanceof GameButton ? ((GameButton) in).accessibleName().equals(says)
                : in instanceof DfLabel && ((DfLabel) in).getText().toString().equals(says)) {
            return in;
        }
        if (in instanceof Group) {
            for (Actor child : ((Group) in).getChildren()) {
                Actor found = saying(child, says);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** Writes down every sound, and each time they're all stopped. */
    private final class Ears implements Sfx {
        @Override
        public void play(SoundId sound) {
            heard.add(sound);
        }

        @Override
        public void stopAll() {
            hushed++;
        }
    }

    @Override
    public void close() {
        settle();
        Gdx.files = filesBefore;
        gl.close();
    }
}
