package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Gdx;
import io.github.rameshkumark24.bazaarboss.core.persist.SaveWriter;
import io.github.rameshkumark24.bazaarboss.core.persist.SettingsStore;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.report.CrashNotes;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import java.util.Arrays;

/**
 * Start over (PRD F17; EDGE-CASES LC-4; Phase 25): the crash notes, the shared cards, the save with its backups, then
 * the settings go, on the save writer's thread, and the game opens again as on a new install, with no restart. What the
 * old game still had to save is dropped. Outlives the screens, so a rebuild in the middle shows it's still going.
 */
final class StartOver implements SaveWriter.WipeListener {

    private final PlatformServices platform;
    private final SaveWriter writer;
    private final SettingsStore settings;
    private final Runnable open;
    private boolean running;
    private boolean failed;

    /** @param open the settings, the launch and the screens, made again from what's on the phone */
    StartOver(PlatformServices platform, SaveWriter writer, SettingsStore settings, Runnable open) {
        this.platform = platform;
        this.writer = writer;
        this.settings = settings;
        this.open = open;
    }

    /** Deletes it all. Asked twice already; there's no way back. */
    void start() {
        if (running) {
            return;
        }
        running = true;
        failed = false;
        writer.wipe(Arrays.asList(CrashNotes.folder(platform.filesDir()), Sharing.folder(platform.cacheDir())),
                settings::clear, this, platform::post);
    }

    /** The files are going: the card stays up and takes no taps. */
    boolean running() {
        return running;
    }

    /** The phone kept a file, and the player hasn't been told yet. */
    boolean failed() {
        return failed;
    }

    void told() {
        failed = false;
    }

    @Override
    public void wiped() {
        running = false;
        open.run();
    }

    @Override
    public void wipeFailed(Exception why) {
        Gdx.app.error("BazaarBoss", "Start over left something behind", why);
        running = false;
        failed = true;
        open.run();
    }
}
