package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import io.github.rameshkumark24.bazaarboss.core.testing.RecordingPlatform;
import java.io.File;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The game's own lifecycle, where no launch has happened yet. */
class BazaarBossGameTest {

    /**
     * Android can stop a launcher, bring it back and stop it again before libGDX has a surface to make the game on, and
     * libGDX passes each of them on. Another app can do it at will, by opening the game again and again (SECURITY S-2).
     */
    @Test
    void stoppedAndBroughtBackBeforeItIsMade_theGameWaits(@TempDir File folder) {
        BazaarBossGame game = new BazaarBossGame(new RecordingPlatform(folder));
        assertDoesNotThrow(() -> {
            game.pause();
            game.resume();
            game.pause();
            game.dispose();
        });
    }
}
