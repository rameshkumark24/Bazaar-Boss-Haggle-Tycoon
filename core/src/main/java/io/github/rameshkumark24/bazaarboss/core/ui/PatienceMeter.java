package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * DESIGN §2.7's patience meter: a mark per round of patience, filled in text or an outline in text-muted,
 * with the words "3 left", so it's never read from the marks alone (DESIGN §6). One mark per round the
 * customer starts with: DESIGN drew five; the slice's seller has four. Values change instantly.
 */
public final class PatienceMeter extends Table {

    private final Styles styles;
    private final Table marks = new Table();
    private final DfLabel left;

    public PatienceMeter(Styles styles) {
        this.styles = styles;
        DfLabel name = new DfLabel(styles, Strings.text(Strings.PATIENCE), Type.CAPTION, Palette.TEXT_MUTED);
        left = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        add(name).padRight(Space.S8);
        add(marks).padRight(Space.S8);
        add(left);
    }

    public void show(int patience, int max) {
        marks.clearChildren();
        for (int i = 0; i < max; i++) {
            boolean filled = i < patience;
            Image mark = new Image(styles.drawables.mark(filled, filled ? Palette.TEXT : Palette.TEXT_MUTED));
            marks.add(mark).size(Drawables.MARK).padRight(i < max - 1 ? Space.S4 : 0);
        }
        left.setText(Strings.count(Strings.PATIENCE_LEFT, patience));
    }
}
