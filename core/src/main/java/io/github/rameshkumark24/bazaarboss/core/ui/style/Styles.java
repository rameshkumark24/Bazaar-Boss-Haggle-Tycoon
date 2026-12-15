package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;

/**
 * What every component draws with: the fonts, the screen's density, the text size step, the shapes, the
 * customer's faces and the items' drawings (TRD TD-19: styles built in code). Made at start and again when the density or font scale changes (LC-2); the
 * screens are then rebuilt from the game's views, which hold everything that matters.
 */
public final class Styles implements Disposable {

    public final Fonts fonts;
    /** Screen pixels per dp. */
    public final float density;
    public final TextSize textSize;
    public final Drawables drawables;
    /** The customer's faces, drawn off the frame when they arrive (TRD §4.10). */
    public final FaceTextures faces;
    /** Items' drawings, drawn off the frame the first time a screen asks (Phase 15). */
    public final ItemTextures items;

    /** The fonts are the game's: they don't depend on the density, and outlive these styles. */
    public Styles(Fonts fonts, float density, TextSize textSize) {
        this.fonts = fonts;
        this.density = density;
        this.textSize = textSize;
        this.drawables = new Drawables(density);
        this.faces = new FaceTextures(density);
        this.items = new ItemTextures(density);
    }

    @Override
    public void dispose() {
        drawables.dispose();
        faces.dispose();
        items.dispose();
    }
}
