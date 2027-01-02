package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.graphics.Color;

/**
 * The shade a painted letter stands on, as on a shop's hand-painted board (DESIGN §2.2; Phase 30g): down and to the
 * right of it, in the darker partner of its own colour. Since Phase 30k only the game's name is painted. Every pair is in
 * {@code docs/design/palette.py}, so a letter always reads apart from its shade.
 */
public final class Shade {

    /** How far it reaches each way, as a share of the letters' size. */
    public static final float REACH = 0.045f;
    /** It's drawn again at every step this long or shorter, in screen pixels, so its slanted edges are smooth. */
    public static final float STEP = 1.6f;

    private Shade() {
    }

    /** The shade of letters in this colour, or null: any other colour has none. */
    public static Color under(Color letters) {
        if (letters.equals(Palette.TEXT)) {
            return Palette.SIGN_SHADE;
        }
        return letters.equals(Palette.MARIGOLD_LIGHT) ? Palette.MARIGOLD_DEEP : null;
    }
}
