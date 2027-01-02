package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * DESIGN §2.7's offer slider: "Your offer" and its value in price type above a 4 dp track, a 24 dp thumb
 * (28 while dragging) in a 48 dp target, and − and + nudges of one bazaar step at either end. The nudges
 * keep the track's target clear of the back gesture's edge zones (IN-4); the screen also excludes the track
 * from the gesture on Android 10+. It holds only the UI's choice before Offer (LLD §2.1).
 */
public final class OfferSlider extends Table {

    /** Hears the chosen price change, by a drag or a nudge. */
    public interface Listener {
        void changed(long value);
    }

    /** The track's 4 dp line, and its 48 dp target (DESIGN §2.7, component 3). */
    static final float TRACK = 4;
    static final float TARGET = 48;

    private final Styles styles;
    private final DfLabel caption;
    private final DfLabel valueLabel;
    private final GameButton less;
    private final GameButton more;
    private final Track track;
    /** What stands at the right of "Your offer": the genie (Phase 30d), or null. It asks for no room of its own. */
    private final Actor beside;
    private OfferRange range;
    private long value;
    private boolean enabled = true;
    private boolean tight;
    private boolean spoken;
    private boolean dragging;
    private Listener listener;

    public OfferSlider(Styles styles) {
        this(styles, null);
    }

    /** @param beside what fills the corner at the right of "Your offer" and its price, or null */
    public OfferSlider(Styles styles, Actor beside) {
        this.styles = styles;
        this.beside = beside;
        caption = new DfLabel(styles, Strings.text(UiLine.YOUR_OFFER), Type.CAPTION, Palette.TEXT_MUTED);
        valueLabel = new DfLabel(styles, "", Type.PRICE, Palette.TEXT);
        less = GameButton.icon(styles, Icons.REMOVE, Strings.text(UiLine.LOWER_OFFER)).onTap(() -> nudge(false));
        more = GameButton.icon(styles, Icons.ADD, Strings.text(UiLine.RAISE_OFFER)).onTap(() -> nudge(true));
        track = new Track();
        build();
        showValue();
    }

    /** On a short screen "Your offer" sits beside its price, not over it: a line less (BUILD-PLAN K14, K35). */
    public void setTight(boolean tight) {
        if (tight != this.tight) {
            this.tight = tight;
            build();
            invalidateHierarchy();
        }
    }

    /**
     * Whether the genie is at the right now. On a short screen "Your offer" then goes, and its words have that room: the
     * button below names the same price. At XL they wouldn't fit even so, and the label stays (BUILD-PLAN K55).
     */
    public void setSpokenBeside(boolean spoken) {
        if (spoken != this.spoken) {
            this.spoken = spoken;
            build();
            invalidateHierarchy();
        }
    }

    private boolean labelled() {
        return !spoken || styles.textSize == TextSize.XL;
    }

    private void build() {
        clearChildren();
        Table words = new Table();
        if (tight) {
            if (labelled()) {
                words.add(caption).padRight(Space.S8);
            }
            words.add(valueLabel);
        } else {
            words.add(caption).left().row();
            words.add(valueLabel).left().padBottom(Space.S4);
        }
        Table head = new Table();
        head.add(words).left();
        head.add(beside).grow().padLeft(Space.GAP);
        add(head).colspan(3).growX().row();
        add(less).size(TARGET);
        add(track).expandX().fillX().height(TARGET).padLeft(Space.GAP).padRight(Space.GAP);
        add(more).size(TARGET);
    }

    public OfferSlider onChange(Listener listener) {
        this.listener = listener;
        return this;
    }

    /** The stops and the chosen price. An empty range disables the slider. */
    public void setRange(OfferRange range, long value) {
        this.range = range;
        enabled = !range.isEmpty();
        this.value = enabled ? range.clamp(value) : 0;
        showValue();
    }

    public long value() {
        return value;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** Busy while a commit runs: the nudges ignore taps, and so does the track. */
    public void setBusy(boolean busy) {
        less.setBusy(busy, false);
        more.setBusy(busy, false);
        track.busy = busy;
    }

    /** The track's 48 dp target in stage coordinates: the area kept from the back gesture (IN-4). */
    public Rectangle trackArea(Rectangle out) {
        Vector2 corner = track.localToStageCoordinates(new Vector2(0, 0));
        return out.set(corner.x, corner.y, track.getWidth(), track.getHeight());
    }

    private void nudge(boolean up) {
        if (enabled) {
            choose(up ? range.next(value) : range.previous(value));
        }
    }

    private void choose(long chosen) {
        if (chosen != value) {
            value = chosen;
            showValue();
            if (listener != null) {
                listener.changed(value);
            }
        }
    }

    private void showValue() {
        boolean on = enabled && range != null;
        valueLabel.setText(on ? IndianNumberFormat.rupees(value) : "");
        valueLabel.setTextColor(on ? Palette.TEXT : Palette.TEXT_DISABLED);
        less.setDisabled(!on || value <= range.low());
        more.setDisabled(!on || value >= range.high());
    }

    /** The line, the filled part and the thumb, which follows the finger in bazaar steps. */
    private final class Track extends Widget {
        private final Color previous = new Color();
        private boolean busy;

        Track() {
            addListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    if (!enabled || busy || range == null || pointer != 0) {
                        return false;
                    }
                    dragging = true;
                    follow(x);
                    return true;
                }

                @Override
                public void touchDragged(InputEvent event, float x, float y, int pointer) {
                    follow(x);
                }

                @Override
                public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    dragging = false;
                }
            });
        }

        /** The thumb's centre runs from one radius in from the left end to one radius in from the right. */
        private void follow(float x) {
            float inset = Drawables.THUMB / 2;
            float usable = Math.max(1, getWidth() - 2 * inset);
            choose(range.valueAt((x - inset) / usable));
        }

        @Override
        public float getPrefHeight() {
            return TARGET;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            float inset = Drawables.THUMB / 2;
            float centreY = getY() + getHeight() / 2;
            float left = getX() + inset;
            float usable = Math.max(1, getWidth() - 2 * inset);
            previous.set(batch.getColor());
            batch.setColor(1, 1, 1, getColor().a * parentAlpha);
            styles.drawables.solid(Palette.DIVIDER).draw(batch, left, centreY - TRACK / 2, usable, TRACK);
            boolean on = enabled && range != null;
            float thumbX = on ? left + usable * range.fractionOf(value) : left;
            if (on) {
                styles.drawables.solid(Palette.TEXT_MUTED).draw(batch, left, centreY - TRACK / 2, thumbX - left, TRACK);
            }
            Drawable thumb = styles.drawables.thumb(on && dragging, on ? Palette.TEXT : Palette.TEXT_DISABLED);
            float size = thumb.getMinWidth();
            thumb.draw(batch, thumbX - size / 2, centreY - size / 2, size, size);
            batch.setColor(previous);
        }
    }
}
