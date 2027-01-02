package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.core.persist.SeenSaveMarker;
import io.github.rameshkumark24.bazaarboss.core.persist.TestWriters;
import io.github.rameshkumark24.bazaarboss.core.testing.RecordingPlatform;
import io.github.rameshkumark24.bazaarboss.logic.game.TimeOfDay;
import java.io.File;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The first launch on real files (PRD F1; APP-FLOW §1.3; EDGE-CASES SV-9): nothing is a game until a voice is tapped. */
class LaunchTest {

    @TempDir
    File phone;
    private Files filesBefore;
    private RecordingPlatform platform;
    private SaveWriter writer;

    @BeforeEach
    void anInstall() {
        filesBefore = Gdx.files;
        // The built pack, as the app's own assets.
        File assets = new File(System.getProperty("repo.root"), "assets");
        Gdx.files = (Files) Proxy.newProxyInstance(Files.class.getClassLoader(), new Class<?>[] {Files.class},
                (proxy, method, args) -> new FileHandle(new File(assets, (String) args[0])));
        platform = new RecordingPlatform(phone);
        writer = TestWriters.on(platform);
    }

    @AfterEach
    void afterwards() {
        assertTrue(writer.awaitIdle(BazaarBossGame.DRAIN_MS));
        Gdx.files = filesBefore;
    }

    @Test
    void aFreshInstall_waitsOnTheVoicePicker_andSavesNothing() {
        Launch launch = launch();
        assertEquals(LaunchRouter.First.VOICE_PICKER, launch.first());
        assertNull(launch.flows(), "no game yet");
        assertFalse(save().exists());
        assertFalse(new SeenSaveMarker(platform.noBackupDir()).present());
        assertEquals(LaunchRouter.First.VOICE_PICKER, launch().first(), "killed there, it's there again");
    }

    /** F1 AC2, AC5: the tap makes the game, on its first haggle, and the next launch comes back to it. */
    @Test
    void aVoiceTapped_startsAndSavesTheGame_andThePickerNeverComesBack() {
        Launch launch = launch();
        launch.startNewGame();
        assertEquals(LaunchRouter.First.GAME, launch.first());
        assertNotNull(launch.flows());
        assertTrue(launch.flows().haggle.active(), "straight into the first haggle");
        Launch again = launch();
        assertTrue(save().isFile());
        assertEquals(LaunchRouter.First.GAME, again.first());
        assertTrue(again.flows().haggle.active(), "the same seller, still there");
    }

    /** SV-9: a save that's gone is a first launch, though this install has had one. */
    @Test
    void theSaveGone_isTheVoicePicker_notABrokenGame() {
        launch().startNewGame();
        assertTrue(writer.awaitIdle(BazaarBossGame.DRAIN_MS));
        assertTrue(save().delete());
        Launch again = launch();
        assertEquals(LaunchRouter.First.VOICE_PICKER, again.first());
        assertNull(again.flows());
    }

    /** F23's light: morning on the voice picker and at the first customer. TimeOfDayTest follows it through the days. */
    @Test
    void theLight_isTheMorning_beforeTheGameAndAsItStarts() {
        Launch launch = launch();
        assertEquals(TimeOfDay.MORNING, launch.timeOfDay());
        launch.startNewGame();
        assertEquals(TimeOfDay.MORNING, launch.timeOfDay());
    }

    /** What a tap, the background or coming back asks of the launch: nothing, while there's no game. */
    @Test
    void onThePicker_tapsAndTheBackground_doNothing() {
        Launch launch = launch();
        launch.tapped();
        launch.leaving();
        launch.backOnScreen();
        assertNull(launch.flows());
    }

    private Launch launch() {
        Launch launch = new Launch(platform, writer);
        launch.load();
        launch.firstFrameDrawn();
        return launch;
    }

    private File save() {
        return new File(platform.filesDir(), "save/game.json");
    }
}
