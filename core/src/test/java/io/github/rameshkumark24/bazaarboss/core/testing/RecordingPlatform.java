package io.github.rameshkumark24.bazaarboss.core.testing;

import com.badlogic.gdx.math.Rectangle;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveDisk;
import io.github.rameshkumark24.bazaarboss.core.platform.AppVersions;
import io.github.rameshkumark24.bazaarboss.core.platform.FocusListener;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * A phone that writes down exactly what the game hands to another app (LLD §3.2), so a test can check it holds no IDs.
 * With {@link #noApp} nothing takes a hand-off. What's posted to the render thread waits for {@link #frame}.
 */
public final class RecordingPlatform implements PlatformServices {

    /** The words handed to the share sheet, in order. */
    public final List<String> texts = new ArrayList<>();
    /** The picture handed over with each, or null for words alone. */
    public final List<File> pictures = new ArrayList<>();
    /** The emails handed to an email app, in order: the address, the subject, a blank line, the body. */
    public final List<String> emails = new ArrayList<>();
    /** Nothing on this phone takes a hand-off. */
    public boolean noApp;

    private final File folder;
    /** The save writer and the art worker both post, each from its own thread, as they do on a phone. */
    private final Queue<Runnable> posted = new ConcurrentLinkedQueue<>();

    public RecordingPlatform(File folder) {
        this.folder = folder;
    }

    /** Runs what's been posted, and what that posts. */
    public void frame() {
        for (Runnable task = posted.poll(); task != null; task = posted.poll()) {
            task.run();
        }
    }

    @Override
    public void shareImage(File png, String text, Runnable failed) {
        handOver(png, text, failed);
    }

    @Override
    public void shareText(String text, Runnable failed) {
        handOver(null, text, failed);
    }

    private void handOver(File picture, String text, Runnable failed) {
        if (noApp) {
            post(failed);
            return;
        }
        pictures.add(picture);
        texts.add(text);
    }

    @Override
    public void post(Runnable task) {
        posted.add(task);
    }

    @Override
    public File cacheDir() {
        return new File(folder, "cache");
    }

    @Override
    public File filesDir() {
        return new File(folder, "files");
    }

    @Override
    public File noBackupDir() {
        return new File(folder, "no-backup");
    }

    @Override
    public AppVersions versions() {
        return new AppVersions(1, "0.0.1", "Android 16 (API 36)");
    }

    @Override
    public float fontScale() {
        return 1;
    }

    @Override
    public float density() {
        return 1;
    }

    @Override
    public float animatorScale() {
        return 1;
    }

    @Override
    public Insets safeInsets() {
        return Insets.NONE;
    }

    @Override
    public boolean backComesAsKey() {
        return false;
    }

    @Override
    public void catchBack(boolean on, Runnable onBack) {
        // No back on this phone.
    }

    @Override
    public void excludeFromBackGesture(Rectangle... areas) {
        // Nor a back gesture.
    }

    @Override
    public void tellScreenReader(String words) {
        // No screen reader on this phone.
    }

    @Override
    public void onFocusChange(FocusListener listener) {
        // It never loses focus.
    }

    @Override
    public void onConfigChange(Runnable onChange) {
        // Nor changes its fonts.
    }

    @Override
    public void openUrl(String url, Runnable noBrowser) {
        throw new UnsupportedOperationException("no test opens a page yet");
    }

    @Override
    public void composeEmail(String to, String subject, String body, Runnable noEmailApp) {
        if (noApp) {
            post(noEmailApp);
            return;
        }
        emails.add(to + "\n" + subject + "\n\n" + body);
    }

    @Override
    public FileSaveDisk.Replace replace() {
        return (from, to) -> {
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        };
    }
}
