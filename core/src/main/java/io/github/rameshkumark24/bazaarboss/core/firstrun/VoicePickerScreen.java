package io.github.rameshkumark24.bazaarboss.core.firstrun;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Scenery;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.Signboard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The voice picker, the first launch's one screen (APP-FLOW row 1; PRD F1 AC1; DESIGN §2.7, "The voice picker"; Phase
 * 22): the shop's sign (Phase 30g), the awning and the counter the whole game has, with the three voices on it, each
 * saying its own sample, and one tap on any starts the first haggle. Over them Deepu, the genie, says who it is (F22;
 * Phase 30d). Three equal choices, so nothing is marigold. The panel says the choice can be changed, and has the mute
 * control. There's no game yet, so back leaves the app (APP-FLOW §1.7).
 */
public final class VoicePickerScreen extends ScreenFrame implements ScreenRouter.Screen {

    private final PlayerSettings settings;
    private final GameButton mute;
    private final Table middle = new Table();
    private final Scenery.Counter counter;
    /** Whether the middle is laid out for a short screen; null before its first layout. */
    private Boolean tight;

    /**
     * @param sample a voice's own sample line
     * @param onVoice what a tap on a voice does: that voice, and the first haggle
     */
    public VoicePickerScreen(Styles styles, PlayerSettings settings, Function<Voice, String> sample,
            Consumer<Voice> onVoice) {
        super(styles);
        this.settings = settings;
        Table voices = new Table();
        for (Voice voice : Voice.values()) {
            voices.add(new VoiceTile(styles, Strings.choice(voice.id()), sample.apply(voice), preselected(voice),
                    () -> onVoice.accept(voice))).growX().pad(Space.S4).row();
        }
        counter = new Scenery.Counter(styles);
        counter.add(voices).growX();
        fit(false, false);
        middle(middle);

        mute = GameButton.labelled(styles, GameButton.Kind.SECONDARY, "").onTap(this::toggleSound);
        showSound();
        panel.add(line(UiLine.VOICE_ANY_TIME, Type.BODY)).growX().row();
        panel.add(new ActionRow(true).button(mute)).growX().padTop(Space.S16);
    }

    /** On a short screen the genie is small, and its words stand in for the line under the title (Phase 30d). */
    @Override
    protected void fit(boolean nowTight, boolean narrow) {
        if (tight != null && tight == nowTight) {
            return;
        }
        tight = nowTight;
        middle.clearChildren();
        middle.top().left();
        if (!nowTight) {
            middle.add(new Signboard(styles)).growX().row();
        }
        middle.add(new Scenery.Awning(styles)).growX().row();
        boolean genie = styles.genie != null;
        if (genie) {
            middle.add(new GenieHello(styles, nowTight)).growX().padTop(nowTight ? Space.S8 : Space.S16).row();
        }
        middle.add(line(UiLine.VOICE_TITLE, Type.TITLE)).growX().padTop(genie && nowTight ? Space.S8 : Space.S16).row();
        if (!genie || !nowTight) {
            middle.add(line(UiLine.VOICE_BODY, Type.BODY)).growX().padTop(Space.S4).row();
        }
        middle.add(counter).growX().padTop(genie && nowTight ? Space.S8 : Space.S16).padBottom(Space.S16).row();
    }

    /** Only one the player picked before is shown as chosen: settings can be there without a save (SV-9). */
    private boolean preselected(Voice voice) {
        return settings.now().voiceChosen() && settings.now().voice() == voice;
    }

    private void toggleSound() {
        settings.setSound(!settings.now().soundOn());
        showSound();
    }

    private void showSound() {
        mute.setText(Strings.text(settings.now().soundOn() ? UiLine.MUTE : UiLine.UNMUTE));
    }

    private DfLabel line(String id, Type type) {
        DfLabel label = new DfLabel(styles, Strings.text(id), type, type == Type.BODY ? Palette.TEXT_MUTED
                : Palette.TEXT);
        label.setWrap(true, Align.left);
        return label;
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.VOICE_PICKER;
    }

    /** Nothing goes over it, and nothing on it changes but the mute control. */
    @Override
    public void shown() {
    }
}
