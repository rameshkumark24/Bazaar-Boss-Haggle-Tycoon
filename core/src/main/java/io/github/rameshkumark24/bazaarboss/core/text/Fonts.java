package io.github.rameshkumark24.bazaarboss.core.text;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Face;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The baked faces (TRD TD-36), one distance-field font each, and the shader that draws them. Every size of the
 * type scale, on every screen, comes from these atlases.
 */
public final class Fonts implements Disposable {

    private static final Pattern SIZE = Pattern.compile(" size=(\\d+) ");

    private final Map<Face, DistanceFieldFont> fonts = new EnumMap<>(Face.class);
    private final Map<Face, Integer> bases = new EnumMap<>(Face.class);
    private final Map<Face, Float> spreads = new EnumMap<>(Face.class);
    private final ShaderProgram shader;

    /** @param folder {@code fonts/} in the assets, where the baker writes */
    public Fonts(FileHandle folder) {
        for (Face face : Face.values()) {
            FileHandle fnt = folder.child(face.atlas + ".fnt");
            DistanceFieldFont font = new DistanceFieldFont(fnt);
            font.setUseIntegerPositions(false);
            fonts.put(face, font);
            bases.put(face, baseOf(fnt));
            spreads.put(face, font.getData().padTop);
        }
        shader = DistanceFieldFont.createDistanceFieldShader();
        Check.state(shader.isCompiled(), "the distance-field shader didn't compile: " + shader.getLog());
    }

    public DistanceFieldFont font(Face face) {
        return fonts.get(face);
    }

    /** The size the face was baked at, in atlas pixels: the info line's size (TD-36). */
    public int base(Face face) {
        return bases.get(face);
    }

    /** The distance field's spread in atlas pixels: the baker writes it as the padding, read before any scaling. */
    public float spread(Face face) {
        return spreads.get(face);
    }

    public ShaderProgram shader() {
        return shader;
    }

    private static int baseOf(FileHandle fnt) {
        String info = fnt.readString("UTF-8");
        Matcher size = SIZE.matcher(info.substring(0, Math.max(0, info.indexOf('\n'))));
        Check.state(size.find(), fnt.name() + " has no size on its info line");
        return Integer.parseInt(size.group(1));
    }

    @Override
    public void dispose() {
        for (DistanceFieldFont font : fonts.values()) {
            font.dispose();
        }
        shader.dispose();
    }
}
