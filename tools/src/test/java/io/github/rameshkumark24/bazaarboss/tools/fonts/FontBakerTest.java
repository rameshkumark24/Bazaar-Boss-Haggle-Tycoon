package io.github.rameshkumark24.bazaarboss.tools.fonts;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import io.github.rameshkumark24.bazaarboss.tools.Pins;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The baked atlases as the game will read them (TD-36; LLD U20): every character present, the spread in the
 * padding, one-channel PNGs within 2,048 px, tabular digits, and the pins enforced. Read with libGDX's own
 * BitmapFont parser, so a format slip fails here, not on the phone.
 */
class FontBakerTest {

    @TempDir
    static Path baked;

    private static final Path FONTS = Paths.get(System.getProperty("repo.root"), "content", "fonts");

    @BeforeAll
    static void bake() throws IOException {
        FontBaker.bake(FONTS, baked);
    }

    @Test
    void everyFaceHasEveryCharacter_andTheSpreadAsItsPadding() {
        for (FontBaker.Face face : FontBaker.FACES) {
            BitmapFont.BitmapFontData data = read(face);
            for (int i = 0; i < face.characters.length(); i++) {
                char c = face.characters.charAt(i);
                assertNotNull(data.getGlyph(c), face.name + " is missing U+" + Integer.toHexString(c));
            }
            assertEquals(face.spread, data.padTop, 0);
            assertEquals(face.spread, data.padLeft, 0);
            assertEquals(face.base / 8, face.spread);
        }
    }

    @Test
    void theAtlasesAreOneChannel_andWithin2048Px() throws IOException {
        for (FontBaker.Face face : FontBaker.FACES) {
            BufferedImage image = ImageIO.read(baked.resolve(face.name + ".png").toFile());
            assertEquals(BufferedImage.TYPE_BYTE_GRAY, image.getType(), face.name);
            assertTrue(image.getWidth() <= Atlas.MAX_SIZE && image.getHeight() <= Atlas.MAX_SIZE, face.name);
        }
    }

    @Test
    void robotosDigitsAreTabular() {
        for (String name : new String[] {"roboto-500", "roboto-400"}) {
            BitmapFont.BitmapFontData data = read(face(name));
            int advance = data.getGlyph('0').xadvance;
            for (char digit = '1'; digit <= '9'; digit++) {
                assertEquals(advance, data.getGlyph(digit).xadvance, name + ": " + digit);
            }
        }
    }

    /** Rozha One's own figures run from a narrow 1 to a wide 0; an amount is set in the second ten (Phase 30g). */
    @Test
    void rozhasFiguresAreThereTwice_theSecondTimeInCellsOfOneWidth() {
        FontBaker.Face rozha = face("rozha-one");
        BitmapFont.BitmapFontData data = read(rozha);
        assertTrue(data.getGlyph('1').xadvance < data.getGlyph('0').xadvance, "its own figures differ in width");
        int cell = Math.round(FontBaker.CELL * rozha.base);
        for (int digit = 0; digit <= 9; digit++) {
            BitmapFont.Glyph own = data.getGlyph((char) ('0' + digit));
            BitmapFont.Glyph figure = data.getGlyph((char) (FontBaker.FIGURES + digit));
            assertEquals(cell, figure.xadvance, "the room " + digit + " takes");
            assertEquals(cell + 2 * rozha.spread, figure.width, "where a line ending in " + digit + " ends");
            assertEquals(-rozha.spread, figure.xoffset, "where a line starting with " + digit + " starts");
            assertEquals(own.height, figure.height, "the same drawing of " + digit);
            assertEquals(own.yoffset, figure.yoffset, "on the same line: " + digit);
        }
    }

    @Test
    void aFiguresDrawingIsInTheMiddleOfItsCell() throws IOException {
        FontBaker.Face rozha = face("rozha-one");
        BitmapFont.BitmapFontData data = read(rozha);
        BufferedImage atlas = ImageIO.read(baked.resolve("rozha-one.png").toFile());
        for (int digit = 0; digit <= 9; digit++) {
            BitmapFont.Glyph figure = data.getGlyph((char) (FontBaker.FIGURES + digit));
            int left = figure.width;
            int right = 0;
            for (int x = 0; x < figure.width; x++) {
                for (int y = 0; y < figure.height; y++) {
                    if (atlas.getRaster().getSample(figure.srcX + x, figure.srcY + y, 0) >= 128) {
                        left = Math.min(left, x);
                        right = Math.max(right, x);
                    }
                }
            }
            assertEquals(left, figure.width - 1 - right, 2, "the room left and right of " + digit);
            assertTrue(left >= rozha.spread, digit + " stays inside its cell");
        }
    }

    @Test
    void aGlyphsCellIsItsInkPaddedByTheSpread() {
        BitmapFont.BitmapFontData data = read(face("roboto-500"));
        BitmapFont.Glyph minus = data.getGlyph('−');
        assertTrue(minus.width > 2 * 8 && minus.height > 2 * 8, "the ink plus 8 px of field on each side");
        assertTrue(data.capHeight > 40 && data.capHeight < 50, "Roboto's caps are about 0.71 em: " + data.capHeight);
    }

    @Test
    void bakingIsRepeatable_byteForByte(@TempDir Path again) throws IOException {
        FontBaker.bake(FONTS, again);
        for (FontBaker.Face face : FontBaker.FACES) {
            assertArrayEquals(Files.readAllBytes(baked.resolve(face.name + ".png")),
                    Files.readAllBytes(again.resolve(face.name + ".png")), face.name);
            assertArrayEquals(Files.readAllBytes(baked.resolve(face.name + ".fnt")),
                    Files.readAllBytes(again.resolve(face.name + ".fnt")), face.name);
        }
    }

    @Test
    void aFontThatDoesntMatchItsPin_isRefused(@TempDir Path tampered) throws IOException {
        for (File file : FONTS.toFile().listFiles()) {
            Files.copy(file.toPath(), tampered.resolve(file.getName()));
        }
        byte[] font = Files.readAllBytes(tampered.resolve("Roboto-400.ttf"));
        font[font.length - 1] ^= 1;
        Files.write(tampered.resolve("Roboto-400.ttf"), font);
        IOException refused = assertThrows(IOException.class, () -> Pins.check(tampered, ".ttf"));
        assertTrue(refused.getMessage().contains("Roboto-400.ttf doesn't match its pin"), refused.getMessage());
    }

    @Test
    void aFontWithNoPin_isRefused(@TempDir Path unpinned) throws IOException {
        for (File file : FONTS.toFile().listFiles()) {
            Files.copy(file.toPath(), unpinned.resolve(file.getName()));
        }
        Files.copy(FONTS.resolve("Roboto-400.ttf"), unpinned.resolve("Stray.ttf"));
        IOException refused = assertThrows(IOException.class, () -> Pins.check(unpinned, ".ttf"));
        assertTrue(refused.getMessage().contains("Stray.ttf has no SHA-256 pin"), refused.getMessage());
    }

    private static FontBaker.Face face(String name) {
        for (FontBaker.Face face : FontBaker.FACES) {
            if (face.name.equals(name)) {
                return face;
            }
        }
        throw new IllegalArgumentException(name);
    }

    private static BitmapFont.BitmapFontData read(FontBaker.Face face) {
        return new BitmapFont.BitmapFontData(new FileHandle(baked.resolve(face.name + ".fnt").toFile()), false);
    }
}
