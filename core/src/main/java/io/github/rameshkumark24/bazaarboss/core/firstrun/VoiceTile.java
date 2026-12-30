package io.github.rameshkumark24.bazaarboss.core.firstrun;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.SpeechLine;
import io.github.rameshkumark24.bazaarboss.core.ui.TapListener;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * One voice on the picker's counter (PRD F1 AC1; Phase 22): its name, a {@code label}, over its sample, said as a
 * character says it. The whole tile is the tap. The voice chosen before has the selected item's border (SV-9).
 */
final class VoiceTile extends Table {

    private final Styles styles;
    private final TapListener click;
    private final boolean chosen;

    VoiceTile(Styles styles, CharSequence name, CharSequence sample, boolean chosen, Runnable onTap) {
        this.styles = styles;
        this.chosen = chosen;
        top().left();
        pad(Space.S12);
        add(new DfLabel(styles, name, Type.LABEL, Palette.TEXT)).left().row();
        SpeechLine said = new SpeechLine(styles);
        said.say(UiLine.VOICE_SAMPLE, sample);
        add(said).growX().left().padTop(Space.S8);
        click = new TapListener(onTap);
        addListener(click);
        setTouchable(Touchable.enabled);
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha, float x, float y) {
        batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
        styles.drawables.rounded(Radius.R8, click.isVisualPressed() ? Palette.SURFACE_TONAL_PRESSED
                : Palette.SURFACE_TONAL).draw(batch, x, y, getWidth(), getHeight());
        if (chosen) {
            styles.drawables.border(Palette.TEXT).draw(batch, x, y, getWidth(), getHeight());
        }
    }
}
