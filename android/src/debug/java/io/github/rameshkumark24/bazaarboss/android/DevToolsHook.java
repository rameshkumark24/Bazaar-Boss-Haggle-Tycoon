package io.github.rameshkumark24.bazaarboss.android;

import android.util.Log;
import io.github.rameshkumark24.bazaarboss.core.app.BazaarBossGame;
import io.github.rameshkumark24.bazaarboss.devtools.DevMenu;

/** Debug builds: plugs the dev tools in, before the game starts (LLD §1). The release build's twin does nothing. */
final class DevToolsHook {

    private DevToolsHook() {
    }

    static void install(BazaarBossGame game) {
        game.setDevTools(new DevMenu());
        Log.i("BazaarBoss", DevMenu.describe());
    }
}
