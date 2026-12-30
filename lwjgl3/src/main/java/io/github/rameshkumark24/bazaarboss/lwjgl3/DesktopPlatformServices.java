package io.github.rameshkumark24.bazaarboss.lwjgl3;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveDisk;
import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.platform.FocusListener;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * The desktop window's stand-in for the phone (development only). A dp is a pixel unless the
 * {@code bazaarboss.density} property says otherwise; {@code bazaarboss.fontScale} plays Android's font scale.
 * Escape plays back. The window has no bars, no gestures and no focus loss worth pausing for.
 */
final class DesktopPlatformServices implements PlatformServices {

    /** The desktop's saves are its own, so its number only has to stay put. */
    private static final int VERSION_CODE = 1;

    @Override
    public float fontScale() {
        return Float.parseFloat(System.getProperty("bazaarboss.fontScale", "1"));
    }

    /** As Android's "Remove animations" with {@code -Dbazaarboss.animatorScale=0}; 1 otherwise. */
    @Override
    public float animatorScale() {
        return Float.parseFloat(System.getProperty("bazaarboss.animatorScale", "1"));
    }

    @Override
    public float density() {
        return Float.parseFloat(System.getProperty("bazaarboss.density", "1"));
    }

    @Override
    public Insets safeInsets() {
        return Insets.NONE;
    }

    @Override
    public void catchBack(boolean on, Runnable onBack) {
        // Back arrives as the Escape key, which the game reads itself (backComesAsKey).
    }

    @Override
    public boolean backComesAsKey() {
        return true;
    }

    @Override
    public void excludeFromBackGesture(Rectangle... areas) {
        // No back gesture on the desktop.
    }

    @Override
    public void tellScreenReader(String words) {
        // The development window has none.
    }

    @Override
    public void onFocusChange(FocusListener listener) {
        // The desktop window never pauses the game on focus loss: it's a development tool.
    }

    @Override
    public void onConfigChange(Runnable onChange) {
        // The properties are read once, at start.
    }

    @Override
    public void post(Runnable task) {
        // One window, and no duplicate launcher to repoint Gdx.app.
        Gdx.app.postRunnable(task);
    }

    @Override
    public AppVersions versions() {
        return new AppVersions(VERSION_CODE, "desktop", "a desktop window");
    }

    /** The desktop's own browser, through libGDX; a window with none shows the address. */
    @Override
    public void openUrl(String url, Runnable noBrowser) {
        if (!Gdx.net.openURI(url)) {
            noBrowser.run();
        }
    }

    @Override
    public File filesDir() {
        return new File(System.getProperty("user.home"), ".bazaar-boss-dev");
    }

    /** The desktop has no Auto Backup: a folder beside the save stands in for Android's no-backup folder. */
    @Override
    public File noBackupDir() {
        return new File(filesDir(), "no-backup");
    }

    /** The desktop window is for development: the mail program gets the address only. */
    @Override
    public void composeEmail(String to, String subject, String body, Runnable noApp) {
        if (!Gdx.net.openURI("mailto:" + to)) {
            noApp.run();
        }
    }

    /** No share sheet on the desktop: the game says "Couldn't share", which is how that card is seen here. */
    @Override
    public void shareImage(File png, String text, Runnable failed) {
        Gdx.app.log("BazaarBoss", "to share: " + png + ": " + text);
        failed.run();
    }

    @Override
    public void shareText(String text, Runnable failed) {
        Gdx.app.log("BazaarBoss", "to share: " + text);
        failed.run();
    }

    @Override
    public File cacheDir() {
        return new File(filesDir(), "cache");
    }

    @Override
    public FileSaveDisk.Replace replace() {
        // Windows can't rename over a file, so a replacing move, atomic where the disk allows (SV-4).
        return (from, to) -> {
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            return true;
        };
    }
}
