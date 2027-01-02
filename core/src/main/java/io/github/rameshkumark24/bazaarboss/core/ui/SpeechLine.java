package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * DESIGN §2.7's speech line: what a character says, in display type and curly quotes. It wraps as far as it
 * needs (two lines at M, three at XL) and is never cut short. A long press on it reports it (F19 AC4). New words fade
 * in, in 150 ms (Phase 30e).
 *
 * <p>In a haggle it's on paper, with a tail up towards the face that says it (Phase 30h). The paper reaches past the
 * line on every side, into room that was empty: the words have the same width, and everything else its place.
 */
public final class SpeechLine extends Table {

    /** For {@link #onPaper}: what's over the line isn't who says it. */
    public static final float NO_TAIL = -1;

    /** How far the paper reaches past the words at each side, into the screen's margins. */
    private static final float PAPER_BESIDE = Space.S12;

    private final Styles styles;
    private final DfLabel words;
    private boolean onPaper;
    /** How far the paper reaches over and under the words, and where along it the tail's tip is. */
    private float paperOver = Space.S8;
    private float tipAt = NO_TAIL;

    public SpeechLine(Styles styles) {
        this.styles = styles;
        words = new DfLabel(styles, "", Type.DISPLAY, Palette.TEXT);
        words.setWrap(true, Align.left);
        add(words).growX().left();
    }

    /**
     * On paper.
     *
     * @param tipAt how many dp along it its tail points up: the middle of the face right over it, or {@link #NO_TAIL}
     * @param tight there's less room round it, as on a short screen: the paper reaches less far over and under
     */
    public SpeechLine onPaper(float tipAt, boolean tight) {
        onPaper = true;
        this.tipAt = tipAt;
        paperOver = tight ? Space.S4 : Space.S8;
        words.setTextColor(Palette.SCENE_INK);
        return this;
    }

    /** How far the paper reaches under the words: nothing of it may be hidden while they show. */
    public float paperUnder() {
        return onPaper ? paperOver : 0;
    }

    /** @param lineId the line these words are, or null while nobody has said anything */
    public void say(String lineId, CharSequence spoken) {
        String quoted = lineId == null ? "" : "“" + spoken + "”";
        boolean answer = words.getText().length() > 0 && !quoted.contentEquals(words.getText());
        words.voiced(lineId).setText(quoted);
        if (answer) {
            words.clearActions();
            words.getColor().a = 0;
            words.addAction(Actions.fadeIn(styles.motion.fade(Motion.SPEECH_IN)));
        }
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha, float x, float y) {
        if (!onPaper || words.getText().length() == 0) {
            return;
        }
        batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
        float top = y + getHeight() + paperOver;
        styles.drawables.rounded(Radius.R8, Palette.SCENE_PAPER).draw(batch, x - PAPER_BESIDE, y - paperOver,
                getWidth() + 2 * PAPER_BESIDE, getHeight() + 2 * paperOver);
        if (tipAt != NO_TAIL) {
            // A dp of it lies on the paper, so no line shows between them.
            styles.drawables.tail(Palette.SCENE_PAPER).draw(batch, x + tipAt - Drawables.TAIL_TIP, top - 1,
                    Drawables.TAIL_WIDTH, Drawables.TAIL_HEIGHT);
        }
    }
}
