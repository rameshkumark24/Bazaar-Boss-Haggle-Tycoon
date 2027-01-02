package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Disposable;
import io.github.rameshkumark24.bazaarboss.core.art.CanvasTextureData;
import io.github.rameshkumark24.bazaarboss.core.art.LightArt;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Beat;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.logic.game.TimeOfDay;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * The light behind every screen (PRD F23; DESIGN §2.4; Phase 30h): the stall's back wall at the market day's hour. There
 * is one for the whole game, made before the first screen and under them all, so a screen comes and goes over a light
 * that stays, and a rebuild keeps it. When the hour changes, its picture is drawn on the art worker and fades in over
 * the one before; until the first is drawn the wall is plain {@code surface}. Nothing else ever asks for a frame here.
 *
 * <p>The picture is small, and held brighter than it's seen ({@link LightArt}). The shader turns it down and adds a
 * grain of under one step of 255, which never moves: without it the light's steps show as bands. A phone whose GPU
 * refuses the shader keeps the plain wall: nothing is ever read from the light.
 */
public final class Backdrop extends Widget implements Disposable {

    private static final String VERTEX = "attribute vec4 " + ShaderProgram.POSITION_ATTRIBUTE + ";\n"
            + "attribute vec4 " + ShaderProgram.COLOR_ATTRIBUTE + ";\n"
            + "attribute vec2 " + ShaderProgram.TEXCOORD_ATTRIBUTE + "0;\n"
            + "uniform mat4 u_projTrans;\n"
            + "varying float v_alpha;\n"
            + "varying vec2 v_at;\n"
            + "void main() {\n"
            // The batch packs a colour's opacity into 0 to 254.
            + "  v_alpha = " + ShaderProgram.COLOR_ATTRIBUTE + ".a * (255.0 / 254.0);\n"
            + "  v_at = " + ShaderProgram.TEXCOORD_ATTRIBUTE + "0;\n"
            + "  gl_Position = u_projTrans * " + ShaderProgram.POSITION_ATTRIBUTE + ";\n"
            + "}\n";
    /** The grain is Jimenez's interleaved gradient noise: even everywhere, and the same each frame. */
    private static final String FRAGMENT = "#ifdef GL_ES\n"
            + "#ifdef GL_FRAGMENT_PRECISION_HIGH\n"
            + "precision highp float;\n"
            + "#else\n"
            + "precision mediump float;\n"
            + "#endif\n"
            + "#endif\n"
            + "varying float v_alpha;\n"
            + "varying vec2 v_at;\n"
            + "uniform sampler2D u_texture;\n"
            + "void main() {\n"
            + "  float grain = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));\n"
            + "  vec3 seen = texture2D(u_texture, v_at).rgb * " + 1 / LightArt.GAIN + " + (grain - 0.5) / 255.0;\n"
            + "  gl_FragColor = vec4(seen, v_alpha);\n"
            + "}\n";

    private final Motion motion;
    private final Executor worker;
    private final Consumer<Runnable> post;
    private final ShaderProgram shader;
    private final Beat fade = new Beat();
    private TimeOfDay hour = TimeOfDay.MORNING;
    /** What shows, and while that fades in, what it fades in over; null before there's one. */
    private Light shown;
    private Light before;
    private boolean drawing;
    private boolean disposed;

    /**
     * @param worker draws the picture, off the frame
     * @param post runs what it's given on the render thread
     */
    public Backdrop(Motion motion, Executor worker, Consumer<Runnable> post) {
        this.motion = motion;
        this.worker = worker;
        this.post = post;
        shader = new ShaderProgram(VERTEX, FRAGMENT);
        if (!shader.isCompiled()) {
            Gdx.app.error("Backdrop", "no light behind the screens: " + shader.getLog());
        }
        setFillParent(true);
        setTouchable(Touchable.disabled);
    }

    /** The market day's hour now: asked at every frame, and nothing happens while it's the same. */
    public void show(TimeOfDay now) {
        hour = now;
    }

    /** The hour whose picture shows, or null while the wall is plain: for tests. */
    TimeOfDay showing() {
        return shown == null ? null : shown.time;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        fade.pass(delta);
        if (before != null && !fade.running()) {
            before.texture.dispose();
            before = null;
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        askForTheHours();
        if (shown == null) {
            return;
        }
        ShaderProgram previous = batch.getShader();
        batch.setShader(shader);
        if (before != null) {
            draw(batch, before, parentAlpha);
        }
        draw(batch, shown, parentAlpha * Motion.OUT.apply(fade.share()));
        batch.enableBlending();
        batch.setShader(previous);
    }

    /** All of the screen: with nothing to see through, the GPU needn't read what's under it. */
    private void draw(Batch batch, Light light, float alpha) {
        if (alpha < 1) {
            batch.enableBlending();
        } else {
            batch.disableBlending();
        }
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(light.texture, getX(), getY(), getWidth(), getHeight());
    }

    /** One picture at a time: an hour that changes while one is drawn, or fades in, has its turn after it. */
    private void askForTheHours() {
        int width = pixels(getWidth());
        int height = pixels(getHeight());
        if (drawing || fade.running() || !shader.isCompiled() || width < 2 || height < 2
                || shown != null && shown.is(hour, width, height)) {
            return;
        }
        drawing = true;
        TimeOfDay time = hour;
        worker.execute(() -> {
            // Plain Java on the worker: the canvas, and the Pixmap's native memory, no GL.
            Pixmap pixmap = LightArt.draw(time, width, height).toPixmap();
            post.accept(() -> arrived(time, pixmap));
        });
    }

    private static int pixels(float dp) {
        return (int) Math.ceil(dp / LightArt.DP);
    }

    private void arrived(TimeOfDay time, Pixmap pixmap) {
        drawing = false;
        if (disposed) {
            pixmap.dispose();
            return;
        }
        before = shown;
        shown = new Light(time, pixmap);
        fade.start(motion.fade(Motion.LIGHT));
    }

    @Override
    public void dispose() {
        disposed = true;
        for (Light light : new Light[] {before, shown}) {
            if (light != null) {
                light.texture.dispose();
            }
        }
        before = null;
        shown = null;
        shader.dispose();
    }

    /** One hour's picture, drawn again by itself after a lost GL context (K15, LC-5). */
    private static final class Light {
        final TimeOfDay time;
        final int width;
        final int height;
        final Texture texture;

        Light(TimeOfDay time, Pixmap drawn) {
            this.time = time;
            int w = drawn.getWidth();
            int h = drawn.getHeight();
            width = w;
            height = h;
            texture = new Texture(CanvasTextureData.drawn(drawn, () -> LightArt.draw(time, w, h)));
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }

        boolean is(TimeOfDay hour, int w, int h) {
            return time == hour && width == w && height == h;
        }
    }
}
