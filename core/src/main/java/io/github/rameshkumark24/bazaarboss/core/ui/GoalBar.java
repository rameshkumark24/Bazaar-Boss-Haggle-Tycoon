package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;

/**
 * DESIGN §2.7's goal bar (a Meter): "Shop: ₹1,600 of ₹8,000" in caption, over an 8 dp divider track with a text
 * fill (PRD F7). The words carry the numbers, so the fill is never read alone (DESIGN §6). Values change instantly.
 * It sits on the stall, under the top bar (Phase 14), and on the kanakku, under the day's profit (Phase 19). After
 * the shop it counts the items found, then names the best deal to beat, and a second line says what an update brings
 * (Q7): a goal with nothing to fill has no track.
 */
public final class GoalBar extends Table {
    /** The track's height, dp. */
    public static final float TRACK = 8;

    private final DfLabel words;
    private final Track track;
    /** After the shop: what isn't in the game yet. */
    private final DfLabel note;
    private GoalView.Kind laid;

    public GoalBar(Styles styles) {
        words = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        words.setWrap(true, Align.left);
        note = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        note.setWrap(true, Align.left);
        track = new Track(styles.drawables.rounded(Radius.R4, Palette.DIVIDER),
                styles.drawables.rounded(Radius.R4, Palette.TEXT));
    }

    public void show(GoalView goal) {
        words.setText(words(goal));
        track.filled = goal.target() <= 0 ? 0 : Math.min(1f, (float) goal.progress() / goal.target());
        if (goal.kind() != laid) {
            laid = goal.kind();
            build();
        }
    }

    private void build() {
        clearChildren();
        add(words).growX().left().row();
        if (laid != GoalView.Kind.BEST_DEAL) {
            add(track).growX().height(TRACK).padTop(Space.S4).row();
        }
        if (laid != GoalView.Kind.SHOP) {
            note.setText(Strings.text(laid == GoalView.Kind.FIND_ALL ? UiLine.SHOWROOM : UiLine.MORE_UPDATES));
            add(note).growX().left().padTop(Space.S4).row();
        }
        invalidateHierarchy();
    }

    /** The goal in words: the shop's bar, every item to find, or the best deal to beat (F7; Q7). */
    public static String words(GoalView goal) {
        switch (goal.kind()) {
            case SHOP:
                return goal.giftOnly() ? money(UiLine.GOAL_GIFT, goal.progress(), goal.target())
                        : words(goal.progress(), goal.target());
            case FIND_ALL:
                return Strings.of(UiLine.GOAL_ALL, goal.progress(), goal.target());
            default:
                return Strings.price(UiLine.GOAL_BEST, goal.progress());
        }
    }

    /** "Shop: ₹1,600 of ₹8,000": ₹ and Indian grouping (TRD §4.2). */
    public static String words(long progress, long target) {
        return money(UiLine.GOAL, progress, target);
    }

    private static String money(String id, long progress, long target) {
        String text = Strings.fill(Strings.text(id), "progress", IndianNumberFormat.rupees(progress));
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
