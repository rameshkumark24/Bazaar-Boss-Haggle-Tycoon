package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;

/**
 * Deepu saying something on a card or in a screen's middle (DESIGN §2.7, component 15; Phase 30d): its figure, then its
 * words in a bubble, at body size and in full.
 */
public final class GenieRow extends Table {

    public GenieRow(Styles styles, GenieSays says) {
        this(styles, says.mood(), says.lineId());
    }

    /** A first-time hint, which has no mood of its own: it's showing the player something. */
    public GenieRow(Styles styles, String hintId) {
        this(styles, GenieSays.Mood.HELLO, hintId);
    }

    private GenieRow(Styles styles, GenieSays.Mood mood, String lineId) {
        DfLabel words = new DfLabel(styles, Strings.text(lineId), Type.BODY, Palette.TEXT).voiced(lineId);
        words.setWrap(true, Align.left);
        Table bubble = new Table();
        bubble.setBackground(styles.drawables.rounded(Radius.R8, Palette.SURFACE_TONAL));
        bubble.pad(Space.S8, Space.S12, Space.S8, Space.S12);
        bubble.add(words).growX().left();
        add(new Genie(styles, Genie.SIZE).show(mood)).padRight(Space.GAP);
        add(bubble).growX();
    }
}
