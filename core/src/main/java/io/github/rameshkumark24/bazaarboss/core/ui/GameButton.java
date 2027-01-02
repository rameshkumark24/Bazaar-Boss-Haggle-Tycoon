package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Lip;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * DESIGN §2.7's Button, and the quick-offer chip, which is a secondary button. Every kind has the same
 * states: pressed on touch-down, disabled (greyed, ignores taps, keeps its size) and busy (ignores taps while a commit
 * runs; the tapped one says "Saving…" after 400 ms). A primary or secondary button's face stands on a lip, and pressed
 * it goes down onto it (Phase 30h); a text or icon button has no face, so it takes a fill and a 0.97 scale.
 */
public final class GameButton extends Button {

    public enum Kind {
        /** Marigold: the one primary action on a screen, 52 dp high. */
        PRIMARY(52),
        /** Tonal, 48 dp: other actions, and the quick-offer chips. */
        SECONDARY(48),
        /** No fill, in text-muted, 48 dp. */
        TEXT(48),
        /** A 24 dp glyph in a 48 dp square. */
        ICON(48);

        final float height;

        Kind(float height) {
            this.height = height;
        }
    }

    /** The label sits in the middle of the face, which is this far over the button's own, or under it once pressed. */
    private static final float LABEL_OFF = Lip.HIGH / 2;

    private final Styles styles;
    private final Kind kind;
    private final Motion motion;
    /** A pressed face, down on its foot, or kept up with "Remove animations"; both null on a button with no face. */
    private final Drawable faceDown;
    private final Drawable faceHeld;
    private final DfLabel label;
    /** The line under the label, where a button has one: what its tap does to the player's money. */
    private DfLabel note;
    private Color noteColor;
    private String accessibleName;
    /** The tap, and the pressed look, which asks for the frame that clears it (K24). */
    private final TapListener tap;
    private CharSequence text;
    private Runnable onTap;
    private boolean busy;
    private String busyWords = UiLine.SAVING;
    private boolean saysSaving;
    private float busyFor;
    /** The width when it went busy: "Saving…" never makes the button, and its row, jump. */
    private float busyWidth;
    private float restsFor;

    private GameButton(Styles styles, Kind kind, CharSequence text, Type type, String accessibleName) {
        super(style(styles, kind));
        this.styles = styles;
        this.kind = kind;
        this.motion = styles.motion;
        this.text = text;
        this.accessibleName = accessibleName;
        label = new DfLabel(styles, text, type, Palette.TEXT);
        add(label);
        // A text button has no fill to frame: the padding only widens the target, so it gives a row more room.
        float side = kind == Kind.ICON ? 0 : kind == Kind.TEXT ? Space.S12 : Space.S16;
        pad(0, side, 0, side);
        faceDown = hasFace(kind) ? getStyle().down : null;
        faceHeld = hasFace(kind) ? Lip.standing(styles.drawables, pressedFace(kind), foot(kind)) : null;
        // Only what scales needs a transform of its own, which costs a batch each time it's drawn.
        setTransform(!hasFace(kind));
        tap = new TapListener(this::tapped);
        addListener(tap);
    }

    private void tapped() {
        if (!isDisabled() && !busy && onTap != null) {
            onTap.run();
        }
    }

    /** A button with a label: primary, secondary or text. */
    public static GameButton labelled(Styles styles, Kind kind, CharSequence text) {
        if (kind == Kind.ICON) {
            throw new IllegalArgumentException("an icon button needs its glyph and a name: use icon()");
        }
        return new GameButton(styles, kind, text, Type.LABEL, null);
    }

    /**
     * An icon button: a Material Symbols glyph from the icon atlas, and a name in words for a screen reader
     * one day (DESIGN §6).
     */
    public static GameButton icon(Styles styles, char glyph, String accessibleName) {
        return new GameButton(styles, Kind.ICON, String.valueOf(glyph), Type.ICON, accessibleName);
    }

    /** Less padding beside its label, so more buttons fit on a line; its target stays 48 dp at the least (K14). */
    public GameButton tight(boolean tight) {
        float side = tight ? Space.S8 : kind == Kind.TEXT ? Space.S12 : Space.S16;
        if (kind != Kind.ICON && getPadLeft() != side) {
            pad(0, side, 0, side);
            invalidateHierarchy();
        }
        return this;
    }

    /**
     * A line under the label, in its own colour: on Accept, what that price gains or loses (PRD F23 AC11; DESIGN §2.7,
     * 1). Both fit in the button's 48 dp at M; with larger text it grows to hold them. It may take 4 dp of the room at
     * each side of the label: a few small words longer than it then make no button wider, and break no row.
     */
    public GameButton note(CharSequence words, Color color) {
        noteColor = color;
        if (note == null) {
            note = new DfLabel(styles, words, Type.CAPTION, color);
            row();
            add(note).pad(-Space.S4, -Space.S4, 0, -Space.S4);
        } else {
            note.setText(words);
        }
        return this;
    }

    /** Another glyph and name on an icon button: one that turns something on and off. */
    public void setIcon(char glyph, String name) {
        accessibleName = name;
        setText(String.valueOf(glyph));
    }

    public GameButton onTap(Runnable action) {
        this.onTap = action;
        return this;
    }

    public void setText(CharSequence text) {
        this.text = text;
        if (!(busy && saysSaving && busyFor >= Motion.BUSY_LABEL_AFTER)) {
            label.setText(text);
        }
    }

    /** Disabled for this long on screen, then it takes taps: the last tap on what stood here before isn't for it. */
    public GameButton restsFor(float seconds) {
        restsFor = seconds;
        setDisabled(seconds > 0);
        return this;
    }

    /** What it says while busy, instead of "Saving…": Start over's "Deleting…" (F17). */
    public GameButton busySays(String lineId) {
        busyWords = lineId;
        return this;
    }

    /**
     * Busy while a commit runs: taps are ignored. The button that was tapped ({@code saysSaving}) shows
     * "Saving…" if the commit takes longer than 400 ms (DESIGN §2.7).
     */
    public void setBusy(boolean busy, boolean saysSaving) {
        boolean wasSaying = this.busy && this.saysSaving && busyFor >= Motion.BUSY_LABEL_AFTER;
        this.busy = busy;
        this.saysSaving = busy && saysSaving;
        this.busyFor = 0;
        busyWidth = busy ? getWidth() : 0;
        if (wasSaying) {
            label.setText(text);
        }
        invalidateHierarchy();
    }

    public boolean isBusy() {
        return busy;
    }

    public Kind kind() {
        return kind;
    }

    /** The name a screen reader would read: the label, or an icon button's own name. */
    public String accessibleName() {
        return accessibleName != null ? accessibleName : text.toString();
    }

    /**
     * Busy and disabled buttons show no press: the tap does nothing. The look is {@link TapListener}'s, not libGDX's
     * button's: that one asks for the next frame only after drawing, too late for a look that ended meanwhile, which
     * then stayed until something else drew (K24).
     */
    @Override
    public boolean isPressed() {
        return tap != null && !busy && !isDisabled() && tap.isVisualPressed();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (restsFor > 0) {
            restsFor(Math.max(0, restsFor - delta));
            Gdx.graphics.requestRendering();
        }
        if (busy && saysSaving && busyFor < Motion.BUSY_LABEL_AFTER) {
            busyFor += delta;
            if (busyFor >= Motion.BUSY_LABEL_AFTER) {
                label.setText(Strings.text(busyWords));
            } else {
                Gdx.graphics.requestRendering();
            }
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (hasFace(kind)) {
            getStyle().down = motion.moves() ? faceDown : faceHeld;
            getStyle().pressedOffsetY = motion.moves() ? -LABEL_OFF : LABEL_OFF;
        } else {
            setOrigin(getWidth() / 2, getHeight() / 2);
            setScale(isPressed() ? motion.pressedScale() : 1);
        }
        label.setTextColor(labelColor());
        if (note != null) {
            // A colour reads on the button's own face, not on its lighter pressed one.
            note.setTextColor(isDisabled() || isPressed() ? labelColor() : noteColor);
        }
        super.draw(batch, parentAlpha);
    }

    // Button's constructor asks for these, and for isPressed, before this class has set its own: hence the null checks.

    @Override
    public float getPrefHeight() {
        if (kind == null) {
            return super.getPrefHeight();
        }
        // Two lines fill a face, so they're kept off its lip and its edges.
        float aroundTwo = note == null ? 0 : Lip.HIGH + Space.S4;
        return Math.max(kind.height, super.getPrefHeight() + aroundTwo);
    }

    @Override
    public float getPrefWidth() {
        if (kind == null) {
            return super.getPrefWidth();
        }
        return kind == Kind.ICON ? kind.height : Math.max(Math.max(kind.height, busyWidth), super.getPrefWidth());
    }

    @Override
    public float getMinHeight() {
        return kind == null ? super.getMinHeight() : kind.height;
    }

    private Color labelColor() {
        if (isDisabled()) {
            return Palette.TEXT_DISABLED;
        }
        switch (kind) {
            case PRIMARY:
                return Palette.ON_ACCENT;
            case TEXT:
                return Palette.TEXT_MUTED;
            default:
                return Palette.TEXT;
        }
    }

    private static boolean hasFace(Kind kind) {
        return kind == Kind.PRIMARY || kind == Kind.SECONDARY;
    }

    private static Color pressedFace(Kind kind) {
        return kind == Kind.PRIMARY ? Palette.ACCENT_PRESSED : Palette.SURFACE_TONAL_PRESSED;
    }

    private static Color foot(Kind kind) {
        return kind == Kind.PRIMARY ? Palette.ACCENT_LIP : Palette.SURFACE_LIP;
    }

    private static ButtonStyle style(Styles styles, Kind kind) {
        ButtonStyle style = new ButtonStyle();
        if (!hasFace(kind)) {
            // No fill; pressed, they show a tonal one (DESIGN §3, rule 7).
            style.down = styles.drawables.rounded(Radius.R8, Palette.SURFACE_TONAL);
            return style;
        }
        style.up = Lip.standing(styles.drawables, kind == Kind.PRIMARY ? Palette.ACCENT : Palette.SURFACE_TONAL,
                foot(kind));
        style.down = Lip.pressed(styles.drawables, pressedFace(kind));
        style.disabled = Lip.alone(styles.drawables, Palette.SURFACE_TONAL);
        style.unpressedOffsetY = LABEL_OFF;
        // libGDX checks and unchecks a button as it's tapped, which means nothing here.
        style.checkedOffsetY = LABEL_OFF;
        return style;
    }
}
