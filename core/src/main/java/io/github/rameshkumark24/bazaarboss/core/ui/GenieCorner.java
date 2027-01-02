package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieSays;

/**
 * Deepu in the empty corner of a screen (DESIGN §2.7, component 15; Phase 30d): its figure at the right, and what it
 * says in a bubble at its left. It takes the room it's given and asks for none, so a screen lies exactly as it does
 * without it. Where its words don't fit, XL text on a small phone, the figure shows alone, and a tap on it opens the
 * tips card, which begins with them.
 */
public final class GenieCorner extends WidgetGroup {

    /** How far it may rise over its row, into the gap above. */
    private static final float RISE = Space.S8;
    /** Smaller than a tap's target, and it's left out. */
    private static final float SMALLEST = Space.S48;

    private final Genie figure;
    private final Table bubble = new Table();
    private final DfLabel words;
    private GenieSays says;

    /** @param onTap what a tap on it does, or null for nothing: at the auction the time is running */
    public GenieCorner(Styles styles, Runnable onTap) {
        figure = new Genie(styles, Genie.SIZE);
        words = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT);
        words.setWrap(true, Align.left);
        bubble.setBackground(styles.drawables.rounded(Radius.R8, Palette.SURFACE_TONAL));
        bubble.pad(Space.S4, Space.S8, Space.S4, Space.S8);
        bubble.add(words).grow();
        addActor(bubble);
        addActor(figure);
        setTouchable(Touchable.childrenOnly);
        if (onTap != null) {
            figure.setTouchable(Touchable.enabled);
            figure.addListener(new TapListener(onTap));
            bubble.setTouchable(Touchable.enabled);
            bubble.addListener(new TapListener(onTap));
        }
    }

    /** What it says now; the same again changes nothing, so it only stirs for something new. */
    public void show(GenieSays next) {
        if (next.equals(says)) {
            return;
        }
        says = next;
        words.voiced(next.lineId()).setText(Strings.text(next.lineId()));
        figure.show(next.mood());
        invalidate();
    }

    /** Whether its words had room, and show. */
    boolean saysItsWords() {
        return bubble.isVisible();
    }

    @Override
    public float getPrefWidth() {
        return 0;
    }

    @Override
    public float getPrefHeight() {
        return 0;
    }

    @Override
    public void layout() {
        float high = getHeight() + RISE;
        float side = Math.min(Genie.SIZE, high);
        figure.setVisible(side >= SMALLEST && getWidth() >= side);
        figure.setShownSize(side);
        figure.setBounds(getWidth() - side, 0, side, side);
        float room = getWidth() - side - Space.GAP - bubble.getPadX();
        float wide = Math.min(room, (float) Math.ceil(words.oneLineWidth()) + 1);
        boolean fits = figure.isVisible() && says != null && room >= words.widestWord();
        if (fits) {
            words.setWidth(wide);
            float tall = words.getPrefHeight() + bubble.getPadY();
            fits = tall <= high;
            if (fits) {
                bubble.setBounds(getWidth() - side - Space.GAP - wide - bubble.getPadX(),
                        Math.max(0, (side - tall) / 2), wide + bubble.getPadX(), tall);
                bubble.validate();
            }
        }
        bubble.setVisible(fits);
    }
}
