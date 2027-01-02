package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFontCache;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Shade;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * The game's only way to draw text (TRD TD-36, TD-37), in a stage whose units are dp. It sets the distance
 * field's edge smoothing from its own size on screen: the spread × screen pixels per atlas pixel, which is the
 * font scale × screen pixels per dp. A stock Label resets the font's scale before drawing, so libGDX's own
 * smoothing never sees the stage's units. Glyphs keep their fractional positions: rounding them to whole dp
 * spaces tabular digits unevenly. Display gets DESIGN's −1% tracking after layout.
 *
 * <p>Titles and amounts are painted (Phase 30g): the same glyphs first in their shade, stepped down and to the right of
 * where they stand ({@link Shade}), then in their colour. An amount's figures come from the face's second set, each in a
 * cell of one width, so none moves as it counts.
 */
public final class DfLabel extends Widget {

    /** The face's figures in cells, from this one on for a 0: the baker puts them there ({@code FontBaker.FIGURES}). */
    private static final char FIGURES = '\uF130';

    private final Fonts fonts;
    private final float density;
    private final GlyphLayout layout = new GlyphLayout();
    /** For {@link #widestWord()} and {@link #oneLineWidth()}: the label's own layout stays as drawn. */
    private final GlyphLayout word = new GlyphLayout();
    private final Color color = new Color();
    private final Color tint = new Color();
    private BitmapFontCache cache;
    private Type type;
    private CharSequence text;
    /** The text as it's laid out: an amount's figures are the ones in cells. */
    private CharSequence laid;
    /** What its letters stand on, or null. */
    private Color shade;
    private int align = Align.left;
    private boolean wrap;
    private float fontScale;
    private float lineHeight;
    private float capHeight;
    private float tracking;
    private float laidOutWidth = -1;
    private TextSize textSize;
    /** What of its style's size it's drawn at: 1 but on a sign narrower than its letters need. */
    private float share = 1;
    /** The line it shows, when it's one the voices say: a long press reports it (F19 AC4). */
    private String lineId;

    /** @param density screen pixels per dp */
    public DfLabel(Fonts fonts, float density, CharSequence text, Type type, TextSize textSize, Color color) {
        this.fonts = fonts;
        this.density = density;
        this.text = text;
        this.color.set(color);
        setStyle(type, textSize);
    }

    /** A label at the styles' density and text size. */
    public DfLabel(Styles styles, CharSequence text, Type type, Color color) {
        this(styles.fonts, styles.density, text, type, styles.textSize, color);
    }

    public CharSequence getText() {
        return text;
    }

    public Type getType() {
        return type;
    }

    /**
     * What it shows is this line, one that has all three voices: a long press on it reports it, words and ID (F19 AC4;
     * Phase 25). Set with the words, so it's never the ID of a line that has gone.
     */
    public DfLabel voiced(String lineId) {
        this.lineId = lineId;
        return this;
    }

    /** The voiced line it shows, or null: the interface's own words, which only English has. */
    public String lineId() {
        return lineId;
    }

    public void setText(CharSequence text) {
        this.text = text;
        this.laid = inCells(text, type);
        relayout();
    }

    private static CharSequence inCells(CharSequence text, Type type) {
        if (!type.figuresInCells) {
            return text;
        }
        StringBuilder cells = new StringBuilder(text);
        for (int i = 0; i < cells.length(); i++) {
            char c = cells.charAt(i);
            if (c >= '0' && c <= '9') {
                cells.setCharAt(i, (char) (FIGURES + c - '0'));
            }
        }
        return cells;
    }

    public void setStyle(Type type, TextSize textSize) {
        this.type = type;
        this.textSize = textSize;
        this.cache = new BitmapFontCache(fonts.font(type.face), false);
        float step = (type.scalesWithTextSize() ? textSize.multiplier : 1f) * share;
        this.fontScale = type.sizeDp * step / fonts.base(type.face);
        this.lineHeight = type.lineHeightDp * step;
        this.tracking = type.tracking * type.sizeDp * step;
        this.shade = type.painted ? Shade.under(color) : null;
        this.laid = inCells(text, type);
        relayout();
    }

    /** The same style smaller, by this share of its size. Its edges stay sharp, as a scaled group's wouldn't (TD-37). */
    public void setShare(float share) {
        this.share = share;
        setStyle(type, textSize);
    }

    /** Another type at the same text size. */
    public void setType(Type type) {
        if (type != this.type) {
            setStyle(type, textSize);
        }
    }

    public void setTextColor(Color color) {
        this.color.set(color);
        this.shade = type.painted ? Shade.under(color) : null;
    }

    /** The colour its words are in: for tests. */
    public Color textColor() {
        return color;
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

    /**
     * The widest word's width on one line. Wrapped narrower than this, the label breaks that word in two, so a
     * row that can't give it this much reflows instead (DESIGN §6; the haggle's goods, Phase 15). A wrapped
     * label's preferred width is 0, which can't tell. Tracking is left out: it only narrows a word.
     */
    public float widestWord() {
        BitmapFont font = useOwnScale();
        float widest = 0;
        int start = 0;
        int length = laid.length();
        for (int i = 0; i <= length; i++) {
            if (i == length || Character.isWhitespace(laid.charAt(i))) {
                if (i > start) {
                    word.setText(font, laid, start, i, Color.WHITE, 0, Align.left, false, null);
                    widest = Math.max(widest, word.width);
                }
                start = i + 1;
            }
        }
        return widest;
    }

    /**
     * The whole text's width on one line, wrapped or not: what a row must give it so it doesn't wrap at all (the
     * item's name beside its price tag, Phase 15). Tracking is left out, as in {@link #widestWord()}.
     */
    public float oneLineWidth() {
        word.setText(useOwnScale(), laid, 0, laid.length(), Color.WHITE, 0, Align.left, false, null);
        return word.width;
    }

    @Override
    public float getPrefHeight() {
        measure(wrapWidth());
        return Math.max(1, lines()) * lineHeight;
    }

    @Override
    public void layout() {
        int linesBefore = lines();
        measure(wrapWidth());
        useOwnScale();
        cache.setText(layout, 0, 0);
        // As libGDX's Label does: once the label knows its width, a wrapped height that changed asks the
        // layout again. Under the game's screens a parent group has already laid out this frame, so the game
        // draws another (RenderOnDemand.needsAnotherFrame).
        if (wrap && lines() != linesBefore) {
            invalidateHierarchy();
        }
    }

    /** The width to wrap at: the label's own once a layout has given it one; until then, one line. */
    private float wrapWidth() {
        return wrap && getWidth() > 0 ? getWidth() : 0;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        validate();
        ShaderProgram previous = batch.getShader();
        ShaderProgram shader = fonts.shader();
        batch.setShader(shader);
        shader.setUniformf("u_smoothing", fonts.spread(type.face) * fontScale * density);
        float top = getY() + getHeight() - (lineHeight - capHeight) / 2f;
        if (shade != null) {
            float reach = Shade.REACH * fontScale * fonts.base(type.face);
            int steps = Math.max(1, MathUtils.ceil(reach * density / Shade.STEP));
            for (int i = steps; i > 0; i--) {
                float away = reach * i / steps;
                draw(batch, shade, getX() + away, top - away, parentAlpha);
            }
        }
        draw(batch, color, getX(), top, parentAlpha);
        batch.setShader(previous);
    }

    private void draw(Batch batch, Color letters, float x, float top, float parentAlpha) {
        Color own = getColor();
        tint.set(letters).mul(own.r, own.g, own.b, own.a * parentAlpha);
        cache.tint(tint);
        cache.setPosition(x, top);
        cache.draw(batch);
    }

    /** Lays the text out at this label's scale. */
    private void measure(float width) {
        if (width == laidOutWidth) {
            return;
        }
        BitmapFont font = useOwnScale();
        capHeight = font.getData().capHeight;
        // Laid out in white: the tint in draw() applies the colour once. A colour here was multiplied by the
        // tint again (text-muted came out near half its brightness), and stayed baked in after the colour
        // changed, as when a button laid out while disabled was enabled (found on the emulator, Phase 6).
        layout.setText(font, laid, Color.WHITE, width, align, wrap && width > 0);
        track();
        laidOutWidth = width;
    }

    /**
     * Moves each glyph after the first in a run by the tracking (negative: closer). A run's advances after the
     * first entry are the steps from one glyph to the next; the last entry is the last glyph's own width, which
     * stays. Lines only get shorter, so wrapping still holds; centred and right-aligned runs shift to match.
     */
    private void track() {
        if (tracking == 0) {
            return;
        }
        float widest = 0;
        for (GlyphLayout.GlyphRun run : layout.runs) {
            int glyphs = run.glyphs.size;
            for (int i = 1; i < glyphs; i++) {
                run.xAdvances.items[i] += tracking;
            }
            float shrink = -tracking * Math.max(0, glyphs - 1);
            run.width -= shrink;
            if ((align & Align.center) != 0 && (align & (Align.left | Align.right)) == 0) {
                run.x += shrink / 2;
            } else if ((align & Align.right) != 0) {
                run.x += shrink;
            }
            widest = Math.max(widest, run.width);
        }
        // GlyphLayout's width is its widest line, before any alignment offset; one run per line here.
        layout.width = widest;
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
