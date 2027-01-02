package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * The shop's sign (DESIGN §2.7, component 18; Phase 30g): the game's name in painted letters on a blue board, in a teak
 * frame, a marigold at each end. It hangs over the awning on the first screen, and says whose card a shared deal card
 * is. It's as wide as it's given; narrower than its letters need, all of it is that much smaller.
 */
public final class Signboard extends WidgetGroup {

    /** The board with its frame, dp, at its full size. */
    static final float HEIGHT = 64;
    private static final float FRAME = Space.S4;

    private final Drawable frame;
    private final Drawable board;
    private final DfLabel name;
    private final Image left;
    private final Image right;
    /** The narrowest it's drawn at its full size. */
    private final float needs;
    private float share = 1;

    public Signboard(Styles styles) {
        frame = styles.drawables.rounded(Radius.R8, Palette.SCENE_COUNTER_EDGE);
        board = styles.drawables.rounded(Radius.R4, Palette.SIGN_BOARD);
        name = new DfLabel(styles, Strings.text(UiLine.GAME_NAME), Type.SIGN, Palette.MARIGOLD_LIGHT);
        left = new Image(new TextureRegionDrawable(styles.drawables.flower(true)));
        right = new Image(new TextureRegionDrawable(styles.drawables.flower(true)));
        needs = name.getPrefWidth() + 2 * (Drawables.FLOWER + Space.S12) + 2 * (FRAME + Space.S8);
        addActor(left);
        addActor(name);
        addActor(right);
        setTouchable(Touchable.disabled);
    }

    @Override
    public float getPrefWidth() {
        return needs;
    }

    /** It fits whatever it's given, where a group would hold out for the width it prefers. */
    @Override
    public float getMinWidth() {
        return 0;
    }

    @Override
    public float getPrefHeight() {
        return HEIGHT * (getWidth() > 0 ? Math.min(1, getWidth() / needs) : 1);
    }

    @Override
    public void layout() {
        float now = Math.min(1, getWidth() / needs);
        if (now != share) {
            share = now;
            name.setShare(now);
            // Its height follows its width, which it knows only now: the row around it lays out again.
            invalidateHierarchy();
        }
        float flower = Drawables.FLOWER * share;
        float gap = Space.S12 * share;
        float width = name.getPrefWidth();
        float middle = getHeight() / 2;
        float x = (getWidth() - width) / 2;
        name.setBounds(x, middle - name.getPrefHeight() / 2, width, name.getPrefHeight());
        left.setBounds(x - gap - flower, middle - flower / 2, flower, flower);
        right.setBounds(x + width + gap, middle - flower / 2, flower, flower);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
        frame.draw(batch, getX(), getY(), getWidth(), getHeight());
        board.draw(batch, getX() + FRAME, getY() + FRAME, getWidth() - 2 * FRAME, getHeight() - 2 * FRAME);
        super.draw(batch, parentAlpha);
    }
}
