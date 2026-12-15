package io.github.rameshkumark24.bazaarboss.tools.fonts;

import com.badlogic.gdx.graphics.g2d.freetype.FreeType;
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
import java.util.List;

/**
 * Bakes the game's distance-field atlases at build time (TRD TD-36; LLD U20): one per face, and one for the
 * icons. FreeType runs here only; nothing of it ships (L-11). The baked files go to {@code assets/fonts/},
 * which git ignores, so they can't drift from the pinned fonts in {@code content/fonts/} (decision C).
 *
 * <p>Args: the fonts folder, and the output folder.
 */
public final class FontBaker {

    /** Printable ASCII, and the typography DESIGN §6 asks for: ₹, −, ‘ ’ “ ”, the en dash and the ellipsis. */
    public static final String TEXT = ascii() + "₹−‘’“”–…";
    /**
     * The slice's icons (decision D), at their Material Symbols codepoints: pause, add, remove, the rupee coin,
     * the banners' info and error (the owner's yes, 2026-12-01), Settings' back arrow (2026-12-07), and the
     * stall's gear, {@code settings} (2026-12-14).
     */
    static final String ICONS = "\uE034\uE145\uE15B\uF460\uE88E\uF8B6\uE5C4\uE8B8";

    /** TD-36's faces and bases. The spread is an eighth of the base. */
    static final List<Face> FACES = Collections.unmodifiableList(Arrays.asList(
            new Face("Roboto-500.ttf", "roboto-500", "Roboto 500", 128, TEXT),
            new Face("RozhaOne-Regular.ttf", "rozha-one", "Rozha One", 96, TEXT),
            new Face("Roboto-400.ttf", "roboto-400", "Roboto 400", 64, TEXT),
            new Face("MaterialSymbolsOutlined-subset.ttf", "icons", "Material Symbols Outlined", 96, ICONS)));

    /** One atlas to bake. */
    static final class Face {
        final String file;
        final String name;
        final String title;
        final int base;
        final int spread;
        final String characters;

        Face(String file, String name, String title, int base, String characters) {
            this.file = file;
            this.name = name;
            this.title = title;
            this.base = base;
            this.spread = base / 8;
            this.characters = characters;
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
        Pins.check(fonts);
        Files.createDirectories(out);
        FreeType.Library library = FreeType.initFreeType();
        try {
            for (Face face : FACES) {
                long start = System.nanoTime();
                String size = bakeFace(library, fonts.resolve(face.file), face, out);
                System.out.println("FontBaker: " + face.name + ", base " + face.base + " px, spread " + face.spread
                        + ", " + face.characters.length() + " glyphs, a " + size + " px atlas, in "
                        + (System.nanoTime() - start) / 1_000_000 + " ms");
            }
        } finally {
            library.dispose();
        }
    }

    private static String bakeFace(FreeType.Library library, Path file, Face spec, Path out) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        ByteBuffer data = ByteBuffer.allocateDirect(bytes.length);
        data.put(bytes);
        data.flip();
        FreeType.Face face = library.newMemoryFace(data, 0);
        try {
            if (!face.setPixelSizes(0, spec.base * GlyphBaker.UPSCALE)) {
                throw new IOException("FreeType couldn't set " + spec.file + " to its size");
            }
            GlyphBaker baker = new GlyphBaker(face, spec.base, spec.spread);
            List<BakedGlyph> glyphs = new ArrayList<>();
            for (int i = 0; i < spec.characters.length(); i++) {
                glyphs.add(baker.bake(spec.characters.charAt(i)));
            }
            Atlas atlas = Atlas.pack(glyphs);
            String png = spec.name + ".png";
            atlas.write(glyphs, out.resolve(png).toFile());
            FreeType.SizeMetrics metrics = face.getSize().getMetrics();
            int ascent = (int) Math.round(metrics.getAscender() / 64.0 / GlyphBaker.UPSCALE);
            int lineHeight = (int) Math.round(metrics.getHeight() / 64.0 / GlyphBaker.UPSCALE);
            File fnt = out.resolve(spec.name + ".fnt").toFile();
            try (Writer writer = new OutputStreamWriter(Files.newOutputStream(fnt.toPath()), StandardCharsets.UTF_8)) {
                FntWriter.write(writer, spec.title, spec.base, spec.spread, lineHeight, ascent, png, atlas, glyphs);
            }
            return atlas.width + " × " + atlas.height;
        } finally {
            face.dispose();
        }
    }

    private static String ascii() {
        StringBuilder chars = new StringBuilder();
        for (char c = ' '; c <= '~'; c++) {
            chars.append(c);
        }
        return chars.toString();
    }
}
