package io.github.rameshkumark24.bazaarboss.core.ui.style;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TransformDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.art.Canvas;
import io.github.rameshkumark24.bazaarboss.core.art.CanvasTextureData;
import io.github.rameshkumark24.bazaarboss.core.art.MarigoldArt;
import io.github.rameshkumark24.bazaarboss.core.art.Shape;
import io.github.rameshkumark24.bazaarboss.core.art.Shapes;
import io.github.rameshkumark24.bazaarboss.core.art.TagArt;
import java.util.HashMap;
import java.util.Map;

/**
 * The UI's shapes, drawn in code at this screen's density, one texture pixel per screen pixel (DESIGN §2.4;
 * TRD TD-19): the rounded fills of each radius, the one shadow, the slider's thumb and the patience marks.
 * Each texture is white, tinted to its role when drawn. Made again when the density changes (LC-2), and each
 * draws itself again after a lost GL context (K15, LC-5).
 */
public final class Drawables implements Disposable {

    /** The patience mark: 10 dp, radius 4; an empty one is a 1.5 dp outline (DESIGN §2.7, component 7). */
    public static final float MARK = 10;
    static final float MARK_OUTLINE = 1.5f;
    /** The slider's thumb, and its size while dragged (DESIGN §2.7, component 3). */
    public static final float THUMB = 24;
    public static final float THUMB_DRAGGING = 28;
    /** A marigold beside a deal's words, its outline's line, and a falling petal (DESIGN §2.7, components 16 and 17). */
    public static final float FLOWER = 32;
    static final float FLOWER_OUTLINE = 1.5f;
    public static final float PETAL = 10;
    /** The tail of the paper a customer's words are on, and how far in from its left its tip is (component 6). */
    public static final float TAIL_WIDTH = 16;
    public static final float TAIL_HEIGHT = 8;
    public static final float TAIL_TIP = 5;
    /** The shadows' texture density: blurred 12 dp, they hold no detail finer than two dp. */
    public static final float SHADOW_PIXELS_PER_DP = 0.5f;

    private final float density;
    private final Array<Texture> textures = new Array<>();
    private final Map<String, Drawable> tinted = new HashMap<>();
    private final Map<String, TagTextures> tags = new HashMap<>();
    private final NinePatch round4;
    private final NinePatch round8;
    private final NinePatch round24;
    private final NinePatch border8;
    private final NinePatch top24;
    private final NinePatch shadow24;
    private final NinePatch shadowTop24;
    private final float shadowExtent;
    private final TextureRegion pixel;
    private final TextureRegion thumb;
    private final TextureRegion thumbDragging;
    private final TextureRegion markFilled;
    private final TextureRegion markEmpty;
    /** Made when the first deal needs them: a launch waits for nothing it doesn't show. */
    private TextureRegion flower;
    private TextureRegion flowerOutline;
    private TextureRegion petal;
    private TextureRegion tail;

    /** @param density screen pixels per dp */
    public Drawables(float density) {
        this.density = density;
        round4 = roundPatch(Radius.R4, true);
        round8 = roundPatch(Radius.R8, true);
        round24 = roundPatch(Radius.R24, true);
        top24 = roundPatch(Radius.R24, false);
        border8 = borderPatch(Radius.R8);
        shadowExtent = (float) Math.ceil(3 * sigma() * SHADOW_PIXELS_PER_DP) / SHADOW_PIXELS_PER_DP;
        shadow24 = shadowPatch(Radius.R24, true);
        shadowTop24 = shadowPatch(Radius.R24, false);
        pixel = solidPixel();
        thumb = circle(THUMB);
        thumbDragging = circle(THUMB_DRAGGING);
        float markPixels = Math.round(MARK * density);
        float r = Radius.R4 * density;
        markFilled = region(() -> new Canvas((int) markPixels, (int) markPixels)
                .fillWhite(Shapes.roundRect(0, 0, markPixels, markPixels, r), 1));
        float inset = MARK_OUTLINE * density;
        Shape outline = Shapes.minus(Shapes.roundRect(0, 0, markPixels, markPixels, r),
                Shapes.roundRect(inset, inset, markPixels - inset, markPixels - inset, r - inset));
        markEmpty = region(() -> new Canvas((int) markPixels, (int) markPixels).fillWhite(outline, 1));
    }

    /** A fill with this corner radius, in this colour. */
    public Drawable rounded(float radius, Color color) {
        return tint("rounded" + radius, patchFor(radius), color);
    }

    /** The selected item's border (DESIGN §2.4, §2.7, 11): 1 dp inside a radius-8 shape's edge, nothing within. */
    public Drawable border(Color color) {
        return tint("border", border8, color);
    }

    /** The bottom panel's fill: radius 24 on its top corners only, the exposed ones (component 8). */
    public Drawable panel(Color color) {
        return tint("panel", top24, color);
    }

    /**
     * shadow-raised, for a radius-24 shape, or the bottom panel's when {@code panel}. Draw it over the shape's
     * bounds grown by {@link #shadowExtent()} on every side and moved down by {@link Surfaces#SHADOW_Y}.
     */
    public TransformDrawable shadow(boolean panel) {
        Color shadow = new Color(Palette.SHADOW);
        shadow.a = Surfaces.SHADOW_ALPHA;
        return (TransformDrawable) tint(panel ? "shadowPanel" : "shadow", panel ? shadowTop24 : shadow24, shadow);
    }

    /** How far the shadow reaches past its shape, in dp. */
    public float shadowExtent() {
        return shadowExtent;
    }

    /** The height of the shadow's top and bottom corners together, in dp: drawn lower than this, they overlap. */
    public float shadowCorners() {
        return shadow24.getTotalHeight();
    }

    /** A plain rectangle: the scrim, a track, a divider. */
    public Drawable solid(Color color) {
        return tint("solid", pixel, color);
    }

    public Drawable thumb(boolean dragging, Color color) {
        return tint(dragging ? "thumbDragging" : "thumb", dragging ? thumbDragging : thumb, color);
    }

    public Drawable mark(boolean filled, Color color) {
        return tint(filled ? "markFilled" : "markEmpty", filled ? markFilled : markEmpty, color);
    }

    /** A marigold in its own colours, or, not earned, its outline in white to be tinted (F23; Phase 30e). */
    public TextureRegion flower(boolean earned) {
        int pixels = Math.round(FLOWER * density);
        if (earned && flower == null) {
            flower = region(() -> MarigoldArt.flower(pixels));
        } else if (!earned && flowerOutline == null) {
            flowerOutline = region(() -> MarigoldArt.outline(pixels, FLOWER_OUTLINE * density));
        }
        return earned ? flower : flowerOutline;
    }

    /** One petal, in white to be tinted. */
    public TextureRegion petal() {
        if (petal == null) {
            int pixels = Math.round(PETAL * density);
            petal = region(() -> MarigoldArt.petal(pixels));
        }
        return petal;
    }

    /** A speech paper's tail, its tip up (DESIGN §2.7, component 6; Phase 30h). */
    public Drawable tail(Color color) {
        if (tail == null) {
            int width = Math.round(TAIL_WIDTH * density);
            int height = Math.round(TAIL_HEIGHT * density);
            float tip = TAIL_TIP * density;
            tail = region(() -> new Canvas(width, height)
                    .fillWhite(Shapes.polygon(0, height, tip, 0, width, height), 1));
        }
        return tint("tail", tail, color);
    }

    /** Screen pixels per dp, which every texture here was drawn for. */
    public float density() {
        return density;
    }

    /** A price tag's two textures: its paper at the screen's density, and its shadow at the shadows'. */
    public static final class TagTextures {
        public final TextureRegion paper;
        public final TextureRegion shadow;

        TagTextures(TextureRegion paper, TextureRegion shadow) {
            this.paper = paper;
            this.shadow = shadow;
        }
    }

    /** A tag's textures, {@code width} × {@code height} dp: one pair per size, so a rebuilt screen reuses them. */
    public TagTextures tag(float width, float height) {
        String key = width + "x" + height;
        TagTextures tag = tags.get(key);
        if (tag == null) {
            tag = new TagTextures(region(() -> TagArt.paper(width, height, density)),
                    region(() -> TagArt.shadow(width, height, SHADOW_PIXELS_PER_DP, sigma())));
            tags.put(key, tag);
        }
        return tag;
    }

    @Override
    public void dispose() {
        for (Texture texture : textures) {
            texture.dispose();
        }
        textures.clear();
        tinted.clear();
        tags.clear();
    }

    /** The Gaussian's sigma for shadow-raised's 24 dp blur, as CSS reads a blur radius. */
    public static float sigma() {
        return Surfaces.SHADOW_BLUR / 2;
    }

    private NinePatch patchFor(float radius) {
        if (radius == Radius.R4) {
            return round4;
        }
        if (radius == Radius.R8) {
            return round8;
        }
        if (radius == Radius.R24) {
            return round24;
        }
        throw new IllegalArgumentException(radius + " dp isn't on the radius scale (4, 8, 24)");
    }

    /** A rounded fill: corners of the radius, a one-pixel middle that stretches. */
    private NinePatch roundPatch(float radius, boolean bottomRounded) {
        int corner = (int) Math.ceil(radius * density);
        int size = 2 * corner + 1;
        float r = radius * density;
        float bottom = bottomRounded ? r : 0;
        return patch(region(() -> new Canvas(size, size)
                .fillWhite(Shapes.roundRect(0, 0, size, size, r, r, bottom, bottom), 1)), corner);
    }

    /** A one-dp outline of a rounded shape, its middle empty: corners of the radius, edges that stretch. */
    private NinePatch borderPatch(float radius) {
        int corner = (int) Math.ceil(radius * density);
        int size = 2 * corner + 1;
        float r = radius * density;
        return patch(region(() -> new Canvas(size, size).fillWhite(Shapes.minus(
                Shapes.roundRect(0, 0, size, size, r),
                Shapes.roundRect(density, density, size - density, size - density, r - density)), 1)), corner);
    }

    /**
     * The shape blurred: a margin of three sigmas outside it, and corners deep enough that the middle row and
     * column sit where the blur is the same all along an edge, so stretching them is exact. Drawn at half a pixel
     * per dp and stretched by the GPU: a 24 dp blur has nothing finer to lose, and drawing it at full density
     * kept the first frame waiting for seconds (Phase 6, measured on the emulator).
     */
    private NinePatch shadowPatch(float radius, boolean bottomRounded) {
        float scale = SHADOW_PIXELS_PER_DP;
        float s = sigma() * scale;
        int margin = (int) Math.ceil(3 * s);
        int inner = (int) Math.ceil(radius * scale + 3 * s);
        int box = 2 * inner + 1;
        int size = 2 * margin + box;
        float r = radius * scale;
        float bottom = bottomRounded ? r : 0;
        TextureRegion blurred = region(() -> new Canvas(size, size)
                .fillWhite(Shapes.roundRect(margin, margin, margin + box, margin + box, r, r, bottom, bottom), 1)
                .blurAlpha(s, Color.WHITE));
        NinePatch patch = new NinePatch(blurred, margin + inner, margin + inner, margin + inner, margin + inner);
        patch.scale(1 / scale, 1 / scale);
        return patch;
    }

    private TextureRegion circle(float diameter) {
        int size = (int) Math.ceil(diameter * density) + 2;
        float centre = size / 2f;
        float radius = diameter * density / 2;
        return region(() -> new Canvas(size, size).fillWhite(Shapes.circle(centre, centre, radius), 1));
    }

    /** A 3 × 3 white texture whose middle pixel is used, so filtering never reaches an edge. */
    private TextureRegion solidPixel() {
        TextureRegion all = region(() -> new Canvas(3, 3).fillWhite(Shapes.roundRect(0, 0, 3, 3, 0), 1));
        return new TextureRegion(all.getTexture(), 1, 1, 1, 1);
    }

    private NinePatch patch(TextureRegion region, int edge) {
        NinePatch patch = new NinePatch(region, edge, edge, edge, edge);
        patch.scale(1 / density, 1 / density);
        return patch;
    }

    /**
     * A texture drawn from this recipe, which libGDX draws again after a lost GL context (K15, LC-5): the recipe
     * must hold its own inputs, as these lambdas do, and never a canvas.
     */
    private TextureRegion region(CanvasTextureData.Recipe recipe) {
        Texture texture = new Texture(CanvasTextureData.of(recipe));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        textures.add(texture);
        return new TextureRegion(texture);
    }

    private Drawable tint(String name, NinePatch patch, Color color) {
        String key = name + "/" + color;
        Drawable drawable = tinted.get(key);
        if (drawable == null) {
            drawable = new NinePatchDrawable(patch).tint(color);
            tinted.put(key, drawable);
        }
        return drawable;
    }

    private Drawable tint(String name, TextureRegion region, Color color) {
        String key = name + "/" + color;
        Drawable drawable = tinted.get(key);
        if (drawable == null) {
            drawable = new TextureRegionDrawable(region).tint(color);
            // Its size in dp, so a texture pixel lands on one screen pixel when drawn at its own size.
            drawable.setMinWidth(region.getRegionWidth() / density);
            drawable.setMinHeight(region.getRegionHeight() / density);
            tinted.put(key, drawable);
        }
        return drawable;
    }
}
