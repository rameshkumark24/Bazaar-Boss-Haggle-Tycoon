package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * How well a deal was bargained (F23 AC2; DESIGN §2.7, component 16; Phase 30e): a marigold for each one earned, an
 * outline for each that wasn't, and beside them the words that say what they mean, so the number is never read from the
 * flowers alone. The earned ones open one after another; with "Remove animations" on they're open from the start.
 */
public final class MarigoldRow extends Table {

    /** @param words what this many mean: "A strong bargain" */
    public MarigoldRow(Styles styles, int earned, int most, CharSequence words) {
        for (int i = 0; i < most; i++) {
            add(new Flower(styles, i < earned, Motion.FLOWER_FIRST + i * Motion.FLOWER_EVERY)).size(Drawables.FLOWER)
                    .padRight(i < most - 1 ? Space.S4 : Space.S12);
        }
        DfLabel meaning = new DfLabel(styles, words, Type.LABEL, Palette.TEXT);
        meaning.setWrap(true, Align.left);
        add(meaning).growX().left();
    }

    /** One of them: an outline until it opens, if it was earned. */
    private static final class Flower extends Widget {

        /** Past its size by an eighth, and back: the one thing in the game that overshoots (DESIGN §4). */
        private static final Interpolation OPENS = new Interpolation.SwingOut(1.9f);
        /** It turns this far as it opens. */
        private static final float TURN = 70;
        /** The petals that fly from it: how many, how big, and how far from its middle, dp. */
        private static final int FLYING = 6;
        private static final float FLYING_SIZE = 6;
        private static final float FLYING_TO = 21;
        private static final float FLYING_FOR = 0.5f;

        private final Styles styles;
        private final boolean earned;
        private final float after;
        private final Beat beat = new Beat();
        private final Color previous = new Color();

        Flower(Styles styles, boolean earned, float after) {
            this.styles = styles;
            this.earned = earned;
            this.after = after;
            if (earned && styles.motion.moves()) {
                beat.start(after + FLYING_FOR);
            }
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            beat.pass(delta);
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            previous.set(batch.getColor());
            float alpha = getColor().a * parentAlpha;
            float open = beat.running() ? beat.seconds() - after : Motion.FLOWER_OPENS;
            if (!earned || open < 0) {
                tint(batch, Palette.TEXT_MUTED, alpha);
                draw(batch, styles.drawables.flower(false), 0, 0, getWidth(), 1, 0);
            } else {
                if (beat.running()) {
                    fly(batch, open / FLYING_FOR, alpha);
                }
                float along = Math.min(1, open / Motion.FLOWER_OPENS);
                tint(batch, Color.WHITE, alpha);
                draw(batch, styles.drawables.flower(true), 0, 0, getWidth(), OPENS.apply(along), TURN * (along - 1));
            }
            batch.setColor(previous);
        }

        /** The petals it lets go as it opens, no further than the gap around it. */
        private void fly(Batch batch, float along, float alpha) {
            float far = FLYING_TO * Motion.IN.apply(Math.min(1, along));
            for (int i = 0; i < FLYING; i++) {
                float degrees = 360f * i / FLYING + 30;
                tint(batch, Petals.COLOURS[i % Petals.COLOURS.length], alpha * (1 - along));
                draw(batch, styles.drawables.petal(), far * MathUtils.sinDeg(degrees), far * MathUtils.cosDeg(degrees),
                        FLYING_SIZE, 1, -degrees);
            }
        }

        private static void tint(Batch batch, Color colour, float alpha) {
            batch.setColor(colour.r, colour.g, colour.b, colour.a * alpha);
        }

        /** This drawing, {@code size} dp square, so far from the middle. */
        private void draw(Batch batch, TextureRegion region, float fromMiddleX, float fromMiddleY, float size, float scale,
                float degrees) {
            float left = getX() + (getWidth() - size) / 2 + fromMiddleX;
            float bottom = getY() + (getHeight() - size) / 2 + fromMiddleY;
            batch.draw(region, left, bottom, size / 2, size / 2, size, size, scale, scale, degrees);
        }
    }
}
