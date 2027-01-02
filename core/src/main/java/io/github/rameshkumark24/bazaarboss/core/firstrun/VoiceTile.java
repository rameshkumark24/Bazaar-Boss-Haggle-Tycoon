package io.github.rameshkumark24.bazaarboss.core.firstrun;

import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.SpeechLine;
import io.github.rameshkumark24.bazaarboss.core.ui.TapListener;
import io.github.rameshkumark24.bazaarboss.core.ui.TapTile;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * One voice on the picker's counter (PRD F1 AC1; Phase 22): its name, a {@code label}, over its sample, said as a
 * character says it. The whole tile is the tap, and stands on a lip ({@link TapTile}). The voice chosen before has the
 * selected item's border (SV-9).
 */
final class VoiceTile extends TapTile {

    VoiceTile(Styles styles, CharSequence name, CharSequence sample, boolean chosen, Runnable onTap) {
        super(styles, Palette.SURFACE_TONAL, Palette.SURFACE_TONAL_PRESSED);
        choose(chosen);
        top().left();
        pad(Space.S12);
        add(new DfLabel(styles, name, Type.LABEL, Palette.TEXT)).left().row();
        SpeechLine said = new SpeechLine(styles);
        said.say(UiLine.VOICE_SAMPLE, sample);
        add(said).growX().left().padTop(Space.S8);
        taps(new TapListener(onTap));
    }
}
