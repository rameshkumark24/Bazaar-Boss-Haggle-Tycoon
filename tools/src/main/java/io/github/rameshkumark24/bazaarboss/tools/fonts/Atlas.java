package io.github.rameshkumark24.bazaarboss.tools.fonts;

import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Packs a face's cells into one texture, the smallest power-of-two rectangle that fits, at most 2,048 px a
 * side (DV-4), and writes it as a one-channel PNG, which libGDX loads as an Alpha texture (TD-36).
 */
final class Atlas {

    static final int MAX_SIZE = 2_048;
    /** A pixel of nothing between cells, so linear filtering never reads a neighbour. */
    private static final int GAP = 1;

    final int width;
    final int height;

    private Atlas(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /** Places every cell, tallest first, in shelves; sets each glyph's atlasX and atlasY. */
    static Atlas pack(List<BakedGlyph> glyphs) {
        List<BakedGlyph> order = new ArrayList<>(glyphs);
        order.sort(Comparator.comparingInt((BakedGlyph g) -> -g.height).thenComparingInt(g -> g.codepoint));
        for (int height = 128; height <= MAX_SIZE; height *= 2) {
            for (int width = height; width <= Math.min(2 * height, MAX_SIZE); width *= 2) {
                if (fits(order, width, height)) {
                    return new Atlas(width, height);
                }
            }
        }
        throw new IllegalStateException("the glyphs don't fit a " + MAX_SIZE + " px atlas (DV-4): lower the base size");
    }

    private static boolean fits(List<BakedGlyph> order, int width, int height) {
        int x = GAP;
        int y = GAP;
        int shelf = 0;
        for (BakedGlyph glyph : order) {
            if (glyph.width == 0) {
                glyph.atlasX = 0;
                glyph.atlasY = 0;
                continue;
            }
            if (x + glyph.width + GAP > width) {
                x = GAP;
                y += shelf + GAP;
                shelf = 0;
            }
            if (y + glyph.height + GAP > height || glyph.width + 2 * GAP > width) {
                return false;
            }
            glyph.atlasX = x;
            glyph.atlasY = y;
            x += glyph.width + GAP;
            shelf = Math.max(shelf, glyph.height);
        }
        return true;
    }

    /** The atlas as an 8-bit grayscale PNG: each byte the distance field, 0 where there's no glyph. */
    void write(List<BakedGlyph> glyphs, File png) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        WritableRaster raster = image.getRaster();
        for (BakedGlyph glyph : glyphs) {
            for (int j = 0; j < glyph.height; j++) {
                for (int i = 0; i < glyph.width; i++) {
                    raster.setSample(glyph.atlasX + i, glyph.atlasY + j, 0, glyph.field[j * glyph.width + i] & 0xff);
                }
            }
        }
        if (!ImageIO.write(image, "png", png)) {
            throw new IOException("no PNG writer for " + png);
        }
    }
}
