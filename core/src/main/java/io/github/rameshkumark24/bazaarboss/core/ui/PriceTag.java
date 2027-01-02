package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.rameshkumark24.bazaarboss.core.art.TagArt;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Beat;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * DESIGN §2.7's price tag: a caption line ("He asks" or "She asks") over an amount in tag type, in scene-ink
 * on the paper, tilted a little (DESIGN allows at most 4° at rest), casting the one shadow. It shows a price; it's
 * never tapped. When its price moves it swings on its string, and what changed may lift off it in words: "₹35 down"
 * (F23; Phase 30e).
 */
public final class PriceTag extends WidgetGroup {

    /** Degrees; DESIGN's limit is 4. */
    static final float TILT = -2;
    /** The text starts clear of the notch and its hole. */
    static final float TEXT_LEFT = TagArt.NOTCH + Space.S8;

    private final Styles styles;
    private final DfLabel caption;
    private final DfLabel amount;
    private final Image shadow = new Image();
    private final Image paper = new Image();
    private float drawnWidth = -1;
    private float drawnHeight = -1;
    private final Beat swing = new Beat();
    private final Beat lift = new Beat();
    /** What changed, drawn over the tag's top edge as it goes: an effect, and no part of the screen. */
    private final DfLabel change;

    public PriceTag(Styles styles) {
        this.styles = styles;
        caption = new DfLabel(styles, "", Type.CAPTION, Palette.SCENE_INK);
        amount = new DfLabel(styles, "", Type.TAG, Palette.SCENE_INK);
        change = new DfLabel(styles, "", Type.LABEL, Palette.PROFIT);
        addActor(shadow);
        addActor(paper);
        addActor(caption);
        addActor(amount);
        setTransform(true);
        setTouchable(Touchable.disabled);
    }

    /** Who's asking: the customer's own words, from their line pair (CL-1). */
    public void setCaption(CharSequence text) {
        caption.setText(text);
        invalidateHierarchy();
    }

    public void setAmount(long rupees) {
        amount.setText(IndianNumberFormat.rupees(rupees));
        invalidateHierarchy();
    }

    /**
     * Its price moved to this, while the player looked: it swings. With "Remove animations" on, the price is simply new.
     *
     * @param words what changed, in the player's favour, to lift off it; null when there's no room over it, or nothing
     *     to say
     */
    public void moveTo(long rupees, CharSequence words) {
        setAmount(rupees);
        if (!styles.motion.moves()) {
            return;
        }
        swing.start(Motion.SWING_FOR);
        if (words != null) {
            change.setText(words);
            lift.start(Motion.LIFT_FOR);
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        lift.pass(delta);
        if (swing.running()) {
            swing.pass(delta);
            setRotation(tilt());
        }
    }

    /** Its turn now: swinging to and fro as it dies away, then its own tilt again. */
    private float tilt() {
        float dying = 1 - swing.share();
        return TILT + Motion.SWING * dying * dying * MathUtils.sin(MathUtils.PI2 * swing.seconds() / Motion.SWING_EVERY);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        if (lift.running()) {
            float gone = lift.share();
            change.setBounds(getX() + getWidth() - change.getPrefWidth(),
                    getY() + getHeight() + Motion.LIFT * Motion.IN.apply(gone), change.getPrefWidth(), change.getPrefHeight());
            change.getColor().a = Math.min(1, 3 * (1 - gone));
            change.draw(batch, parentAlpha * getColor().a);
        }
    }

    /** Whole dp, so the paper's pixels line up and a tag of each size is drawn once. */
    @Override
    public float getPrefWidth() {
        return (float) Math.ceil(TEXT_LEFT + Math.max(caption.getPrefWidth(), amount.getPrefWidth()) + Space.S12);
    }

    @Override
    public float getPrefHeight() {
        return (float) Math.ceil(Space.S8 + caption.getPrefHeight() + amount.getPrefHeight() + Space.S8);
    }

    @Override
    public void layout() {
        float width = getWidth();
        float height = getHeight();
        float captionHeight = caption.getPrefHeight();
        float amountHeight = amount.getPrefHeight();
        caption.setBounds(TEXT_LEFT, height - Space.S8 - captionHeight, caption.getPrefWidth(), captionHeight);
        amount.setBounds(TEXT_LEFT, height - Space.S8 - captionHeight - amountHeight, amount.getPrefWidth(),
                amountHeight);
        if (width != drawnWidth || height != drawnHeight) {
            Drawables.TagTextures textures = styles.drawables.tag(width, height);
            // Each drawing's top left is the tag's grown by its border; scene2d measures from the bottom.
            float margin = TagArt.margin(Drawables.sigma());
            place(shadow, textures.shadow, Drawables.SHADOW_PIXELS_PER_DP, margin, height);
            place(paper, textures.paper, styles.density, 1 / styles.density, height);
            drawnWidth = width;
            drawnHeight = height;
        }
        // It hangs from its hole.
        setOrigin(TagArt.HOLE_IN, height / 2);
        setRotation(tilt());
    }

    /** A drawing of {@code pixelsPerDp}, reaching {@code border} dp past the tag on every side. */
    private static void place(Image image, TextureRegion region, float pixelsPerDp, float border, float height) {
        image.setDrawable(new TextureRegionDrawable(region));
        float drawnWidth = region.getRegionWidth() / pixelsPerDp;
        float drawnHeight = region.getRegionHeight() / pixelsPerDp;
        image.setBounds(-border, height + border - drawnHeight, drawnWidth, drawnHeight);
    }
}
