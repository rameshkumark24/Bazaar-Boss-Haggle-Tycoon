package io.github.rameshkumark24.bazaarboss.core.testing;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.GdxNativesLoader;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Face;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/**
 * Just enough of libGDX for one component to be made and drawn on the JVM, with nothing on a screen: GL calls do
 * nothing, and each frame asked for is counted. What a component looks like still takes the emulator (LLD §7.6).
 */
public final class FakeGl implements AutoCloseable {

    /** The genie is on, as in a new game, and its drawings never come back: it takes its room and says its words. */
    private static final Consumer<Runnable> NO_DRAWINGS = task -> { };

    private final Application appBefore = Gdx.app;
    private final Files filesBefore = Gdx.files;
    private final Graphics graphicsBefore = Gdx.graphics;
    private final Input inputBefore = Gdx.input;
    private final GL20 glBefore = Gdx.gl;
    private final GL20 gl20Before = Gdx.gl20;
    private int framesAskedFor;
    private int exits;

    public FakeGl() {
        GdxNativesLoader.load();
        Content.haveWords();
        Gdx.app = fake(Application.class, (method, args) -> {
            if (method.getName().equals("exit")) {
                exits++;
            }
            return null;
        });
        Gdx.files = fake(Files.class, (method, args) -> new FileHandle((String) args[0]));
        Gdx.graphics = fake(Graphics.class, (method, args) -> {
            if (method.getName().equals("requestRendering")) {
                framesAskedFor++;
            }
            return null;
        });
        Gdx.input = fake(Input.class, (method, args) -> null);
        Gdx.gl20 = fake(GL20.class, FakeGl::gl);
        Gdx.gl = Gdx.gl20;
    }

    /** How often a frame has been asked for (LLD U4: drawn on demand, nothing changes on screen without one). */
    public int framesAskedFor() {
        return framesAskedFor;
    }

    /** How often the game has asked Android to close it. */
    public int exits() {
        return exits;
    }

    /** Styles at one pixel per dp, whose every face is one made-up font, written into this folder. */
    public static Styles styles(File folder) throws IOException {
        return styles(folder, new Motion(() -> 1));
    }

    /** The same, moving as this says: with "Remove animations" on, or not. */
    public static Styles styles(File folder, Motion motion) throws IOException {
        ImageIO.write(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), "png", new File(folder, "font.png"));
        String font = "info face=\"test\" size=32 bold=0 italic=0 charset=\"\" unicode=1 stretchH=100 smooth=1 aa=1"
                + " padding=4,4,4,4 spacing=0,0 outline=0\n"
                + "common lineHeight=40 base=30 scaleW=16 scaleH=16 pages=1 packed=0\n"
                + "page id=0 file=\"font.png\"\nchars count=3\n" + glyph(' ') + glyph('x') + glyph('M')
                + "kernings count=0\n";
        for (Face face : Face.values()) {
            java.nio.file.Files.write(new File(folder, face.atlas + ".fnt").toPath(),
                    font.getBytes(StandardCharsets.UTF_8));
        }
        return new Styles(new Fonts(new FileHandle(folder)), 1, TextSize.forFontScale(1), motion, NO_DRAWINGS);
    }

    /** Styles in the game's own baked faces, at this text size: a layout breaks its lines where a phone's does. */
    public static Styles realStyles(TextSize size) {
        File faces = new File(System.getProperty("repo.root"), "assets/fonts");
        return new Styles(new Fonts(new FileHandle(faces)), 1, size, new Motion(() -> 1), NO_DRAWINGS);
    }

    /** The same with the genie turned off in Settings (F22). */
    public static Styles withoutGenie(TextSize size) {
        File faces = new File(System.getProperty("repo.root"), "assets/fonts");
        return new Styles(new Fonts(new FileHandle(faces)), 1, size, new Motion(() -> 1));
    }

    private static String glyph(char c) {
        return "char id=" + (int) c + " x=0 y=0 width=8 height=8 xoffset=0 yoffset=0 xadvance=8 page=0 chnl=15\n";
    }

    /** A batch that draws nothing, and runs this at each drawing call: what happens in the middle of a frame. */
    public static Batch batch(Runnable atEachDraw) {
        return fake(Batch.class, (method, args) -> {
            if (method.getName().equals("draw")) {
                atEachDraw.run();
            }
            return null;
        });
    }

    /** Shaders compile and link, and hold nothing; textures and the rest get a handle. */
    private static Object gl(Method method, Object[] args) {
        if (method.getName().equals("glGetShaderiv") || method.getName().equals("glGetProgramiv")) {
            int asked = (Integer) args[1];
            ((IntBuffer) args[2]).put(0, asked == GL20.GL_COMPILE_STATUS || asked == GL20.GL_LINK_STATUS ? 1 : 0);
        }
        return method.getReturnType() == int.class && !method.getName().equals("glGetError") ? 1 : null;
    }

    private interface Answer {
        /** The call's answer, or null for the plain one of its type. */
        Object to(Method method, Object[] args);
    }

    private static <T> T fake(Class<T> type, Answer answer) {
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return method.getName().equals("equals") ? (Object) (proxy == args[0])
                        : method.getName().equals("hashCode") ? (Object) System.identityHashCode(proxy)
                        : type.getSimpleName();
            }
            Object given = answer.to(method, args);
            return given != null ? given : plain(method.getReturnType());
        };
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }

    private static Object plain(Class<?> type) {
        if (type == boolean.class) {
            return false;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        return type == Color.class ? new Color(Color.WHITE) : type == Matrix4.class ? new Matrix4() : null;
    }

    @Override
    public void close() {
        Gdx.app = appBefore;
        Gdx.files = filesBefore;
        Gdx.graphics = graphicsBefore;
        Gdx.input = inputBefore;
        Gdx.gl = glBefore;
        Gdx.gl20 = gl20Before;
    }
}
