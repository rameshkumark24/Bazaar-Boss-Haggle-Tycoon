package io.github.rameshkumark24.bazaarboss.tools.fonts;

import com.badlogic.gdx.graphics.g2d.freetype.FreeType;
import java.nio.ByteBuffer;
import java.util.Locale;

/**
 * Bakes one face's glyphs (TD-36). FreeType renders each glyph unhinted at {@link #UPSCALE} times the base size;
 * the exact distance transform runs at that resolution; then the field is sampled at the centre of each
 * base-size pixel. The cell is laid on the base pixel grid from the pen position, so every offset is a whole
 * pixel, and padded by the spread so the field fades to nothing at its edges. That keeps FreeType's own padding
 * out of the offsets, the glyph-offset fix Phase 3 found.
 */
final class GlyphBaker {

    /** How much finer than the base size the glyph is drawn before its distance field is taken. */
    static final int UPSCALE = 4;

    private final FreeType.Face face;
    private final int base;
    private final int spread;

    /** @param face a FreeType face already set to {@code base × UPSCALE} pixels */
    GlyphBaker(FreeType.Face face, int base, int spread) {
        this.face = face;
        this.base = base;
        this.spread = spread;
    }

    /** One glyph, or an exception if the face doesn't have it: a missing glyph would draw as a box. */
    BakedGlyph bake(int codepoint) {
        if (face.getCharIndex(codepoint) == 0) {
            throw new IllegalArgumentException("the face has no U+" + Integer.toHexString(codepoint).toUpperCase(Locale.ROOT));
        }
        if (!face.loadChar(codepoint, FreeType.FT_LOAD_DEFAULT | FreeType.FT_LOAD_NO_HINTING)) {
            throw new IllegalStateException("FreeType couldn't load U+" + Integer.toHexString(codepoint));
        }
        FreeType.GlyphSlot slot = face.getGlyph();
        if (!slot.renderGlyph(FreeType.FT_RENDER_MODE_NORMAL)) {
            throw new IllegalStateException("FreeType couldn't render U+" + Integer.toHexString(codepoint));
        }
        double advance = slot.getLinearHoriAdvance() / 65_536.0 / UPSCALE;
        FreeType.Bitmap bitmap = slot.getBitmap();
        int inkWidth = bitmap.getWidth();
        int inkRows = bitmap.getRows();
        int roundedAdvance = (int) Math.round(advance);
        if (inkWidth == 0 || inkRows == 0) {
            return new BakedGlyph(codepoint, 0, 0, new byte[0], 0, 0, roundedAdvance);
        }
        double inkLeft = slot.getBitmapLeft() / (double) UPSCALE;
        double inkTop = slot.getBitmapTop() / (double) UPSCALE;
        int left = (int) Math.floor(inkLeft) - spread;
        int right = (int) Math.ceil((slot.getBitmapLeft() + inkWidth) / (double) UPSCALE) + spread;
        int top = (int) Math.ceil(inkTop) + spread;
        int bottom = (int) Math.floor((slot.getBitmapTop() - inkRows) / (double) UPSCALE) - spread;
        int margin = (spread + 1) * UPSCALE;
        int gridWidth = inkWidth + 2 * margin;
        int gridHeight = inkRows + 2 * margin;
        boolean[] inside = new boolean[gridWidth * gridHeight];
        ByteBuffer buffer = bitmap.getBuffer();
        int pitch = Math.abs(bitmap.getPitch());
        for (int row = 0; row < inkRows; row++) {
            for (int col = 0; col < inkWidth; col++) {
                int coverage = buffer.get(row * pitch + col) & 0xff;
                inside[(row + margin) * gridWidth + col + margin] = coverage >= 128;
            }
        }
        double[] distance = DistanceField.signed(inside, gridWidth, gridHeight);
        int width = right - left;
        int height = top - bottom;
        byte[] field = new byte[width * height];
        for (int j = 0; j < height; j++) {
            double penY = (top - j - 0.5) * UPSCALE;
            double gridY = slot.getBitmapTop() - penY + margin;
            for (int i = 0; i < width; i++) {
                double penX = (left + i + 0.5) * UPSCALE;
                double gridX = penX - slot.getBitmapLeft() + margin;
                double signed = DistanceField.sample(distance, gridWidth, gridHeight, gridX, gridY) / UPSCALE;
                double value = 0.5 - signed / (2.0 * spread);
                field[j * width + i] = (byte) Math.round(Math.max(0, Math.min(1, value)) * 255);
            }
        }
        return new BakedGlyph(codepoint, width, height, field, left, top, roundedAdvance);
    }

    int base() {
        return base;
    }
}
