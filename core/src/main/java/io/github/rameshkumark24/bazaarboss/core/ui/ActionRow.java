package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;

/**
 * Buttons side by side at the end of a row, the primary last (DESIGN §2.7); the panel's first one, Walk away,
 * may sit apart at the start. A row a little too wide keeps its line, each button with less room beside its words
 * (Phase 30g). When they don't fit, as with XL text on a 320 dp phone, the primary takes a full line of its own below
 * the others; if even those don't fit, all stack full width, the primary at the bottom. Layouts reflow and never clip
 * (DESIGN §6). It asks only for its narrowest width, so it never widens a panel.
 */
public final class ActionRow extends WidgetGroup {

    private enum Shape {
        ONE_LINE,
        PRIMARY_BELOW,
        STACKED
    }

    /** The least room at each side of a button's words: what it has over this, it gives up to keep a line whole. */
    static final float BESIDE_WORDS = Space.S12;

    private final boolean firstApart;
    private Shape shape = Shape.ONE_LINE;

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

    /** The height of the shape that fits the width it has; until it has a width, one line. */
    @Override
    public float getPrefHeight() {
        int count = getChildren().size;
        switch (shapeFor(getWidth())) {
            case ONE_LINE:
                return lineHeight(0, count);
            case PRIMARY_BELOW:
                return lineHeight(0, count - 1) + Space.GAP + prefHeight(getChildren().get(count - 1));
            default:
                float total = 0;
                for (Actor child : getChildren()) {
                    total += prefHeight(child);
                }
                return total + Space.GAP * Math.max(0, count - 1);
        }
    }

    @Override
    public void layout() {
        Shape was = shape;
        float width = getWidth();
        int count = getChildren().size;
        shape = shapeFor(width);
        float top = getHeight();
        if (shape == Shape.STACKED) {
            for (Actor child : getChildren()) {
                float height = prefHeight(child);
                top -= height;
                child.setBounds(0, top, width, height);
                top -= Space.GAP;
            }
        } else if (shape == Shape.PRIMARY_BELOW) {
            float line = lineHeight(0, count - 1);
            layLine(0, count - 1, width, top - line, line);
            Actor primary = getChildren().get(count - 1);
            float height = prefHeight(primary);
            primary.setBounds(0, top - line - Space.GAP - height, width, height);
        } else {
            layLine(0, count, width, 0, top);
        }
        // Like a wrapped label: a row that changed shape once it knew its width asks for layout again.
        if (shape != was) {
            invalidateHierarchy();
        }
    }

    /** Children {@code from} to before {@code to} on one line: the first apart if asked, the rest at the end. */
    private void layLine(int from, int to, float width, float bottom, float height) {
        float wanted = wanted(from, to);
        float part = wanted > width ? (wanted - width) / (wanted - least(from, to)) : 0;
        float x = width;
        for (int i = to - 1; i >= from; i--) {
            Actor child = getChildren().get(i);
            float childWidth = prefWidth(child) - part * gives(child);
            float childHeight = prefHeight(child);
            float left = firstApart && i == from ? 0 : x - childWidth;
            child.setBounds(left, bottom + (height - childHeight) / 2, childWidth, childHeight);
            x = left - Space.GAP;
        }
    }

    private Shape shapeFor(float width) {
        int count = getChildren().size;
        if (width <= 0 || fits(0, count, width)) {
            return Shape.ONE_LINE;
        }
        return count > 2 && fits(0, count - 1, width) ? Shape.PRIMARY_BELOW : Shape.STACKED;
    }

    private boolean fits(int from, int to, float width) {
        return least(from, to) <= width;
    }

    /** What these take side by side, each as wide as it would like. */
    private float wanted(int from, int to) {
        float total = Space.GAP * Math.max(0, to - from - 1);
        for (int i = from; i < to; i++) {
            total += prefWidth(getChildren().get(i));
        }
        return total;
    }

    /** The same with each giving all it can. */
    private float least(int from, int to) {
        float total = wanted(from, to);
        for (int i = from; i < to; i++) {
            total -= gives(getChildren().get(i));
        }
        return total;
    }

    /** What it can give up: never its words' room, nor any of a tap target's 48 dp. A heading or a tag gives nothing. */
    private static float gives(Actor child) {
        if (!(child instanceof GameButton)) {
            return 0;
        }
        float spare = ((GameButton) child).getPadX() - 2 * BESIDE_WORDS;
        return Math.max(0, Math.min(spare, prefWidth(child) - Space.S48));
    }

    private float lineHeight(int from, int to) {
        float tallest = 0;
        for (int i = from; i < to; i++) {
            tallest = Math.max(tallest, prefHeight(getChildren().get(i)));
        }
        return tallest;
    }

    private static float prefWidth(Actor actor) {
        return actor instanceof Layout ? ((Layout) actor).getPrefWidth() : actor.getWidth();
    }

    private static float prefHeight(Actor actor) {
        return actor instanceof Layout ? ((Layout) actor).getPrefHeight() : actor.getHeight();
    }
}
