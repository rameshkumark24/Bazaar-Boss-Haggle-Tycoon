package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;

/**
 * What every component draws with: the faces, the screen's density, the text size step and the shapes (TRD
 * TD-19: styles built in code). Made at start and again when the density or font scale changes (LC-2); the
 * screens are then rebuilt from the game's views, which hold everything that matters.
 */
public final class Styles implements Disposable {

    public final Fonts fonts;
    /** Screen pixels per dp. */
    public final float density;
    public final TextSize textSize;
    public final Drawables drawables;

    /** The fonts are the game's: they don't depend on the density, and outlive these styles. */
    public Styles(Fonts fonts, float density, TextSize textSize) {
        this.fonts = fonts;
        this.density = density;
        this.textSize = textSize;
        this.drawables = new Drawables(density);
    }

    @Override
    public void dispose() {
        drawables.dispose();
    }
}
