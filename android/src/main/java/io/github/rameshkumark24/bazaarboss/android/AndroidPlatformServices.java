package io.github.rameshkumark24.bazaarboss.android;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import androidx.core.content.FileProvider;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.math.Rectangle;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveDisk;
import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.platform.FocusListener;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * What Android does for the game (LLD §3.1; TRD TD-35). Back on Android 13+ comes through the launcher's own
 * OnBackInvokedCallback, as libGDX's never asks for a frame (Phase 4). The insets come from the view's
 * WindowInsets, system bars and cutout both; libGDX's leave the bars out. Everything goes through this
 * activity's own application, never libGDX's {@code Gdx} statics, which another launcher can take over (LC-1).
 */
final class AndroidPlatformServices implements PlatformServices {

    private final AndroidApplication app;
    private volatile Insets insets = Insets.NONE;
    private volatile FocusListener focusListener;
    private volatile Runnable configListener;
    private View view;
    /** The registered OnBackInvokedCallback, on Android 13+; typed Object so older Androids never load it. */
    private Object backCallback;

    AndroidPlatformServices(AndroidApplication app) {
        this.app = app;
    }

    /** Called once the libGDX view exists: from then on its insets are read as they change. */
    void attach(View gameView) {
        this.view = gameView;
        gameView.setOnApplyWindowInsetsListener((v, windowInsets) -> {
            Insets read = read(windowInsets);
            if (!read.equals(insets)) {
                insets = read;
                app.getGraphics().requestRendering();
            }
            return windowInsets;
        });
        gameView.requestApplyInsets();
    }

    /** From AndroidLauncher.onWindowFocusChanged. */
    void focusChanged(boolean hasFocus) {
        FocusListener listener = focusListener;
        if (listener != null) {
            app.postRunnable(() -> listener.focusChanged(hasFocus));
        }
    }

    @Override
    public void post(Runnable task) {
        app.postRunnable(task);
    }

    /** From AndroidLauncher.onConfigurationChanged. */
    void configChanged() {
        Runnable listener = configListener;
        if (listener != null) {
            app.postRunnable(listener);
        }
    }

    @Override
    public float fontScale() {
        return app.getResources().getConfiguration().fontScale;
    }

    @Override
    public float density() {
        return app.getResources().getDisplayMetrics().density;
    }

    @Override
    public float animatorScale() {
        return Settings.Global.getFloat(app.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
    }

    @Override
    public Insets safeInsets() {
        return insets;
    }

    @Override
    public void catchBack(boolean on, Runnable onBack) {
        if (Build.VERSION.SDK_INT >= 33) {
            app.runOnUiThread(() -> catchBackOnUiThread(on, onBack));
        } else {
            app.getInput().setCatchKey(Input.Keys.BACK, on);
        }
    }

    @Override
    public boolean backComesAsKey() {
        return Build.VERSION.SDK_INT < 33;
    }

    @Override
    public void excludeFromBackGesture(Rectangle... areas) {
        View target = view;
        if (Build.VERSION.SDK_INT < 29 || target == null) {
            return;
        }
        List<Rect> rects = new ArrayList<>();
        for (Rectangle area : areas) {
            rects.add(new Rect(Math.round(area.x), Math.round(area.y), Math.round(area.x + area.width),
                    Math.round(area.y + area.height)));
        }
        app.runOnUiThread(() -> target.setSystemGestureExclusionRects(rects));
    }

    /**
     * The game view's content description. TalkBack says it once, as it comes to the view, the only one there is. At a
     * cold start it can be there before these words are, so the view is a live region too: it says them as they come
     * ({@code announceForAccessibility} is deprecated in API 36). Always set, for a reader turned on mid-game.
     */
    @Override
    public void tellScreenReader(String words) {
        app.runOnUiThread(() -> {
            view.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            view.setContentDescription(words);
        });
    }

    @Override
    public void onFocusChange(FocusListener listener) {
        this.focusListener = listener;
    }

    @Override
    public void onConfigChange(Runnable onChange) {
        this.configListener = onChange;
    }

    @Override
    @SuppressWarnings("deprecation")
    public AppVersions versions() {
        try {
            PackageInfo info = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
            int code = Build.VERSION.SDK_INT >= 28 ? (int) info.getLongVersionCode() : info.versionCode;
            return new AppVersions(code, info.versionName,
                    "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        } catch (PackageManager.NameNotFoundException e) {
            throw new IllegalStateException("the app can't find its own package", e);
        }
    }

    @Override
    public void openUrl(String url, Runnable noBrowser) {
        app.runOnUiThread(() -> {
            try {
                app.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException e) {
                app.postRunnable(noBrowser);
            }
        });
    }

    @Override
    public void composeEmail(String to, String subject, String body, Runnable noApp) {
        app.runOnUiThread(() -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + to));
            intent.putExtra(Intent.EXTRA_EMAIL, new String[] {to});
            intent.putExtra(Intent.EXTRA_SUBJECT, subject);
            intent.putExtra(Intent.EXTRA_TEXT, body);
            try {
                app.startActivity(intent);
            } catch (ActivityNotFoundException e) {
                app.postRunnable(noApp);
            }
        });
    }

    @Override
    public void shareImage(File png, String text, Runnable failed) {
        // The authority the manifest gives the FileProvider: the applicationId's own (BR-5).
        Uri card = FileProvider.getUriForFile(app, app.getPackageName() + ".share", png);
        Intent send = new Intent(Intent.ACTION_SEND).setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, card)
                .putExtra(Intent.EXTRA_TEXT, text);
        openShareSheet(send, card, failed);
    }

    @Override
    public void shareText(String text, Runnable failed) {
        openShareSheet(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null,
                failed);
    }

    /**
     * Android's chooser over this share. A file's read is granted on both intents, with the file as the clip too: the
     * grant travels with the clip, and some choosers pass on only one of the two (HO-4).
     */
    private void openShareSheet(Intent send, Uri file, Runnable failed) {
        Intent sheet = Intent.createChooser(send, null);
        if (file != null) {
            for (Intent intent : new Intent[] {send, sheet}) {
                intent.setClipData(ClipData.newRawUri(null, file));
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
        }
        app.runOnUiThread(() -> {
            try {
                app.startActivity(sheet);
            } catch (ActivityNotFoundException e) {
                app.postRunnable(failed);
            }
        });
    }

    @Override
    public File cacheDir() {
        return app.getCacheDir();
    }

    @Override
    public File filesDir() {
        return app.getFilesDir();
    }

    @Override
    public File noBackupDir() {
        return app.getNoBackupFilesDir();
    }

    @Override
    public FileSaveDisk.Replace replace() {
        return DevToolsHook.replace(app.getIntent(), FileSaveDisk.RENAME);
    }

    /** On the UI thread: one callback at most, registered while the game catches back. */
    private void catchBackOnUiThread(boolean on, Runnable onBack) {
        if (Build.VERSION.SDK_INT < 33) {
            return;
        }
        OnBackInvokedDispatcher dispatcher = app.getOnBackInvokedDispatcher();
        if (backCallback != null) {
            dispatcher.unregisterOnBackInvokedCallback((OnBackInvokedCallback) backCallback);
            backCallback = null;
        }
        if (on) {
            // postRunnable also asks for a frame, which libGDX's own callback doesn't (TD-35).
            OnBackInvokedCallback callback = () -> app.postRunnable(onBack);
            dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            backCallback = callback;
        }
    }

    /** The system bars and the cutout together, in pixels. */
    @SuppressWarnings("deprecation")
    private static Insets read(WindowInsets windowInsets) {
        if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets bars = windowInsets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return new Insets(bars.top, bars.bottom, bars.left, bars.right);
        }
        int top = windowInsets.getSystemWindowInsetTop();
        int bottom = windowInsets.getSystemWindowInsetBottom();
        int left = windowInsets.getSystemWindowInsetLeft();
        int right = windowInsets.getSystemWindowInsetRight();
        if (Build.VERSION.SDK_INT >= 28) {
            DisplayCutout cutout = windowInsets.getDisplayCutout();
            if (cutout != null) {
                top = Math.max(top, cutout.getSafeInsetTop());
                bottom = Math.max(bottom, cutout.getSafeInsetBottom());
                left = Math.max(left, cutout.getSafeInsetLeft());
                right = Math.max(right, cutout.getSafeInsetRight());
            }
        }
        return new Insets(top, bottom, left, right);
    }
}
