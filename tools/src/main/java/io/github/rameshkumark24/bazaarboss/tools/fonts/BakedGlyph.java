package io.github.rameshkumark24.bazaarboss.tools.fonts;

/**
 * One glyph's distance field at the base size, in a cell padded by the spread on every side, with its metrics
 * in base pixels: offsets from the pen position to the cell's left edge and top edge, and the advance.
 */
final class BakedGlyph {

    final int codepoint;
    final int width;
    final int height;
    /** The distance field, one byte a pixel, row by row from the top: 128 is the edge, higher is inside. */
    final byte[] field;
    /** From the pen to the cell's left edge. */
    final int left;
    /** From the baseline up to the cell's top edge. */
    final int top;
    final int advance;
    /** Where the packer put the cell in the atlas. */
    int atlasX;
    int atlasY;

    BakedGlyph(int codepoint, int width, int height, byte[] field, int left, int top, int advance) {
        this.codepoint = codepoint;
        this.width = width;
        this.height = height;
        this.field = field;
        this.left = left;
        this.top = top;
        this.advance = advance;
    }

    /**
     * The same drawing under another codepoint, in the middle of a cell this wide. Its rectangle in the atlas is as wide
     * as the cell, whatever the drawing's own width: libGDX ends a line where its last rectangle does, so an amount
     * keeps its width too, and one set from the right stays where it is.
     */
    BakedGlyph inCell(int codepoint, int cell, int spread) {
        int room = cell + 2 * spread - width;
        if (room < 0) {
            throw new IllegalArgumentException("U+" + Integer.toHexString(this.codepoint) + " is wider than its cell");
        }
        int wide = width + room;
        byte[] centred = new byte[wide * height];
        for (int j = 0; j < height; j++) {
            System.arraycopy(field, j * width, centred, j * wide + room / 2, width);
        }
        return new BakedGlyph(codepoint, wide, height, centred, -spread, top, cell);
    }
}
