package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * DESIGN §2.7's speech line: what a character says, in display type and curly quotes. It wraps as far as it
 * needs (two lines at M, three at XL) and is never cut short. A long press on it reports it (F19 AC4).
 */
public final class SpeechLine extends Table {

    private final DfLabel words;

    public SpeechLine(Styles styles) {
        words = new DfLabel(styles, "", Type.DISPLAY, Palette.TEXT);
        words.setWrap(true, Align.left);
        add(words).growX().left();
    }

    /** @param lineId the line these words are, or null while nobody has said anything */
    public void say(String lineId, CharSequence spoken) {
        words.voiced(lineId).setText("“" + spoken + "”");
    }
}
