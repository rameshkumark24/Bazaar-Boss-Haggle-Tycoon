package io.github.rameshkumark24.bazaarboss.android;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.WindowManager;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import io.github.rameshkumark24.bazaarboss.core.app.BazaarBossGame;
import io.github.rameshkumark24.bazaarboss.core.report.CrashHandler;
import java.lang.ref.WeakReference;

/** The Android entry point: hands the screen to the libGDX game. One game per process (LC-1). */
public class AndroidLauncher extends AndroidApplication {

    /** The launcher holding the game, if any. A second one closes itself (LC-1). Main thread only. */
    private static WeakReference<AndroidLauncher> live = new WeakReference<>(null);

    private AndroidPlatformServices platform;

    @Override
    @SuppressWarnings("deprecation") // FLAG_FULLSCREEN, which libGDX sets and this clears
    protected void onCreate(Bundle savedInstanceState) {
        dropExtras(getIntent());
        super.onCreate(savedInstanceState);
        // Release builds log nothing (TRD §10): only a debuggable build logs, and the merged-manifest guard
        // refuses a debuggable release. Set before initialize(), so libGDX's own start-up lines go too.
        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
            setLogLevel(Application.LOG_NONE);
        }
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        // Keep the system bars visible, so Android never shows its "Viewing full screen"
        // notice over the first screen (PRD F1; TRD TD-25). libGDX defaults this to true.
        config.useImmersiveMode = false;
        // The game never reads motion sensors; libGDX turns these on by default (battery).
        config.useAccelerometer = false;
        config.useCompass = false;
        if (isDuplicate()) {
            // libGDX's onDestroy() needs initialize() to have run, or it crashes the process, the live game
            // with it. So this copy starts an empty application with no sound, and goes at once.
            config.disableAudio = true;
            initialize(new ApplicationAdapter() {
            }, config);
            finish();
            return;
        }
        live = new WeakReference<>(this);
        platform = new AndroidPlatformServices(this);
        // Before the game starts, so a crash while it loads leaves its note too (F19; SV-6).
        CrashHandler.install(platform.filesDir(), platform.versions());
        BazaarBossGame game = new BazaarBossGame(platform);
        // Before initialize(), so the first screen already has the dev menu in a debug build.
        DevToolsHook.install(game);
        initialize(game, config);
        platform.attach(graphics.getView());
        DevToolsHook.afterInitialize(getIntent(), graphics.getView());
        // libGDX's initialize() always sets FLAG_FULLSCREEN, which hides the status bar.
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (platform != null) {
            platform.focusChanged(hasFocus);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (platform != null) {
            platform.configChanged();
        }
    }

    /**
     * Any app can open the game and attach what it likes. Android reads that again as the launcher closes, and an
     * object of a class the game doesn't have crashes it there (SECURITY S-2). The game needs none of it.
     */
    private static void dropExtras(Intent intent) {
        if (intent != null) {
            intent.replaceExtras(DevToolsHook.extras(intent));
        }
    }

    /**
     * LC-1. {@code singleTask} should leave no second launcher; this catches one anyway: a launcher while
     * another lives in this process, or an icon tap Android stacked on the running game instead of bringing
     * it forward. A launcher that is finishing, or destroyed by a rebuild, doesn't count.
     */
    private boolean isDuplicate() {
        AndroidLauncher other = live.get();
        if (other != null && other != this && !other.isFinishing() && !other.isDestroyed()) {
            return true;
        }
        Intent intent = getIntent();
        return !isTaskRoot() && intent != null && intent.hasCategory(Intent.CATEGORY_LAUNCHER)
                && Intent.ACTION_MAIN.equals(intent.getAction());
    }
}
