package io.github.rameshkumark24.bazaarboss.android;

import android.content.Intent;
import android.os.Bundle;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import io.github.rameshkumark24.bazaarboss.core.app.BazaarBossGame;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveDisk;
import io.github.rameshkumark24.bazaarboss.devtools.DevMenu;

/** Debug builds: plugs the dev tools in, before the game starts (LLD §1). The release build's twin does nothing. */
final class DevToolsHook {

    private static final String SLOW_COMMIT = "slowCommit";
    private static final String DROP_GL_CONTEXT = "dropGlContext";

    private DevToolsHook() {
    }

    static void install(BazaarBossGame game) {
        game.setDevTools(new DevMenu());
        Log.i("BazaarBoss", DevMenu.describe());
    }

    /** What a launch may carry into the game: the two dev switches below, and nothing else (SECURITY S-2). */
    static Bundle extras(Intent intent) {
        Bundle extras = new Bundle();
        extras.putInt(SLOW_COMMIT, intent.getIntExtra(SLOW_COMMIT, 0));
        extras.putBoolean(DROP_GL_CONTEXT, intent.getBooleanExtra(DROP_GL_CONTEXT, false));
        return extras;
    }

    /**
     * With the launch extra {@code slowCommit}, each save waits this many milliseconds just before its rename, as on a
     * slow phone, so a tap can land while one is still being written (LC-4): {@code am start -n … --ei slowCommit
     * 2000}. The save writer is the process's, so it takes the launch that starts the process.
     */
    static FileSaveDisk.Replace replace(Intent intent, FileSaveDisk.Replace real) {
        int ms = intent == null ? 0 : intent.getIntExtra(SLOW_COMMIT, 0);
        if (ms <= 0) {
            return real;
        }
        Log.i("BazaarBoss", "dev: every save waits " + ms + " ms before its rename (slowCommit)");
        return (from, to) -> {
            SystemClock.sleep(ms);
            return real.replace(from, to);
        };
    }

    /**
     * After libGDX's initialize(). With the launch extra {@code dropGlContext}, the GL context isn't kept on pause,
     * as some phones do, so Home and back on the emulator loses it, and every drawn texture must draw itself
     * again (K15, LC-5): {@code am start -n … --ez dropGlContext true}.
     */
    static void afterInitialize(Intent intent, View view) {
        if (intent != null && intent.getBooleanExtra(DROP_GL_CONTEXT, false) && view instanceof GLSurfaceView) {
            ((GLSurfaceView) view).setPreserveEGLContextOnPause(false);
            Log.i("BazaarBoss", "dev: the GL context isn't kept on pause (dropGlContext)");
        }
    }
}
