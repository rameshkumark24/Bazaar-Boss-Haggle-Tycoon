package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.graphics.Color;

/**
 * The shade a painted letter stands on, as on a shop's hand-painted board (DESIGN §2.2; Phase 30g): down and to the
 * right of it, in the darker partner of its own colour. Every pair is in {@code docs/design/palette.py}, so a letter
 * always reads apart from its shade.
 */
public final class Shade {

    /** How far it reaches each way, as a share of the letters' size. */
    public static final float REACH = 0.045f;
    /** It's drawn again at every step this long or shorter, in screen pixels, so its slanted edges are smooth. */
    public static final float STEP = 1.6f;

    private Shade() {
    }

    /** The shade of letters in this colour, or null: a disabled amount has none. */
    public static Color under(Color letters) {
        if (letters.equals(Palette.TEXT)) {
            return Palette.SIGN_SHADE;
        }
        if (letters.equals(Palette.PROFIT)) {
            return Palette.PROFIT_TRACK;
        }
        if (letters.equals(Palette.LOSS)) {
            return Palette.LOSS_TRACK;
        }
        if (letters.equals(Palette.SCENE_INK)) {
            return Palette.SCENE_AWNING;
        }
        return letters.equals(Palette.MARIGOLD_LIGHT) ? Palette.MARIGOLD_DEEP : null;
    }
}
