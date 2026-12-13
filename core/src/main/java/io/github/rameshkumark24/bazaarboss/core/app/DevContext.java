package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;

/**
 * What the dev menu may do to the running game (LLD §1): show itself, switch the voice (F13), and read the
 * content pack, which the haggle lab plays with, and the render time.
 */
public interface DevContext {

    Styles styles();

    /** The content the game is playing. */
    ContentPack pack();

    /** The render's own time on the CPU over the last frames drawn. */
    FrameTimes frameTimes();

    /** The bars and cutout, in screen pixels, to keep clear of (DV-3). */
    Insets safeInsets();

    /** Shows this over the game, above everything; back closes it. Over the whole screen, the game hides. */
    void show(Actor overlay, boolean wholeScreen);

    /** Closes what {@link #show} showed. */
    void close();

    Voice voice();

    /** Characters speak in this voice from now on, and the screen is drawn again in it. */
    void useVoice(Voice voice);
}
