package io.github.rameshkumark24.bazaarboss.devtools;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.art.CanvasTextureData;
import io.github.rameshkumark24.bazaarboss.core.art.FaceKit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Faces for the dev screens: any look in any mood, drawn on the render thread when first asked for, and freed
 * with the screen. Never the styles' {@code FaceTextures}, which hold the customer the haggle screen shows, and
 * would drop them for the lab's. Each redraws itself after a lost context, as the game's do (K15).
 */
final class DevFaces implements Disposable {

    private final float density;
    private final Map<String, TextureRegion> drawn = new HashMap<>();
    private final List<Texture> textures = new ArrayList<>();

    DevFaces(float density) {
        this.density = density;
    }

    /** This look's face in this mood, {@code size} dp square. */
    TextureRegion face(long seed, boolean woman, FaceKit.Mood mood, float size) {
        String key = seed + "/" + woman + "/" + mood + "/" + size;
        TextureRegion region = drawn.get(key);
        if (region == null) {
            FaceKit.Look look = FaceKit.Look.of(seed, woman);
            int pixels = Math.round(size * density);
            Texture texture = new Texture(CanvasTextureData.of(() -> FaceKit.draw(look, mood, pixels)));
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            textures.add(texture);
            region = new TextureRegion(texture);
            drawn.put(key, region);
        }
        return region;
    }

    @Override
    public void dispose() {
        for (Texture texture : textures) {
            texture.dispose();
        }
        textures.clear();
        drawn.clear();
    }
}
