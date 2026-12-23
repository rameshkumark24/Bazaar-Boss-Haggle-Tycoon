package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * DESIGN §2.7's patience meter: a mark per round of patience, filled in text or an outline in text-muted,
 * with the words "3 left", so it's never read from the marks alone (DESIGN §6). One mark per round the
 * customer starts with: DESIGN drew five; the slice's seller has four; a patient personality with a good
 * reputation starts with up to eight (Phase 9). Values change instantly. The three parts wrap onto a second
 * row when they don't fit, as at XL text on a 316 dp phone (DV-2), and never widen the screen.
 */
public final class PatienceMeter extends HorizontalGroup {

    private final Styles styles;
    private final Table marks = new Table();
    private final DfLabel left;

    public PatienceMeter(Styles styles) {
        this.styles = styles;
        DfLabel name = new DfLabel(styles, Strings.text(UiLine.PATIENCE), Type.CAPTION, Palette.TEXT_MUTED);
        left = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        wrap().space(Space.S8).wrapSpace(Space.S4).rowLeft().left();
        addActor(name);
        addActor(marks);
        addActor(left);
    }

    public void show(int patience, int max) {
        marks.clearChildren();
        for (int i = 0; i < max; i++) {
            boolean filled = i < patience;
            Image mark = new Image(styles.drawables.mark(filled, filled ? Palette.TEXT : Palette.TEXT_MUTED));
            marks.add(mark).size(Drawables.MARK).padRight(i < max - 1 ? Space.S4 : 0);
        }
        left.setText(Strings.count(UiLine.PATIENCE_LEFT, patience));
    }
}
