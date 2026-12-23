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
    private Runnable onTextSize = () -> { };

    /** @param speak loads a voice's lines: at once with the saved one, then on each change */
    public PlayerSettings(SettingsStore store, Consumer<Voice> speak) {
        this.store = store;
        this.speak = speak;
        now = store.load();
        speak.accept(now.voice());
    }

    /** What a new text size does: every open screen is laid out again (DV-7). */
    public void onTextSize(Runnable action) {
        onTextSize = action;
    }

    public Settings now() {
        return now;
    }

    /** The text size step now: the player's choice, or the one for Android's font size until they choose. */
    public TextSize textSize(float fontScale) {
        return now.textSize() == null ? TextSize.forFontScale(fontScale) : now.textSize();
    }

    /** Characters speak this voice from now on: every line shown next is in it (PRD §7.7). */
    public void chooseVoice(Voice voice) {
        change(now.withVoice(voice));
        speak.accept(voice);
    }

    /** Sound on, or muted (F14). Nothing makes a sound until Phase 23. */
    public void setSound(boolean on) {
        change(now.withSound(on));
    }

    /** Vibration on or off (F14). Nothing vibrates until Phase 23. */
    public void setVibration(boolean on) {
        change(now.withVibration(on));
    }

    public void chooseTextSize(TextSize size) {
        change(now.withTextSize(size));
        onTextSize.run();
    }

    private void change(Settings next) {
        now = next;
        store.save(next);
    }
}
