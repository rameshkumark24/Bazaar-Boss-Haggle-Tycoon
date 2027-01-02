package io.github.rameshkumark24.bazaarboss.core.settings;

import io.github.rameshkumark24.bazaarboss.core.persist.Settings;
import io.github.rameshkumark24.bazaarboss.core.persist.SettingsStore;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.function.Consumer;

/**
 * The settings as they stand (PRD F16): read once at launch, and each change saved and applied at once. It outlives the
 * screens, as a flow does, so a rebuilt Settings shows exactly this. The game asks it what to do: which voice speaks,
 * how big the text is, whether there's sound and vibration.
 */
public final class PlayerSettings {

    private final SettingsStore store;
    private final Consumer<Voice> speak;
    private Settings now;
    private Runnable onNewLook = () -> { };
    private Runnable onMute = () -> { };

    /** @param speak loads a voice's lines: at once with the saved one, then on each change */
    public PlayerSettings(SettingsStore store, Consumer<Voice> speak) {
        this.store = store;
        this.speak = speak;
        now = store.load();
        speak.accept(now.voice());
    }

    /** What a new text size, another voice from Settings, or the genie's switch does: every open screen is made again (DV-7). */
    public void onNewLook(Runnable action) {
        onNewLook = action;
    }

    /** What muting does at once, wherever it's done: whatever is playing stops (F14 AC2). */
    public void onMute(Runnable action) {
        onMute = action;
    }

    public Settings now() {
        return now;
    }

    /** The text size step now: the player's choice, or the one for Android's font size until they choose. */
    public TextSize textSize(float fontScale) {
        return now.textSize() == null ? TextSize.forFontScale(fontScale) : now.textSize();
    }

    /** The voice picker's tap: characters speak this voice from now on (F1 AC2). */
    public void chooseVoice(Voice voice) {
        change(now.withVoice(voice));
        speak.accept(voice);
    }

    /** Another voice, from Settings: the lines on the open screens change too, the current one among them (F13 AC2). */
    public void changeVoice(Voice voice) {
        chooseVoice(voice);
        onNewLook.run();
    }

    /** Sound on, or muted (F14). */
    public void setSound(boolean on) {
        change(now.withSound(on));
        if (!on) {
            onMute.run();
        }
    }

    /** Vibration on or off (F14). */
    public void setVibration(boolean on) {
        change(now.withVibration(on));
    }

    /** Deepu, the genie, on or off (F22): every open screen is made again, with it or without. */
    public void setGenie(boolean on) {
        change(now.withGenie(on));
        onNewLook.run();
    }

    public void chooseTextSize(TextSize size) {
        change(now.withTextSize(size));
        onNewLook.run();
    }

    private void change(Settings next) {
        now = next;
        store.save(next);
    }
}
