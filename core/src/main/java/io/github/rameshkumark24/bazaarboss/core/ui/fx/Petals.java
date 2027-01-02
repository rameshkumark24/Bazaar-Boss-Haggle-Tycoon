package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/**
 * Marigold petals falling down the screen (F23 AC3; DESIGN §2.7, component 17; Phase 30e): for a deal well bargained and
 * for the tier-up, behind the card that says so. Each falls at its own pace, turning and drifting, and they're all gone
 * within {@link Motion#PETALS}. Where each starts is worked out from its number alone, so nothing here is left to chance
 * and the game's own random numbers are never touched.
 */
public final class Petals extends Actor {

    /** For a deal with two marigolds. */
    public static final int SOME = 18;
    /** For three, and for the tier-up. */
    public static final int MANY = 36;

    /** A petal's three colours, by its number. */
    static final Color[] COLOURS = {Palette.MARIGOLD, Palette.MARIGOLD_LIGHT, Palette.MARIGOLD_DEEP};

    /** The last petal starts this long after the first, and they fade over the last of their time, seconds. */
    private static final float SPREAD = 0.9f;
    private static final float FADE = 0.5f;
    /** dp a second. */
    private static final float SLOWEST = 300;
    private static final float FASTEST = 440;
    /** How far one drifts to each side, dp, and how often. */
    private static final float DRIFT = 22;
    private static final float DRIFTS_A_SECOND = 0.7f;

    private final Styles styles;
    private final Beat beat = new Beat();
    private final Color previous = new Color();
    private int count;

    public Petals(Styles styles) {
        this.styles = styles;
        setTouchable(Touchable.disabled);
    }

    /** This many, from now: none with "Remove animations" on. */
    public void fall(int petals) {
        count = petals;
        if (petals > 0 && styles.motion.moves()) {
            beat.start(Motion.PETALS);
        } else {
            beat.end();
        }
    }

    /** No more of them: what they fell for is gone. */
    public void stop() {
        beat.end();
    }

    public boolean falling() {
        return beat.running();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        beat.pass(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!beat.running()) {
            return;
        }
        TextureRegion petal = styles.drawables.petal();
        float fading = Math.min(1, (Motion.PETALS - beat.seconds()) / FADE);
        previous.set(batch.getColor());
        for (int i = 0; i < count; i++) {
            float gone = beat.seconds() - share(i, 0.7549f) * SPREAD;
            float fallen = gone * (SLOWEST + (FASTEST - SLOWEST) * share(i, 0.5698f));
            if (gone < 0 || fallen > getHeight() + 2 * Drawables.PETAL) {
                continue;
            }
            float turn = share(i, 0.4302f);
            float swing = MathUtils.sin(MathUtils.PI2 * (gone * DRIFTS_A_SECOND + turn));
            Color colour = COLOURS[i % COLOURS.length];
            batch.setColor(colour.r, colour.g, colour.b, fading * getColor().a * parentAlpha);
            // It turns over as it falls: seen edge on, it's thin.
            float flat = 0.35f + 0.65f * Math.abs(MathUtils.cos(MathUtils.PI * (gone * 1.3f + turn)));
            draw(batch, petal, getX() + share(i, 0.6180f) * getWidth() + swing * DRIFT,
                    getY() + getHeight() + Drawables.PETAL - fallen, flat, 360 * turn + swing * 40);
        }
        batch.setColor(previous);
    }

    /** One petal, its middle here. */
    private static void draw(Batch batch, TextureRegion petal, float x, float y, float flat, float degrees) {
        float half = Drawables.PETAL / 2;
        batch.draw(petal, x - half, y - half, half, half, Drawables.PETAL, Drawables.PETAL, flat, 1, degrees);
    }

    /** An even spread of 0 to 1 over the petals' numbers, a different one for each step. */
    private static float share(int number, float step) {
        float along = (number + 1) * step;
        return along - (int) along;
    }
}
