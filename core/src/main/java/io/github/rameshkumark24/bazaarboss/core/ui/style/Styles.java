package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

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
    /** What moves, and how long a fade takes: Android's "Remove animations" decides (DV-8). */
    public final Motion motion;
    /** What the player has been shown already, so an effect says "this is new" once (F23; Phase 30e). */
    public final Seen seen = new Seen();
    public final Drawables drawables;
    /** The customer's faces, drawn off the frame when they arrive (TRD §4.10). */
    public final FaceTextures faces;
    /** Items' drawings, drawn off the frame the first time a screen asks (Phase 15). */
    public final ItemTextures items;
    /** Deepu the genie's drawings, or null while it's turned off: then no screen shows it (F22; Phase 30d). */
    public final GenieTextures genie;
    /** The two rivals' faces at the auction, each their own, as the customer's are (Phase 17). */
    public final List<FaceTextures> rivalFaces;

    /** The fonts are the game's: they don't depend on the density, and outlive these styles. */
    public Styles(Fonts fonts, float density, TextSize textSize, Motion motion) {
        this(fonts, density, textSize, motion, null);
    }

    /** @param geniePost how the genie's drawings come back to the render thread; null while it's turned off */
    public Styles(Fonts fonts, float density, TextSize textSize, Motion motion, Consumer<Runnable> geniePost) {
        this.fonts = fonts;
        this.density = density;
        this.textSize = textSize;
        this.motion = motion;
        this.drawables = new Drawables(density);
        this.faces = new FaceTextures(density);
        this.items = new ItemTextures(density);
        this.genie = geniePost == null ? null : new GenieTextures(items, geniePost);
        this.rivalFaces = Collections.unmodifiableList(Arrays.asList(new FaceTextures(density),
                new FaceTextures(density)));
    }

    @Override
    public void dispose() {
        drawables.dispose();
        faces.dispose();
        items.dispose();
        for (FaceTextures rival : rivalFaces) {
            rival.dispose();
        }
    }
}
