package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;

import io.github.rameshkumark24.bazaarboss.core.art.GenieArt;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;

/**
 * Deepu's figure (DESIGN §2.7, component 15; Phase 30d): the smoke it stands on, then its body in the pose its mood
 * names, which crossfades as the customer's face does. Each time its mood or words change it stirs: it bobs and its
 * smoke sways for {@link Motion#GENIE_STIR}, then it rests, and the screen draws nothing more for it (DV-5). With
 * "Remove animations" on it only crossfades (DV-8). Whoever shows it puts its words beside it: the figure never
 * stands alone.
 */
public final class Genie extends WidgetGroup {

    /** Beside its words, on every screen. */
    public static final float SIZE = 56;
    /** On the first screen, where it says who it is. */
    public static final float LARGE = 96;

    private final Styles styles;
    /** The size its drawings are made at. */
    private final float drawnAt;
    /** And the size it's shown at. */
    private float size;
    private final Image smoke = new Image();
    private final TextureRegionDrawable[] sway = new TextureRegionDrawable[GenieArt.WISPS];
    private final boolean[] asked = new boolean[GenieArt.WISPS];
    private GenieArt.Pose pose;
    private Image body;
    /** How long it has stirred, in seconds, and how much longer it will. */
    private float stirred;
    private float left;

    /** Made only while the genie is on: {@link Styles#genie} is there. */
    public Genie(Styles styles, float size) {
        this.styles = styles;
        this.drawnAt = size;
        this.size = size;
        smoke.setScaling(Scaling.stretch);
        smoke.setSize(size, size);
        // Smoke with nobody in it looks broken: it waits for the body.
        smoke.setVisible(false);
        addActor(smoke);
        setTouchable(Touchable.disabled);
    }

    /** The same drawing smaller, where there's less room. */
    void setShownSize(float shown) {
        if (shown != size) {
            size = shown;
            smoke.setSize(size, size);
            if (body != null) {
                body.setSize(size, size);
            }
        }
    }

    /** In this mood now; it stirs, because whoever calls this has something new to say. */
    public Genie show(GenieSays.Mood mood) {
        GenieArt.Pose next = poseOf(mood);
        if (next != pose) {
            boolean first = pose == null;
            pose = next;
            TextureRegion drawn = styles.genie.drawing(next.kit, drawnAt, region -> arrived(next, region));
            if (drawn != null) {
                put(drawn, !first);
            }
        }
        if (smoke.getDrawable() == null) {
            showSway(0);
        }
        stir();
        return this;
    }

    private void stir() {
        if (styles.motion.moves()) {
            left = Motion.GENIE_STIR;
            Gdx.graphics.requestRendering();
        }
    }

    /** Whether it's moving now, and so asking for frames. */
    boolean isStirring() {
        return left > 0;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (left <= 0 || !ascendantsVisible()) {
            return;
        }
        left = Math.max(0, left - delta);
        stirred += delta;
        showSway((int) (stirred / Motion.GENIE_SWAY_STEP) % GenieArt.WISPS);
        // It settles as it stops, so it never jumps back to its place.
        float settling = Math.min(1, left / Motion.GENIE_SETTLE);
        setLift(lift(stirred) * settling);
        Gdx.graphics.requestRendering();
    }

    /** How high it floats at this moment, in dp: a bob, and a hop when it's cheering. */
    private float lift(float time) {
        float wave = (float) Math.sin(2 * Math.PI * time / Motion.GENIE_BOB_EVERY);
        return pose == GenieArt.Pose.CHEER ? Math.abs(wave) * 2 * Motion.GENIE_BOB : wave * Motion.GENIE_BOB;
    }

    private void setLift(float lift) {
        float y = lift * size / SIZE;
        smoke.setY(y);
        if (body != null) {
            body.setY(y);
        }
    }

    private void showSway(int step) {
        if (sway[step] == null) {
            if (!asked[step]) {
                asked[step] = true;
                TextureRegion drawn = styles.genie.drawing(GenieArt.wisp(step), drawnAt, region -> {
                    sway[step] = new TextureRegionDrawable(region);
                    if (smoke.getDrawable() == null) {
                        smoke.setDrawable(sway[step]);
                    }
                });
                if (drawn != null) {
                    sway[step] = new TextureRegionDrawable(drawn);
                }
            }
            if (sway[step] == null) {
                // Still being drawn: the step before stays.
                return;
            }
        }
        smoke.setDrawable(sway[step]);
    }

    /** This pose's drawing is ready: it shows if it's still the one wanted. */
    void arrived(GenieArt.Pose drawn, TextureRegion region) {
        if (drawn == pose) {
            boolean first = body == null;
            put(region, true);
            if (first) {
                // It stirred while nobody could see it: it says hello now that it's here.
                stir();
            }
        }
    }

    private void put(TextureRegion region, boolean fade) {
        float seconds = styles.motion.fade(Motion.FACE_CROSSFADE);
        if (body != null) {
            body.addAction(Actions.sequence(Actions.fadeOut(seconds), Actions.removeActor()));
        }
        body = new Image(new TextureRegionDrawable(region));
        body.setScaling(Scaling.stretch);
        body.setSize(size, size);
        body.setY(smoke.getY());
        if (fade) {
            fadeIn(body, seconds);
        }
        addActor(body);
        if (!smoke.isVisible()) {
            // The first body: the two come in as one figure.
            smoke.setVisible(true);
            if (fade) {
                fadeIn(smoke, seconds);
            }
        }
    }

    private static void fadeIn(Image part, float seconds) {
        part.getColor().a = 0;
        part.addAction(Actions.fadeIn(seconds));
    }

    @Override
    public float getPrefWidth() {
        return size;
    }

    @Override
    public float getPrefHeight() {
        return size;
    }

    /** The pose for a mood: they have the same names. */
    static GenieArt.Pose poseOf(GenieSays.Mood mood) {
        return GenieArt.Pose.valueOf(mood.name());
    }
}
