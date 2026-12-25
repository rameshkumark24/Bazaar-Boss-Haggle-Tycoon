package io.github.rameshkumark24.bazaarboss.core.platform;

import com.badlogic.gdx.math.Rectangle;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveDisk;
import java.io.File;

/**
 * What the phone, or the desktop window, does for the game (LLD §3.1). android and lwjgl3 implement it. Each hand-off
 * (share, email, browser) is the player's own action, and the game reads nothing back from it (TRD §5.3; CR13).
 */
public interface PlatformServices {

    /** Android's font scale, which picks the default text size step (DESIGN §2.2). */
    float fontScale();

    /** Screen pixels per dp. */
    float density();

    /**
     * Android's animator duration scale: 0 when "Remove animations" is on, which shortens the fades to 100 ms
     * and drops every movement and scaling (DESIGN §4). Read when a fade starts, since changing it needs no
     * restart.
     */
    float animatorScale();

    /**
     * The system bars and the display cutout, in screen pixels, from the view's WindowInsets: never libGDX's,
     * which leave the bars out (DV-3; TD-35).
     */
    Insets safeInsets();

    /**
     * Catches back while {@code on}, and runs {@code onBack} on the render thread for each press. On Android 13+
     * through the launcher's own OnBackInvokedCallback, which asks for a frame; below it, as a BACK key (TD-35).
     */
    void catchBack(boolean on, Runnable onBack);

    /** Whether back arrives as a BACK key event the game should act on: below Android 13, and on the desktop. */
    boolean backComesAsKey();

    /** Keeps the back gesture off these areas, in screen pixels: the offer slider (IN-4). Android 10+. */
    void excludeFromBackGesture(Rectangle... areas);

    /**
     * What a screen reader says when it comes to the game (DV-9): to one, the whole game is a single view with nothing
     * in it, so without this it would say nothing at all.
     */
    void tellScreenReader(String words);

    /** Tells the game when the window loses or regains focus: a call, or the notification shade (LC-6). */
    void onFocusChange(FocusListener listener);

    /**
     * Runs {@code onChange} on the render thread when the font size or display size changes with no rebuild
     * (LC-2's {@code configChanges}). libGDX calls no {@code resize()} for these, as the surface keeps its
     * pixels, so the game reads {@link #fontScale()} and {@link #density()} again here.
     */
    void onConfigChange(Runnable onChange);

    /**
     * Runs {@code task} on this game's render thread, through its own activity. Never through {@code Gdx.app}:
     * LC-1's duplicate launcher repoints it until the live activity resumes, and a task posted there never runs.
     */
    void post(Runnable task);

    /** This build's version: the save's {@code writtenBy} records its versionCode (TRD §4.5). */
    AppVersions versions();

    /**
     * Opens a page in the phone's browser, the player's own action (TRD §5.3): it starts the intent and catches
     * a missing browser rather than asking first, so the manifest needs no {@code <queries>}. With no browser,
     * {@code noBrowser} runs on the render thread, and the game shows the address (F16).
     */
    void openUrl(String url, Runnable noBrowser);

    /**
     * Opens the email app at a new message to {@code to}, the player's own action (TRD §5.3): ACTION_SENDTO with a
     * mailto address, so only email apps answer, and the app reads nothing back. With none, {@code noApp} runs on
     * the render thread, and the game shows the address.
     */
    void composeEmail(String to, String subject, String body, Runnable noApp);

    /**
     * Opens the share sheet with this picture and these words, the player's own action (F12; TRD §5.3). The picture must
     * be in {@code cacheDir()/share}, the only folder another app may read, and only this file, once the player picks
     * one (TRD §4.7). If the sheet can't open, {@code failed} runs on the render thread. Cancelling it isn't a failure,
     * and the game never hears of it.
     */
    void shareImage(File png, String text, Runnable failed);

    /** Opens the share sheet with these words alone (F18); the same otherwise. */
    void shareText(String text, Runnable failed);

    /** The app's cache folder: Android never backs it up and may empty it. The deal cards shared (TRD §4.7). */
    File cacheDir();

    /** The app's private files folder: the save lives in its {@code save/} (TRD §4.7). */
    File filesDir();

    /** Android's no-backup folder, which Auto Backup never copies: the seen-save marker (TRD §4.10 step 5). */
    File noBackupDir();

    /** How the save's temp file replaces it (SV-4): a rename on Android, a replacing move on the desktop. */
    FileSaveDisk.Replace replace();
}
