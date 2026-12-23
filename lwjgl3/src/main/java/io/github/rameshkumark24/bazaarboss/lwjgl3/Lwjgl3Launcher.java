package io.github.rameshkumark24.bazaarboss.lwjgl3;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import io.github.rameshkumark24.bazaarboss.core.app.BazaarBossGame;
import io.github.rameshkumark24.bazaarboss.devtools.DevMenu;

/** Starts the game in a portrait desktop window, for development only. */
public final class Lwjgl3Launcher {

    private Lwjgl3Launcher() {
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Bazaar Boss (dev)");
        config.setWindowedMode(405, 720);
        // The settings beside the desktop's own save (DesktopPlatformServices.filesDir).
        config.setPreferencesConfig(".bazaar-boss-dev/", Files.FileType.External);
        BazaarBossGame game = new BazaarBossGame(new DesktopPlatformServices());
        // The desktop window is for development: the dev menu is always in (LLD §1).
        game.setDevTools(new DevMenu());
        new Lwjgl3Application(game, config);
    }
}
