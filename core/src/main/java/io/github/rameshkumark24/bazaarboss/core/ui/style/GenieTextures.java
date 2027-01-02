package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.function.Consumer;

/**
 * Deepu's drawings (DESIGN §2.7, component 15; PRD F22; Phase 30d), kept with the items' in {@link ItemTextures}: drawn
 * off the frame once every face and item asked for is, once each, and disposed with the styles. {@link Styles} has one
 * only while the genie is on, so a screen that finds none draws none.
 */
public final class GenieTextures {

    private final ItemTextures drawings;
    private final Consumer<Runnable> post;

    GenieTextures(ItemTextures drawings, Consumer<Runnable> post) {
        this.drawings = drawings;
        this.post = post;
    }

    /** This drawing of it, at {@code size} dp: at once if it's drawn, otherwise null, and {@code ready} has it later. */
    public TextureRegion drawing(String kit, float size, ItemTextures.Ready ready) {
        return drawings.whenIdle(kit, size, post, ready);
    }
}
