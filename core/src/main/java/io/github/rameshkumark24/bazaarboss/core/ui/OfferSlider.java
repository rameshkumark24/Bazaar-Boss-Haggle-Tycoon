package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Drawables;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * DESIGN §2.7's offer slider: "Your offer" and its value in price type above an 8 dp track, a 24 dp thumb
 * (28 while dragging) in a 48 dp target, and − and + nudges of one bazaar step at either end. The track is in two
 * colours that meet where an offer stops gaining and starts to lose, a bar from there to the thumb is as long as the
 * gain or the loss, and a line says it in words (F23 AC1; Phase 30e). The nudges
 * keep the track's target clear of the back gesture's edge zones (IN-4); the screen also excludes the track
 * from the gesture on Android 10+. It holds only the UI's choice before Offer (LLD §2.1).
 */
public final class OfferSlider extends Table {

    /** Hears the chosen price change, by a drag or a nudge. */
    public interface Listener {
        void changed(long value);
    }

    /** How an offer turns out for the player, as the view works it out. */
    public interface Deal {
        /** The price that neither gains nor loses, ₹. */
        long evenPrice();

        /** What this offer gains, ₹; below 0 it loses. */
        long gain(long offer);

        /** That in words, with the word that goes with the colour: "₹140 below market". */
        String words(long gain);
    }

    /** The track's 8 dp line, and its 48 dp target (DESIGN §2.7, component 3). */
    static final float TRACK = 8;
    static final float TARGET = 48;
    /** On a short screen the line runs this far over its target's lower edge, and the words stand over it, inside. */
    private static final float LOW = 14;

    private final Styles styles;
    private final DfLabel caption;
    private final DfLabel valueLabel;
    private final DfLabel gainLabel;
    private final GameButton less;
    private final GameButton more;
    private final Track track;
    /** What stands at the right of "Your offer": the genie (Phase 30d), or null. It asks for no room of its own. */
    private final Actor beside;
    private OfferRange range;
    private Deal deal;
    private long value;
    private boolean enabled = true;
    private boolean tight;
    /** What of its size the gain is written at: 1 but where the longest words are wider than a short screen's track. */
    private float gainShare = 1;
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
        // At XL a label's words are wider than the track on a small phone.
        gainLabel = new DfLabel(styles, "", styles.textSize.multiplier > 1 ? Type.CAPTION : Type.LABEL, Palette.TEXT);
        gainLabel.setTouchable(Touchable.disabled);
        less = GameButton.icon(styles, Icons.REMOVE, Strings.text(UiLine.LOWER_OFFER)).onTap(() -> nudge(false));
        more = GameButton.icon(styles, Icons.ADD, Strings.text(UiLine.RAISE_OFFER)).onTap(() -> nudge(true));
        track = new Track();
        build();
        showValue();
    }

    /**
     * On a short screen "Your offer" sits beside its price, not over it, and what the offer makes stands inside the
     * track's target: two lines less (BUILD-PLAN K14, K35). The price is a step smaller, for the genie's words.
     */
    public void setTight(boolean tight) {
        if (tight != this.tight) {
            this.tight = tight;
            valueLabel.setType(tight ? Type.PRICE_SHORT : Type.PRICE);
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
        if (!tight) {
            add(gainLabel).colspan(3).left().row();
        }
        add(less).size(TARGET);
        add(track).expandX().fillX().height(TARGET).padLeft(Space.GAP).padRight(Space.GAP);
        add(more).size(TARGET);
        if (tight) {
            addActor(gainLabel);
        }
    }

    @Override
    public void layout() {
        super.layout();
        if (tight) {
            float share = Math.min(1, track.getWidth() * gainShare / gainLabel.oneLineWidth());
            if (share != gainShare && gainLabel.oneLineWidth() > 0) {
                gainShare = share;
                gainLabel.setShare(share);
            }
            float width = gainLabel.getPrefWidth();
            gainLabel.setBounds(track.getX() + (track.getWidth() - width) / 2,
                    track.getY() + LOW + Drawables.THUMB / 2 + 1, width, gainLabel.getPrefHeight());
        }
    }

    public OfferSlider onChange(Listener listener) {
        this.listener = listener;
        return this;
    }

    /** The stops, the chosen price, and how each price turns out. An empty range disables the slider. */
    public void setRange(OfferRange range, long value, Deal deal) {
        this.range = range;
        this.deal = deal;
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
        long gain = on ? deal.gain(value) : 0;
        gainLabel.setText(on ? deal.words(gain) : "");
        gainLabel.setTextColor(gain > 0 ? Palette.PROFIT : gain < 0 ? Palette.LOSS : Palette.TEXT);
        less.setDisabled(!on || value <= range.low());
        more.setDisabled(!on || value >= range.high());
    }

    /** Where along the track an offer stops gaining, 0–1: exactly there, on a stop or between two. */
    float turnsAt() {
        return range.along(deal.evenPrice());
    }

    /** Whether the offers left of there are the ones that gain: when buying, where less is better. */
    boolean gainsBelow() {
        return deal.gain(deal.evenPrice() - 1) > 0;
    }

    /** The line, the bar for what the offer makes and the thumb, which follows the finger in bazaar steps. */
    private final class Track extends Widget {
        /** Between the two colours, dp. */
        private static final float GAP = 2;
        private final Color previous = new Color();
        private final Drawable off = styles.drawables.rounded(Radius.R4, Palette.DIVIDER);
        private final Drawable gaining = styles.drawables.rounded(Radius.R4, Palette.PROFIT_TRACK);
        private final Drawable losing = styles.drawables.rounded(Radius.R4, Palette.LOSS_TRACK);
        private final Drawable gain = styles.drawables.rounded(Radius.R4, Palette.PROFIT);
        private final Drawable loss = styles.drawables.rounded(Radius.R4, Palette.LOSS);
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
            float centreY = getY() + (tight ? LOW : getHeight() / 2);
            float left = getX() + inset;
            float usable = Math.max(1, getWidth() - 2 * inset);
            previous.set(batch.getColor());
            batch.setColor(1, 1, 1, getColor().a * parentAlpha);
            boolean on = enabled && range != null;
            float thumbX = on ? left + usable * range.fractionOf(value) : left;
            if (on) {
                drawTurn(batch, left, usable, thumbX, centreY - TRACK / 2);
            } else {
                line(batch, off, left, left + usable, centreY - TRACK / 2);
            }
            Drawable thumb = styles.drawables.thumb(on && dragging, on ? Palette.TEXT : Palette.TEXT_DISABLED);
            float size = thumb.getMinWidth();
            thumb.draw(batch, thumbX - size / 2, centreY - size / 2, size, size);
            batch.setColor(previous);
        }

        /** The two colours, meeting where the offer turns, and the bar from there to the thumb. */
        private void drawTurn(Batch batch, float left, float usable, float thumbX, float y) {
            float right = left + usable;
            float turn = left + usable * turnsAt();
            boolean below = gainsBelow();
            line(batch, below ? gaining : losing, left, turn - GAP / 2, y);
            line(batch, below ? losing : gaining, turn + GAP / 2, right, y);
            Drawable bar = below == thumbX < turn ? gain : loss;
            if (thumbX < turn) {
                line(batch, bar, thumbX, turn - GAP / 2, y);
            } else {
                line(batch, bar, turn + GAP / 2, thumbX, y);
            }
        }

        /** A stretch of the track with rounded ends; one too short for them isn't drawn. */
        private void line(Batch batch, Drawable colour, float from, float to, float y) {
            if (to - from >= TRACK) {
                colour.draw(batch, from, y, to - from, TRACK);
            }
        }
    }
}
