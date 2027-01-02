package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Petals;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Surfaces;

/**
 * Shows one {@link ModalCard} over the scrim (surface at 60%, no blur), centred in the safe area. It enters
 * in 250 ms, from 0.95 scale and transparent, and leaves in 150 ms (DESIGN §4); with "Remove animations" on it only
 * fades, in 100 ms each way (DV-8). A card that takes another's place fades in over it as it fades out, and the scrim
 * stays, so the screen behind never flashes up between them (Phase 23a). While a card is up, a tap behind it goes
 * nowhere. Nothing waits on the motion: the card's buttons work as soon as it starts to appear. A card that's good news
 * may bring marigold petals, which fall behind it, over the scrim, and go with it (F23; Phase 30e).
 */
public final class ModalLayer extends WidgetGroup {

    private final Styles styles;
    private final Scrim scrim;
    private final Petals petals;
    private ModalCard card;
    /** The card fading out, or null: the last one, or the one another took the place of. */
    private ModalCard leaving;
    private float safeLeft;
    private float safeBottom;
    private float safeRight;
    private float safeTop;

    public ModalLayer(Styles styles) {
        this.styles = styles;
        scrim = new Scrim(styles);
        petals = new Petals(styles);
        addActor(scrim);
        addActor(petals);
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

    /** This card, over the one that's up, if any, as that fades out. */
    public void show(ModalCard next) {
        leave();
        if (next == leaving) {
            drop();
        }
        card = next;
        addActor(next);
        setVisible(true);
        setTouchable(Touchable.enabled);
        float seconds = styles.motion.fade(Motion.CARD_IN);
        scrim.clearActions();
        scrim.addAction(Actions.fadeIn(seconds, Motion.IN));
        next.getColor().a = 0;
        next.setScale(styles.motion.enterScale());
        next.addAction(Actions.parallel(Actions.fadeIn(seconds, Motion.IN),
                Actions.scaleTo(1, 1, seconds, Motion.IN)));
        petals.fall(next.takePetals());
        invalidate();
    }

    /** Takes the card away, then runs {@code after}; taps go through again at once. */
    public void hide(Runnable after) {
        if (card != null) {
            leave();
            setTouchable(Touchable.disabled);
            scrim.clearActions();
            scrim.addAction(Actions.sequence(Actions.fadeOut(styles.motion.fade(Motion.CARD_OUT), Motion.OUT),
                    Actions.run(() -> {
                        setVisible(false);
                        petals.stop();
                    })));
        }
        if (after != null) {
            after.run();
        }
    }

    /** The card that's up, if any, starts to go: it takes no more taps. One still going before it is gone now. */
    private void leave() {
        if (card == null) {
            return;
        }
        drop();
        leaving = card;
        card = null;
        leaving.setTouchable(Touchable.disabled);
        leaving.clearActions();
        float seconds = styles.motion.fade(Motion.CARD_OUT);
        float small = styles.motion.enterScale();
        leaving.addAction(Actions.sequence(Actions.parallel(Actions.fadeOut(seconds, Motion.OUT),
                Actions.scaleTo(small, small, seconds, Motion.OUT)), Actions.run(this::drop)));
    }

    /** The card fading out is gone, and as it was before it came, should it be shown again. */
    private void drop() {
        if (leaving != null) {
            leaving.clearActions();
            leaving.remove();
            leaving.setTouchable(Touchable.enabled);
            leaving = null;
        }
    }

    public boolean isShowing() {
        return card != null;
    }

    /** The petals fade with the scrim they fall over, as their card goes. */
    @Override
    public void act(float delta) {
        super.act(delta);
        petals.getColor().a = card == null ? scrim.getColor().a : 1;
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
        scrim.setBounds(0, 0, getWidth(), getHeight());
        petals.setBounds(0, 0, getWidth(), getHeight());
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

    /** What dims the screen behind the card. */
    private static final class Scrim extends Actor {

        private final Styles styles;
        private final Color fill = new Color(Palette.SURFACE);
        private final Color previous = new Color();

        Scrim(Styles styles) {
            this.styles = styles;
            fill.a = Surfaces.SCRIM_ALPHA;
            getColor().a = 0;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            previous.set(batch.getColor());
            batch.setColor(1, 1, 1, getColor().a * parentAlpha);
            styles.drawables.solid(fill).draw(batch, getX(), getY(), getWidth(), getHeight());
            batch.setColor(previous);
        }
    }
}
