package io.github.rameshkumark24.bazaarboss.android;

import android.content.Intent;
import android.opengl.GLSurfaceView;
import android.util.Log;
import android.view.View;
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

    /**
     * After libGDX's initialize(). With the launch extra {@code dropGlContext}, the GL context isn't kept on pause,
     * as some phones do, so Home and back on the emulator loses it, and every drawn texture must draw itself
     * again (K15, LC-5): {@code am start -n … --ez dropGlContext true}.
     */
    static void afterInitialize(Intent intent, View view) {
        if (intent != null && intent.getBooleanExtra("dropGlContext", false) && view instanceof GLSurfaceView) {
            ((GLSurfaceView) view).setPreserveEGLContextOnPause(false);
            Log.i("BazaarBoss", "dev: the GL context isn't kept on pause (dropGlContext)");
        }
    }
}
