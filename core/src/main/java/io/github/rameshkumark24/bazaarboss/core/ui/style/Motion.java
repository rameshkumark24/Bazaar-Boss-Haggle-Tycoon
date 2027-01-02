package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.math.Interpolation;

/**
 * DESIGN §4's motion, in seconds. Many-times-a-day changes are there at once or within 150 ms; cards and banners take
 * 200–300 ms, in with ease-out and out faster with ease-in-out, from 0.95 scale and transparent. Only position,
 * scale, rotation and opacity ever animate, nothing blocks the next tap, and everything is still within 3 s.
 *
 * <p>One of these, in the {@link Styles}, says what's left of it with Android's "Remove animations" on (DV-8): every
 * fade in 100 ms, and nothing moves or grows. It asks each time, so the setting counts from the next motion on.
 */
public final class Motion {

    /** Android's animator duration scale: 0 is "Remove animations". */
    public interface AnimatorScale {
        float now();
    }

    /** The pressed state's scale, shown on touch-down (within 100 ms). */
    public static final float PRESSED_SCALE = 0.97f;
    /** A busy button's label becomes "Saving…" once a commit has taken this long. */
    public static final float BUSY_LABEL_AFTER = 0.4f;

    /** A modal card enters in this time, from {@link #ENTER_SCALE} and transparent. */
    public static final float CARD_IN = 0.25f;
    /** And leaves faster. */
    public static final float CARD_OUT = 0.15f;
    /** A screen that comes on top enters as a card does, in this time; the one it replaces fades in CARD_OUT. */
    public static final float SCREEN_IN = 0.22f;
    public static final float ENTER_SCALE = 0.95f;

    /** The face's expression changes as a crossfade. */
    public static final float FACE_CROSSFADE = 0.15f;
    /** Every fade, with "Remove animations" on: shortened, never gone (DESIGN §4; DV-8). */
    public static final float FADE_REDUCED = 0.1f;

    /** An info banner leaves on its own after this; an error banner stays until the problem is fixed. */
    public static final float INFO_BANNER = 4f;

    /** The one motion moment (DESIGN §4; Phase 18): an item falls out of the bag in this time... */
    public static final float REVEAL_ITEM = 0.28f;
    /** ...from this many dp above its place, from {@link #ENTER_SCALE} and transparent... */
    public static final float REVEAL_FALL = 24;
    /** ...then the bag waits this long before the next. */
    public static final float REVEAL_PAUSE = 0.12f;
    /** After the last item, how long it's looked at before Sort opens by itself. */
    public static final float REVEAL_LAST = 0.8f;
    /** The bag waits for its own drawing, and each item's, but never longer than this. A tap never waits. */
    public static final float REVEAL_ART_WAIT = 2f;
    /** Sort takes no tap for this long after it opens: the Reveal's last fast tap lands on nothing (IN-5). */
    public static final float SORT_DEAF = 0.4f;
    /** Delete my game rests, greyed, for this long after its card comes: a double tap deletes nothing (F17). */
    public static final float DELETE_RESTS = 1f;

    /** Deepu, the genie, moves for this long after it says something new, then rests (DESIGN §4; Phase 30d; DV-5)... */
    public static final float GENIE_STIR = 2.4f;
    /** ...settling over the last of it... */
    public static final float GENIE_SETTLE = 0.5f;
    /** ...one bob in this time, this many dp up and down, its smoke a step further in this. */
    public static final float GENIE_BOB_EVERY = 1.2f;
    public static final float GENIE_BOB = 3;
    public static final float GENIE_SWAY_STEP = 0.1f;

    /** Game feel (PRD F23; DESIGN §4; Phase 30e). An amount counts to its new value in this time, once. */
    public static final float COUNT = 0.6f;
    /** A goal's fill slides to its new length in this. */
    public static final float BAR = 0.6f;
    /** A price tag whose price moved swings this many degrees each way, a swing in this time, dying away over this. */
    public static final float SWING = 7;
    public static final float SWING_EVERY = 0.45f;
    public static final float SWING_FOR = 0.9f;
    /** The change lifts off the tag this many dp in this time. */
    public static final float LIFT = 10;
    public static final float LIFT_FOR = 1.1f;
    /** A face swells by this share as the mood lifts; as it drops, it shakes this many degrees each way. */
    public static final float FACE_SWELL = 0.1f;
    public static final float FACE_SWELL_FOR = 0.3f;
    public static final float FACE_SHAKE = 4;
    public static final float FACE_SHAKE_FOR = 0.45f;
    /** A mark of patience just lost swells and fades in this. */
    public static final float MARK_GOES = 0.35f;
    /** What a character says next fades in. */
    public static final float SPEECH_IN = 0.15f;
    /** The marigolds open this long after their card comes, then one after another, each in this time. */
    public static final float FLOWER_FIRST = 0.2f;
    public static final float FLOWER_EVERY = 0.18f;
    public static final float FLOWER_OPENS = 0.35f;
    /** Every petal has fallen by then. */
    public static final float PETALS = 2.8f;
    /** One of several things arriving rises this many dp into its place in this time; the next comes this much later. */
    public static final float ARRIVE = 0.22f;
    public static final float ARRIVE_RISE = 12;
    public static final float PARTS_APART = 0.06f;
    public static final float CALLERS_APART = 0.07f;
    /** The light behind the screens fades to the next hour's (Phase 30h). */
    public static final float LIGHT = 0.6f;
    /** The awning's breeze as the stall opens: this many dp, a wave in this time, gone after this. */
    public static final float BREEZE = 3;
    public static final float BREEZE_WAVE = 0.6f;
    public static final float BREEZE_FOR = 1.2f;

    public static final Interpolation IN = Interpolation.pow2Out;
    public static final Interpolation OUT = Interpolation.smooth;

    private final AnimatorScale scale;

    public Motion(AnimatorScale scale) {
        this.scale = scale;
    }

    /** Whether things may move and grow: not with "Remove animations" on. */
    public boolean moves() {
        return scale.now() > 0;
    }

    /** How long a fade of this length takes now: 100 ms with "Remove animations" on, never gone. */
    public float fade(float seconds) {
        return moves() ? seconds : FADE_REDUCED;
    }

    /** The scale that what enters grows from, and what leaves shrinks to. */
    public float enterScale() {
        return moves() ? ENTER_SCALE : 1;
    }

    /** A pressed button's scale; its pressed colour shows either way. */
    public float pressedScale() {
        return moves() ? PRESSED_SCALE : 1;
    }
}
