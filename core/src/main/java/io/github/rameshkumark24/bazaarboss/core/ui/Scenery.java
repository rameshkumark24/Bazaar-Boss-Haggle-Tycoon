package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/**
 * The stall's scene (DESIGN §0): the awning's scalloped stripes over it, and the teak counter its display stands
 * on; a won lot comes out onto the same counter (Phase 18, when it moved here from core.stall). Shapes in code, in the scene colours (DESIGN §8); they carry no words, so no contrast pair applies.
 */
public final class Scenery {

    private Scenery() {
    }

    /**
     * The awning: stripes of scene-awning and scene-paper, each ending in a scallop. The stripes share the
     * width evenly, each at least 16 dp, so the scallops never squeeze.
     */
    public static final class Awning extends Widget {

        /** A stripe's narrowest, and its scallop's height: a radius-8 fill this tall is a half-round end. */
        static final float STRIPE = Space.S16;
        /** The stripes above the scallops. */
        static final float BAND = Space.S24;

        private final Styles styles;

        public Awning(Styles styles) {
            this.styles = styles;
            setTouchable(Touchable.disabled);
        }

        @Override
        public float getPrefHeight() {
            return BAND + STRIPE / 2;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            int stripes = Math.max(1, (int) Math.floor(getWidth() / STRIPE));
            float width = getWidth() / stripes;
            float bandY = getY() + STRIPE / 2;
            batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
            for (int i = 0; i < stripes; i++) {
                float x = getX() + i * width;
                boolean red = i % 2 == 0;
                // The scallop first: the stripe then covers its rounded top, whose soft edge left a hairline across
                // the stripe when it came last (Phase 21, seen on the deal card).
                styles.drawables.rounded(Radius.R8, red ? Palette.SCENE_AWNING : Palette.SCENE_PAPER).draw(batch, x,
                        getY(), width, STRIPE);
                styles.drawables.solid(red ? Palette.SCENE_AWNING : Palette.SCENE_PAPER).draw(batch, x, bandY, width,
                        BAND);
            }
        }
    }

    /**
     * The counter: a teak top edge in scene-counter-edge, then its front in scene-counter, holding the display
     * slots. Its children sit inside it, 12 dp from its sides and below the edge.
     */
    public static final class Counter extends Table {

        /** The top lip's height. */
        static final float EDGE = Space.S8;

        private final Styles styles;

        /**
         * 12 dp here and the slots' own 4 put them 16 dp inside the body on every side, so their radius-8 corners
         * sit concentric in its 24 (DESIGN §2.4).
         */
        public Counter(Styles styles) {
            this.styles = styles;
            pad(EDGE + Space.S12, Space.S12, Space.S12, Space.S12);
        }

        /** The lip, then the body over it, 8 dp lower: the lip shows along the top and round its corners. */
        @Override
        protected void drawBackground(Batch batch, float parentAlpha, float x, float y) {
            batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
            styles.drawables.rounded(Radius.R24, Palette.SCENE_COUNTER_EDGE).draw(batch, x, y, getWidth(),
                    getHeight());
            styles.drawables.rounded(Radius.R24, Palette.SCENE_COUNTER).draw(batch, x, y, getWidth(),
                    getHeight() - EDGE);
        }
    }
}
