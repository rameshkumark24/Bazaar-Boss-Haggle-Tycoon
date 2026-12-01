package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;

/**
 * Buttons side by side at the end of a row, the primary last (DESIGN §2.7); the panel's first one, Walk away,
 * may sit apart at the start. When they don't fit, as with XL text on a 320 dp phone, they stack full width
 * in the same order, the primary at the bottom: layouts reflow and never clip (DESIGN §6). It asks only for
 * the stacked width, so it never widens its panel.
 */
public final class ActionRow extends WidgetGroup {

    private final boolean firstApart;
    private boolean stacked;

    /** @param firstApart the first button sits at the start, the rest at the end */
    public ActionRow(boolean firstApart) {
        this.firstApart = firstApart;
    }

    public ActionRow button(Actor button) {
        addActor(button);
        invalidateHierarchy();
        return this;
    }

    @Override
    public float getPrefWidth() {
        float widest = 0;
        for (Actor child : getChildren()) {
            widest = Math.max(widest, prefWidth(child));
        }
        return widest;
    }

    @Override
    public float getMinWidth() {
        return getPrefWidth();
    }

    /** One line's height if they fit the width it has, or the stack's. Until it has a width: one line. */
    @Override
    public float getPrefHeight() {
        return fits(getWidth()) ? lineHeight() : stackHeight();
    }

    @Override
    public void layout() {
        boolean wasStacked = stacked;
        float width = getWidth();
        stacked = !fits(width);
        if (stacked) {
            float y = getHeight();
            for (Actor child : getChildren()) {
                float height = prefHeight(child);
                y -= height;
                child.setBounds(0, y, width, height);
                y -= Space.GAP;
            }
        } else {
            float line = getHeight();
            float x = width;
            for (int i = getChildren().size - 1; i >= 0; i--) {
                Actor child = getChildren().get(i);
                float childWidth = prefWidth(child);
                float height = prefHeight(child);
                boolean atStart = firstApart && i == 0;
                float left = atStart ? 0 : x - childWidth;
                child.setBounds(left, (line - height) / 2, childWidth, height);
                x = left - Space.GAP;
            }
        }
        // Like a wrapped label: a row that changed shape once it knew its width asks for layout again.
        if (stacked != wasStacked) {
            invalidateHierarchy();
        }
    }

    private boolean fits(float width) {
        if (width <= 0) {
            return true;
        }
        float total = 0;
        for (Actor child : getChildren()) {
            total += prefWidth(child);
        }
        return total + Space.GAP * Math.max(0, getChildren().size - 1) <= width;
    }

    private float lineHeight() {
        float tallest = 0;
        for (Actor child : getChildren()) {
            tallest = Math.max(tallest, prefHeight(child));
        }
        return tallest;
    }

    private float stackHeight() {
        float total = 0;
        for (Actor child : getChildren()) {
            total += prefHeight(child);
        }
        return total + Space.GAP * Math.max(0, getChildren().size - 1);
    }

    private static float prefWidth(Actor actor) {
        return actor instanceof Layout ? ((Layout) actor).getPrefWidth() : actor.getWidth();
    }

    private static float prefHeight(Actor actor) {
        return actor instanceof Layout ? ((Layout) actor).getPrefHeight() : actor.getHeight();
    }
}
