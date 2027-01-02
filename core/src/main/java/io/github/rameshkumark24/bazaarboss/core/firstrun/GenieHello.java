package io.github.rameshkumark24.bazaarboss.core.firstrun;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;

import io.github.rameshkumark24.bazaarboss.core.art.GenieArt;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.Genie;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieMoment;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;

/**
 * Deepu on the first screen (PRD F1, F22; DESIGN §2.7, component 15; Phase 30d): out of its lamp, large, saying who it
 * is and what to do here. Everywhere else it's small, and out of the way; so it is here on a short screen, where the
 * voices need the room.
 */
final class GenieHello extends Table {

    GenieHello(Styles styles, boolean tight) {
        GenieSays hello = GenieMoment.HELLO.say(0);
        DfLabel words = new DfLabel(styles, Strings.text(hello.lineId()), tight ? Type.CAPTION : Type.BODY,
                Palette.TEXT)
                .voiced(hello.lineId());
        words.setWrap(true, Align.left);
        Table bubble = new Table();
        bubble.setBackground(styles.drawables.rounded(Radius.R8, Palette.SURFACE_TONAL));
        if (tight) {
            bubble.pad(Space.S4, Space.S8, Space.S4, Space.S8);
        } else {
            bubble.pad(Space.S8, Space.S12, Space.S8, Space.S12);
        }
        bubble.add(words).growX().left();
        add(tight ? new Genie(styles, Genie.SIZE).show(hello.mood()) : new OutOfTheLamp(styles, hello.mood()))
                .padRight(Space.GAP);
        add(bubble).growX();
    }

    /** The figure, the tip of its smoke at the lamp's spout. */
    private static final class OutOfTheLamp extends WidgetGroup {
        private static final float LAMP = 64;
        /** Where the smoke ends and the spout opens, as shares of each drawing, from its top left (GenieArt). */
        private static final float TIP_X = 60 / 120f;
        private static final float TIP_Y = 115 / 120f;
        private static final float SPOUT_X = 7 / 120f;
        private static final float SPOUT_Y = 53 / 120f;
        private static final float LEFT = Genie.LARGE * TIP_X - LAMP * SPOUT_X;
        private static final float DOWN = Genie.LARGE * TIP_Y - LAMP * SPOUT_Y;

        OutOfTheLamp(Styles styles, GenieSays.Mood mood) {
            TextureRegion drawn = styles.genie.drawing(GenieArt.LAMP, LAMP, this::lamp);
            if (drawn != null) {
                lamp(drawn);
            }
            Genie genie = new Genie(styles, Genie.LARGE).show(mood);
            genie.setBounds(0, getPrefHeight() - Genie.LARGE, Genie.LARGE, Genie.LARGE);
            addActor(genie);
        }

        /** Behind the smoke. */
        private void lamp(TextureRegion drawn) {
            Image lamp = new Image(new TextureRegionDrawable(drawn));
            lamp.setBounds(LEFT, 0, LAMP, LAMP);
            addActorAt(0, lamp);
        }

        @Override
        public float getPrefWidth() {
            return LEFT + LAMP;
        }

        @Override
        public float getPrefHeight() {
            return DOWN + LAMP;
        }
    }
}
