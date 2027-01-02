package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Beat;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * DESIGN §2.7's patience meter: a mark per round of patience, filled in text or an outline in text-muted,
 * with the words "3 left", so it's never read from the marks alone (DESIGN §6). One mark per round the
 * customer starts with: DESIGN drew five; the slice's seller has four; a patient personality with a good
 * reputation starts with up to eight (Phase 9). Values change instantly; a mark just lost is then seen to go, swelling
 * as it fades, and the last round left is in the loss colour (Phase 30e). The three parts wrap onto a second
 * row when they don't fit, as at XL text on a 316 dp phone (DV-2), and never widen the screen.
 */
public final class PatienceMeter extends HorizontalGroup {

    private final Styles styles;
    private final Table marks = new Table();
    private final DfLabel left;
    private int shown = -1;
    private int shownOf = -1;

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
        if (patience == shown && max == shownOf) {
            return;
        }
        // A new customer's marks are simply there: nothing of theirs was lost.
        int before = max == shownOf ? shown : patience;
        marks.clearChildren();
        for (int i = 0; i < max; i++) {
            marks.add(new Mark(styles, i < patience, i >= patience && i < before)).size(Drawables.MARK)
                    .padRight(i < max - 1 ? Space.S4 : 0);
        }
        shown = patience;
        shownOf = max;
        left.setText(Strings.count(UiLine.PATIENCE_LEFT, patience));
        left.setTextColor(patience == 1 ? Palette.LOSS : Palette.TEXT_MUTED);
    }

    /** One round of patience: there, gone, or just going. */
    private static final class Mark extends Widget {

        /** How much bigger one is as the last of it fades. */
        private static final float SWELLS = 1.2f;

        private final Styles styles;
        private final Drawable mark;
        private final Beat going = new Beat();
        private final Color previous = new Color();

        Mark(Styles styles, boolean filled, boolean justLost) {
            this.styles = styles;
            mark = styles.drawables.mark(filled, filled ? Palette.TEXT : Palette.TEXT_MUTED);
            if (justLost && styles.motion.moves()) {
                going.start(Motion.MARK_GOES);
            }
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            going.pass(delta);
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            previous.set(batch.getColor());
            float alpha = getColor().a * parentAlpha;
            batch.setColor(1, 1, 1, alpha);
            mark.draw(batch, getX(), getY(), getWidth(), getHeight());
            if (going.running()) {
                float grown = getWidth() * SWELLS * going.share() / 2;
                batch.setColor(1, 1, 1, alpha * (1 - going.share()));
                styles.drawables.mark(true, Palette.LOSS).draw(batch, getX() - grown, getY() - grown,
                        getWidth() + 2 * grown, getHeight() + 2 * grown);
            }
            batch.setColor(previous);
        }
    }
}
