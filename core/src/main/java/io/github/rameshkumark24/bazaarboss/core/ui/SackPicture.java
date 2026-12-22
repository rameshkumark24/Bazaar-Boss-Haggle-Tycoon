package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import io.github.rameshkumark24.bazaarboss.core.art.SackArt;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;

/**
 * The gunny bag (DESIGN §4; Phase 18): full, half empty, or empty, by what's left in it. The one that shows is asked
 * for first, and the others straight after it, so the bag never blinks as it empties.
 */
public final class SackPicture extends Stack {

    private static final String[] KITS = {SackArt.FULL, SackArt.HALF, SackArt.EMPTY};

    private final ItemPicture[] bags = new ItemPicture[KITS.length];
    private ItemPicture shown;

    public SackPicture(Styles styles, PlatformServices platform) {
        setTouchable(Touchable.disabled);
        for (int i = 0; i < KITS.length; i++) {
            bags[i] = new ItemPicture(styles, platform, ItemPicture.SACK);
            add(bags[i]);
        }
    }

    /** The bag with this many of the lot's items still in it. */
    public SackPicture show(int left, int lotSize) {
        String now = SackArt.kit(left, lotSize);
        for (int i = 0; i < KITS.length; i++) {
            boolean current = KITS[i].equals(now);
            bags[i].setVisible(current);
            if (current) {
                shown = bags[i].show(KITS[i]);
            }
        }
        for (int i = 0; i < KITS.length; i++) {
            bags[i].show(KITS[i]);
        }
        return this;
    }

    /** Whether the bag shows yet: false while the art worker is still drawing it. */
    public boolean isDrawn() {
        return shown != null && shown.isDrawn();
    }
}
