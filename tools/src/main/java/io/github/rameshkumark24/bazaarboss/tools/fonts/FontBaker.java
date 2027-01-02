package io.github.rameshkumark24.bazaarboss.tools.fonts;

import com.badlogic.gdx.graphics.g2d.freetype.FreeType;
import io.github.rameshkumark24.bazaarboss.tools.Pins;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bakes the game's distance-field atlases at build time (TRD TD-36; LLD U20): one per face, and one for the
 * icons. FreeType runs here only; nothing of it ships (L-11). The baked files go to {@code assets/fonts/},
 * which git ignores, so they can't drift from the pinned fonts in {@code content/fonts/} (decision C).
 *
 * <p>Args: the fonts folder, and the output folder.
 */
public final class FontBaker {

    /**
     * Printable ASCII, and the typography DESIGN §6 asks for: ₹, −, ‘ ’ “ ”, the en dash and the ellipsis; and the space
     * that no line breaks at, which keeps a date whole (Phase 23a). Only code writes that one: in content/ it's an
     * invisible character, and refused (IN-2).
     */
    public static final String TEXT = ascii() + "₹−‘’“”–…\u00A0";
    /**
     * The slice's icons (decision D), at their Material Symbols codepoints: pause, add, remove, the rupee coin,
     * the banners' info and error (the owner's yes, 2026-12-01), Settings' back arrow (2026-12-07), the stall's
     * gear, {@code settings} (2026-12-14), and its mute button's {@code volume_up} (2026-12-25).
     */
    static final String ICONS = "\uE034\uE145\uE15B\uF460\uE88E\uF8B6\uE5C4\uE8B8\uE050";
    /** The icons drawn filled, for a state that's on (DESIGN §2.5): {@code volume_off}, while muted (2026-12-25). */
    static final String FILLED_ICONS = "\uE04F";

    /**
     * Rubik Bold's figures a second time, each in a cell of one width, so an amount keeps its figures in place as it
     * counts (DESIGN §2.2; Phases 30g and 30k): its own run from 0.50 of an em for a 1 to 0.69 for a 0. They're at ten
     * codepoints nobody writes, from this one on for a 0; {@code core.ui.DfLabel} asks for them.
     */
    static final char FIGURES = '\uF130';
    /** A cell's width, in ems: a 4, the widest, has 0.64 of ink, and a 1 doesn't stand alone in it. */
    static final float CELL = 0.67f;

    /** TD-36's faces and bases. The spread is an eighth of the base. */
    static final List<Face> FACES = Collections.unmodifiableList(Arrays.asList(
            new Face("Rubik-400.ttf", "rubik-400", "Rubik 400", 64, TEXT),
            new Face("Rubik-700.ttf", "rubik-700", "Rubik 700", 96, TEXT).withFigures(),
            new Face("RozhaOne-Regular.ttf", "rozha-one", "Rozha One", 144, TEXT),
            new Face("MaterialSymbolsOutlined-subset.ttf", "icons", "Material Symbols Outlined", 96, ICONS)
                    .and("MaterialSymbolsFilled-subset.ttf", FILLED_ICONS)));

    /** One atlas to bake: from one font file, or the icons from two, the first giving the lines their metrics. */
    static final class Face {
        /** The characters each file gives. */
        final Map<String, String> files = new LinkedHashMap<>();
        final String name;
        final String title;
        final int base;
        final int spread;
        String characters;
        /** Whether its figures are there a second time, in cells. */
        boolean figures;

        Face(String file, String name, String title, int base, String characters) {
            this.name = name;
            this.title = title;
            this.base = base;
            this.spread = base / 8;
            this.characters = "";
            and(file, characters);
        }

        private Face withFigures() {
            figures = true;
            return this;
        }

        private Face and(String file, String more) {
            files.put(file, more);
            characters += more;
            return this;
        }
    }

    private FontBaker() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            throw new IllegalArgumentException("usage: FontBaker <content/fonts> <assets/fonts>");
        }
        bake(Paths.get(args[0]), Paths.get(args[1]));
    }

    /** Checks the pins, then bakes every face into the output folder. */
    static void bake(Path fonts, Path out) throws IOException {
        Pins.check(fonts, ".ttf");
        Files.createDirectories(out);
        FreeType.Library library = FreeType.initFreeType();
        try {
            for (Face face : FACES) {
                long start = System.nanoTime();
                String size = bakeFace(library, fonts, face, out);
                System.out.println("FontBaker: " + face.name + ", base " + face.base + " px, spread " + face.spread
                        + ", " + (face.characters.length() + (face.figures ? 10 : 0)) + " glyphs, a " + size
                        + " px atlas, in "
                        + (System.nanoTime() - start) / 1_000_000 + " ms");
            }
        } finally {
            library.dispose();
        }
    }

    private static String bakeFace(FreeType.Library library, Path fonts, Face spec, Path out) throws IOException {
        List<BakedGlyph> glyphs = new ArrayList<>();
        int ascent = 0;
        int lineHeight = 0;
        for (Map.Entry<String, String> file : spec.files.entrySet()) {
            FreeType.Face face = open(library, fonts.resolve(file.getKey()));
            try {
                if (!face.setPixelSizes(0, spec.base * GlyphBaker.UPSCALE)) {
                    throw new IOException("FreeType couldn't set " + file.getKey() + " to its size");
                }
                if (glyphs.isEmpty()) {
                    FreeType.SizeMetrics metrics = face.getSize().getMetrics();
                    ascent = (int) Math.round(metrics.getAscender() / 64.0 / GlyphBaker.UPSCALE);
                    lineHeight = (int) Math.round(metrics.getHeight() / 64.0 / GlyphBaker.UPSCALE);
                }
                GlyphBaker baker = new GlyphBaker(face, spec.base, spec.spread);
                for (int i = 0; i < file.getValue().length(); i++) {
                    glyphs.add(baker.bake(file.getValue().charAt(i)));
                }
            } finally {
                face.dispose();
            }
        }
        if (spec.figures) {
            addFigures(glyphs, Math.round(CELL * spec.base), spec.spread);
        }
        Atlas atlas = Atlas.pack(glyphs);
        String png = spec.name + ".png";
        atlas.write(glyphs, out.resolve(png).toFile());
        File fnt = out.resolve(spec.name + ".fnt").toFile();
        try (Writer writer = new OutputStreamWriter(Files.newOutputStream(fnt.toPath()), StandardCharsets.UTF_8)) {
            FntWriter.write(writer, spec.title, spec.base, spec.spread, lineHeight, ascent, png, atlas, glyphs);
        }
        return atlas.width + " × " + atlas.height;
    }

    /** The ten figures again, each in the middle of its cell. */
    private static void addFigures(List<BakedGlyph> glyphs, int cell, int spread) {
        for (BakedGlyph glyph : new ArrayList<>(glyphs)) {
            if (glyph.codepoint >= '0' && glyph.codepoint <= '9') {
                glyphs.add(glyph.inCell(FIGURES + glyph.codepoint - '0', cell, spread));
            }
        }
    }

    private static FreeType.Face open(FreeType.Library library, Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        ByteBuffer data = ByteBuffer.allocateDirect(bytes.length);
        data.put(bytes);
        data.flip();
        return library.newMemoryFace(data, 0);
    }

    private static String ascii() {
        StringBuilder chars = new StringBuilder();
        for (char c = ' '; c <= '~'; c++) {
            chars.append(c);
        }
        return chars.toString();
    }
}
