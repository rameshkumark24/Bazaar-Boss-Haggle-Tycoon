package io.github.rameshkumark24.bazaarboss.tools.fonts;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

/**
 * Writes a face as an AngelCode BMFont text file, the format libGDX's BitmapFont reads. The padding is the
 * spread on every side, so libGDX leaves the cells' padding out of every measure (its {@code padTop} etc.), and
 * the game reads the spread back from it to set the edge smoothing (TD-37).
 */
final class FntWriter {

    private FntWriter() {
    }

    /**
     * @param lineHeight the face's line height at the base size
     * @param ascent the baseline's distance below the line's top, at the base size
     */
    static void write(Writer out, String faceName, int base, int spread, int lineHeight, int ascent, String png,
            Atlas atlas, List<BakedGlyph> glyphs) throws IOException {
        int baseLine = ascent + spread;
        out.write("info face=\"" + faceName + "\" size=" + base + " bold=0 italic=0 charset=\"\" unicode=1"
                + " stretchH=100 smooth=1 aa=1 padding=" + spread + "," + spread + "," + spread + "," + spread
                + " spacing=1,1\n");
        out.write("common lineHeight=" + lineHeight + " base=" + baseLine + " scaleW=" + atlas.width + " scaleH="
                + atlas.height + " pages=1 packed=0\n");
        out.write("page id=0 file=\"" + png + "\"\n");
        out.write("chars count=" + glyphs.size() + "\n");
        for (BakedGlyph glyph : glyphs) {
            out.write("char id=" + glyph.codepoint + " x=" + glyph.atlasX + " y=" + glyph.atlasY + " width="
                    + glyph.width + " height=" + glyph.height + " xoffset=" + glyph.left + " yoffset="
                    + (baseLine - glyph.top) + " xadvance=" + glyph.advance + " page=0 chnl=0\n");
        }
        out.write("kernings count=0\n");
    }
}
