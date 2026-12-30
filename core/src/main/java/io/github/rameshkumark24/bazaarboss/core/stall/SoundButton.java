package io.github.rameshkumark24.bazaarboss.core.stall;

import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/** The stall's mute, beside the gear (F14; Phase 23): the same setting as Settings' Sound. Split off in Phase 23a. */
final class SoundButton {

    private final PlayerSettings settings;
    private final GameButton button;

    SoundButton(Styles styles, PlayerSettings settings) {
        this.settings = settings;
        button = GameButton.icon(styles, Icons.SOUND_ON, Strings.text(UiLine.MUTE)).onTap(this::toggle);
        show();
    }

    GameButton button() {
        return button;
    }

    /** The sound as it is now: Settings may have changed it. */
    void show() {
        boolean on = settings.now().soundOn();
        button.setIcon(on ? Icons.SOUND_ON : Icons.MUTED, Strings.text(on ? UiLine.MUTE : UiLine.UNMUTE));
    }

    private void toggle() {
        settings.setSound(!settings.now().soundOn());
        show();
    }
}
