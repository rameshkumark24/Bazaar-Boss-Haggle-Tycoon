package io.github.rameshkumark24.bazaarboss.core.ui.fx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * A number that counts to its new amount, once (F23 AC7; DESIGN §4; Phase 30e): the cash in a top bar, what a deal made.
 * Its label holds the final words from the first frame, so whatever reads the screen is right at any moment. While it
 * counts, the amounts on the way are drawn in the label's place, and are no part of the screen. It takes the room of the
 * wider of the two, so nothing beside it is ever drawn over.
 */
public final class CountUp extends WidgetGroup {

    /** The words around an amount: "+₹125 profit". */
    public interface Words {
        String at(long amount);
    }

    private final Motion motion;
    private final DfLabel label;
    private final DfLabel passing;
    private final Beat beat = new Beat();
    private final int align;
    private boolean wraps;
    private Words words;
    private long from;
    private long to;
    private long drawn;
    private float wait;

    /** @param align where the words sit in the room they have, {@link Align#left} or right */
    public CountUp(Styles styles, Type type, Color color, int align) {
        motion = styles.motion;
        label = new DfLabel(styles, "", type, color);
        passing = new DfLabel(styles, "", type, color);
        this.align = align;
        addActor(label);
        setTransform(false);
    }

    /** Wraps its words to the width it's given. */
    public CountUp wrapped() {
        wraps = true;
        label.setWrap(true, align);
        passing.setWrap(true, align);
        return this;
    }

    public void setTextColor(Color color) {
        label.setTextColor(color);
        passing.setTextColor(color);
    }

    /** This amount, simply there. */
    public void show(long amount, Words words) {
        this.words = words;
        to = amount;
        beat.end();
        label.setText(words.at(amount));
        invalidateHierarchy();
    }

    /**
     * From one amount to another, after this wait: at once with "Remove animations" on, or when nothing changed.
     *
     * @param wait seconds to stand at the first amount, for what comes before it
     */
    public void count(long from, long to, Words words, float wait) {
        show(to, words);
        if (from == to || !motion.moves()) {
            return;
        }
        this.from = from;
        this.wait = wait;
        drawn = from;
        passing.setText(words.at(from));
        beat.start(wait + Motion.COUNT);
        invalidateHierarchy();
    }

    public boolean counting() {
        return beat.running();
    }

    /** The words on screen now: on the way, or the final ones. */
    CharSequence showing() {
        return beat.running() ? passing.getText() : label.getText();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (!beat.running()) {
            return;
        }
        beat.pass(delta);
        if (!beat.running()) {
            invalidateHierarchy();
            return;
        }
        float along = Math.max(0, beat.seconds() - wait) / Motion.COUNT;
        long now = from + Math.round((to - from) * (double) Motion.IN.apply(Math.min(1, along)));
        if (now != drawn) {
            drawn = now;
            passing.setText(words.at(now));
        }
    }

    @Override
    public float getPrefWidth() {
        return beat.running() ? Math.max(label.getPrefWidth(), passing.getPrefWidth()) : label.getPrefWidth();
    }

    @Override
    public float getPrefHeight() {
        if (wraps && getWidth() > 0 && label.getWidth() != getWidth()) {
            label.setWidth(getWidth());
        }
        return label.getPrefHeight();
    }

    @Override
    public void layout() {
        float width = wraps ? getWidth() : label.getPrefWidth();
        label.setBounds((align & Align.right) != 0 ? getWidth() - width : 0, 0, width, getHeight());
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!beat.running()) {
            super.draw(batch, parentAlpha);
            return;
        }
        validate();
        float width = wraps ? getWidth() : passing.getPrefWidth();
        passing.setBounds(getX() + ((align & Align.right) != 0 ? getWidth() - width : 0), getY(), width, getHeight());
        passing.draw(batch, parentAlpha * getColor().a);
    }
}
