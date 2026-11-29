package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFontCache;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * The game's only way to draw text (TRD TD-36, TD-37), in a stage whose units are dp. It sets the distance
 * field's edge smoothing from its own size on screen: the spread × screen pixels per atlas pixel, which is the
 * font scale × screen pixels per dp. A stock Label resets the font's scale before drawing, so libGDX's own
 * smoothing never sees the stage's units. Glyphs keep their fractional positions: rounding them to whole dp
 * spaces tabular digits unevenly.
 */
public final class DfLabel extends Widget {

    private final Fonts fonts;
    private final float density;
    private final GlyphLayout layout = new GlyphLayout();
    private final Color color = new Color();
    private final Color tint = new Color();
    private BitmapFontCache cache;
    private Type type;
    private CharSequence text;
    private int align = Align.left;
    private boolean wrap;
    private float fontScale;
    private float lineHeight;
    private float capHeight;
    private float laidOutWidth = -1;

    /** @param density screen pixels per dp */
    public DfLabel(Fonts fonts, float density, CharSequence text, Type type, TextSize textSize, Color color) {
        this.fonts = fonts;
        this.density = density;
        this.text = text;
        this.color.set(color);
        setStyle(type, textSize);
    }

    public void setText(CharSequence text) {
        this.text = text;
        relayout();
    }

    public void setStyle(Type type, TextSize textSize) {
        this.type = type;
        this.cache = new BitmapFontCache(fonts.font(type.face), false);
        float step = type.scalesWithTextSize() ? textSize.multiplier : 1f;
        this.fontScale = type.sizeDp * step / fonts.base(type.face);
        this.lineHeight = type.lineHeightDp * step;
        relayout();
    }

    public void setTextColor(Color color) {
        this.color.set(color);
    }

    /** Wraps the text to the label's width, aligned as given (scene2d's {@link Align}). */
    public void setWrap(boolean wrap, int align) {
        this.wrap = wrap;
        this.align = align;
        relayout();
    }

    @Override
    public float getPrefWidth() {
        if (wrap) {
            return 0;
        }
        measure(0);
        return layout.width;
    }

    @Override
    public float getPrefHeight() {
        measure(wrap ? getWidth() : 0);
        return Math.max(1, lines()) * lineHeight;
    }

    @Override
    public void layout() {
        measure(wrap ? getWidth() : 0);
        useOwnScale();
        cache.setText(layout, 0, 0);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        validate();
        ShaderProgram previous = batch.getShader();
        ShaderProgram shader = fonts.shader();
        batch.setShader(shader);
        shader.setUniformf("u_smoothing", fonts.spread(type.face) * fontScale * density);
        Color own = getColor();
        tint.set(color).mul(own.r, own.g, own.b, own.a * parentAlpha);
        cache.tint(tint);
        float top = getY() + getHeight() - (lineHeight - capHeight) / 2f;
        cache.setPosition(getX(), top);
        cache.draw(batch);
        batch.setShader(previous);
    }

    /** Lays the text out at this label's scale. */
    private void measure(float width) {
        if (width == laidOutWidth) {
            return;
        }
        BitmapFont font = useOwnScale();
        capHeight = font.getData().capHeight;
        layout.setText(font, text, color, width, align, wrap);
        laidOutWidth = width;
    }

    /**
     * Sets the face's shared font to this label's scale. Every label of a face shares one font, so the scale
     * is set again before each use: the layout's advances and the cache's glyph quads both read it, and
     * another label may have changed it in between.
     */
    private BitmapFont useOwnScale() {
        BitmapFont font = fonts.font(type.face);
        font.getData().setScale(fontScale);
        font.getData().setLineHeight(lineHeight / fontScale);
        return font;
    }

    /** The lines laid out: each run sits a whole line height below the first. */
    private int lines() {
        float lowest = 0;
        for (GlyphLayout.GlyphRun run : layout.runs) {
            lowest = Math.min(lowest, run.y);
        }
        return Math.round(-lowest / lineHeight) + 1;
    }

    private void relayout() {
        laidOutWidth = -1;
        invalidateHierarchy();
    }
}
