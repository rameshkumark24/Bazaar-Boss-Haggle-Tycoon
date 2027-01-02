package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Beat;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;

/**
 * DESIGN §2.7's goal bar (a Meter): "Shop: ₹1,600 of ₹8,000" in caption, over an 8 dp divider track with a text
 * fill (PRD F7). The words carry the numbers, so the fill is never read alone (DESIGN §6), and they change instantly;
 * the fill slides to its new length from where the player last saw it, what's new in the profit colour (F23; Phase 30e).
 * It sits on the stall, under the top bar (Phase 14), and on the kanakku, under the day's profit (Phase 19). After
 * the shop it counts the items found, then names the best deal to beat, and a second line says what an update brings
 * (Q7): a goal with nothing to fill has no track.
 */
public final class GoalBar extends Table {
    /** The track's height, dp. */
    public static final float TRACK = 8;

    private final Styles styles;
    private final DfLabel words;
    private final Track track;
    /** After the shop: what isn't in the game yet. */
    private final DfLabel note;
    private GoalView.Kind laid;

    public GoalBar(Styles styles) {
        this.styles = styles;
        words = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        words.setWrap(true, Align.left);
        note = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        note.setWrap(true, Align.left);
        track = new Track(styles);
    }

    public void show(GoalView goal) {
        float filled = filled(goal, goal.progress());
        float before = styles.seen.goal(goal.kind().ordinal(), filled);
        show(goal, before, filled, false);
    }

    /**
     * The same on the day's accounts: what the day brought stays in the profit colour.
     *
     * @param brought what of it today's sales filled, ₹
     * @param arrives whether the bar fills with it now, as the accounts are first read
     */
    public void showDay(GoalView goal, long brought, boolean arrives) {
        float filled = filled(goal, goal.progress());
        styles.seen.goal(goal.kind().ordinal(), filled);
        boolean shop = goal.kind() == GoalView.Kind.SHOP;
        show(goal, shop ? filled(goal, goal.progress() - brought) : filled, filled, true);
        if (!arrives) {
            track.settle();
        }
    }

    private static float filled(GoalView goal, long progress) {
        return goal.target() <= 0 ? 0 : Math.max(0, Math.min(1f, (float) progress / goal.target()));
    }

    private void show(GoalView goal, float before, float filled, boolean keepsNew) {
        words.setText(words(goal));
        track.fill(before, filled, keepsNew);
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

        private final Styles styles;
        private final Drawable empty;
        private final Drawable fill;
        private final Drawable added;
        private final Beat slide = new Beat();
        private final Color previous = new Color();
        private float before;
        private boolean keepsNew;
        float filled;

        Track(Styles styles) {
            this.styles = styles;
            empty = styles.drawables.rounded(Radius.R4, Palette.DIVIDER);
            fill = styles.drawables.rounded(Radius.R4, Palette.TEXT);
            added = styles.drawables.rounded(Radius.R4, Palette.PROFIT);
        }

        /** From one length to another; with "Remove animations" on, or nothing new, it's there at once. */
        void fill(float from, float to, boolean keepsNew) {
            if (slide.running() && to == filled) {
                return;
            }
            before = from;
            filled = to;
            this.keepsNew = keepsNew;
            if (to > from && styles.motion.moves()) {
                slide.start(Motion.BAR);
            } else {
                slide.end();
            }
        }

        void settle() {
            slide.end();
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            slide.pass(delta);
        }

        @Override
        public float getPrefHeight() {
            return TRACK;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            previous.set(batch.getColor());
            float alpha = getColor().a * parentAlpha;
            batch.setColor(1, 1, 1, alpha);
            empty.draw(batch, getX(), getY(), getWidth(), getHeight());
            float gone = slide.running() ? slide.share() : 1;
            float length = before + (filled - before) * Motion.IN.apply(gone);
            boolean shows = keepsNew || slide.running();
            if (shows && filled > before) {
                // What's new under what was there; on the stall it turns to the rest's colour as it settles.
                bar(batch, fill, length);
                batch.setColor(1, 1, 1, keepsNew ? alpha : alpha * (1 - gone));
                bar(batch, added, length);
                batch.setColor(1, 1, 1, alpha);
                bar(batch, fill, before);
            } else {
                bar(batch, fill, filled);
            }
            batch.setColor(previous);
        }

        private void bar(Batch batch, Drawable colour, float share) {
            if (share > 0) {
                colour.draw(batch, getX(), getY(), Math.max(getHeight(), getWidth() * share), getHeight());
            }
        }
    }
}
