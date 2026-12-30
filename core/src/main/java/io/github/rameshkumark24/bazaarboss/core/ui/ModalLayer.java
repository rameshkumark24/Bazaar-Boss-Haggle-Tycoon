package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Surfaces;

/**
 * Shows one {@link ModalCard} over the scrim (surface at 60%, no blur), centred in the safe area. It enters
 * in 250 ms, from 0.95 scale and transparent, and leaves in 150 ms (DESIGN §4); with "Remove animations" on it only
 * fades, in 100 ms each way (DV-8). While it's up, a tap behind it goes nowhere. Nothing waits on the motion: the
 * card's buttons work as soon as it starts to appear.
 */
public final class ModalLayer extends WidgetGroup {

    private final Styles styles;
    private final Color scrim;
    private final Color previous = new Color();
    private ModalCard card;
    private float safeLeft;
    private float safeBottom;
    private float safeRight;
    private float safeTop;

    public ModalLayer(Styles styles) {
        this.styles = styles;
        scrim = new Color(Palette.SURFACE);
        scrim.a = Surfaces.SCRIM_ALPHA;
        setFillParent(true);
        setVisible(false);
        setTouchable(Touchable.enabled);
    }

    /** The bars and cutout to keep the card out of, in dp. */
    public void setSafeArea(float left, float bottom, float right, float top) {
        safeLeft = left;
        safeBottom = bottom;
        safeRight = right;
        safeTop = top;
        invalidate();
    }

    public void show(ModalCard next) {
        // A card still leaving goes now: clearing the actions cancels the step that would remove it.
        clearActions();
        clearChildren();
        card = next;
        addActor(card);
        setVisible(true);
        setTouchable(Touchable.enabled);
        getColor().a = 0;
        float seconds = styles.motion.fade(Motion.CARD_IN);
        addAction(Actions.fadeIn(seconds, Motion.IN));
        card.setScale(styles.motion.enterScale());
        card.addAction(Actions.scaleTo(1, 1, seconds, Motion.IN));
        invalidate();
    }

    /** Takes the card away, then runs {@code after}; taps go through again at once. */
    public void hide(Runnable after) {
        if (card == null) {
            if (after != null) {
                after.run();
            }
            return;
        }
        ModalCard leaving = card;
        card = null;
        setTouchable(Touchable.disabled);
        clearActions();
        float seconds = styles.motion.fade(Motion.CARD_OUT);
        float small = styles.motion.enterScale();
        leaving.addAction(Actions.scaleTo(small, small, seconds, Motion.OUT));
        addAction(Actions.sequence(Actions.fadeOut(seconds, Motion.OUT), Actions.run(() -> {
            leaving.remove();
            if (card == null) {
                setVisible(false);
            }
        })));
        if (after != null) {
            after.run();
        }
    }

    public boolean isShowing() {
        return card != null;
    }

    /** Back while a card is up: its safe choice (APP-FLOW §1.7). True if the card took it. */
    public boolean back() {
        if (card == null || card.backAction() == null) {
            return card != null;
        }
        card.backAction().run();
        return true;
    }

    @Override
    public void layout() {
        if (card == null) {
            return;
        }
        float areaWidth = getWidth() - safeLeft - safeRight;
        float areaHeight = getHeight() - safeBottom - safeTop;
        float width = Math.min(ModalCard.MAX_WIDTH, areaWidth - 2 * Space.SIDE);
        // Wrapped lines know their height only once they know their width: lay out once at the width first.
        card.setWidth(width);
        card.invalidate();
        card.validate();
        card.invalidate();
        float height = Math.min(card.getPrefHeight(), areaHeight - 2 * Space.SIDE);
        card.setBounds(safeLeft + (areaWidth - width) / 2, safeBottom + (areaHeight - height) / 2, width, height);
        card.setOrigin(width / 2, height / 2);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        validate();
        previous.set(batch.getColor());
        batch.setColor(1, 1, 1, getColor().a * parentAlpha);
        styles.drawables.solid(scrim).draw(batch, getX(), getY(), getWidth(), getHeight());
        batch.setColor(previous);
        super.draw(batch, parentAlpha);
    }
}
