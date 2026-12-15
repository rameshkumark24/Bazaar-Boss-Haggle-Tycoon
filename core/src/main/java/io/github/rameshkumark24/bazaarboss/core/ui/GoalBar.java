package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * DESIGN §2.7's goal bar (a Meter): "Shop: ₹5,000 of ₹25,000" in caption, over an 8 dp divider track with a text
 * fill (PRD F7). The words carry the numbers, so the fill is never read alone (DESIGN §6). Values change
 * instantly. It sits on the stall, under the top bar (Phase 14); Phase 12a put it on the haggle screen until the
 * stall existed.
 */
public final class GoalBar extends Table {

    /** The track's height, dp. */
    public static final float TRACK = 8;

    private final DfLabel words;
    private final Track track;

    public GoalBar(Styles styles) {
        words = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        words.setWrap(true, Align.left);
        track = new Track(styles.drawables.rounded(Radius.R4, Palette.DIVIDER),
                styles.drawables.rounded(Radius.R4, Palette.TEXT));
        add(words).growX().left().row();
        add(track).growX().height(TRACK).padTop(Space.S4);
    }

    /** @param progress never past {@code target}; the view holds it there */
    public void show(long progress, long target) {
        words.setText(words(progress, target));
        track.filled = target <= 0 ? 0 : Math.min(1f, (float) progress / target);
    }

    /** "Shop: ₹5,000 of ₹25,000": ₹ and Indian grouping (TRD §4.2). */
    public static String words(long progress, long target) {
        String text = Strings.fill(Strings.text(Strings.GOAL), "progress", IndianNumberFormat.rupees(progress));
        return Strings.fill(text, "target", IndianNumberFormat.rupees(target));
    }

    /** How much of the track is filled, 0 to 1: for tests. */
    public float filled() {
        return track.filled;
    }

    /** The track and its fill: the fill never narrower than its own rounded ends, so a sliver still reads. */
    private static final class Track extends Widget {

        private final Drawable empty;
        private final Drawable fill;
        float filled;

        Track(Drawable empty, Drawable fill) {
            this.empty = empty;
            this.fill = fill;
        }

        @Override
        public float getPrefHeight() {
            return TRACK;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
            empty.draw(batch, getX(), getY(), getWidth(), getHeight());
            if (filled > 0) {
                fill.draw(batch, getX(), getY(), Math.max(getHeight(), getWidth() * filled), getHeight());
            }
        }
    }
}
