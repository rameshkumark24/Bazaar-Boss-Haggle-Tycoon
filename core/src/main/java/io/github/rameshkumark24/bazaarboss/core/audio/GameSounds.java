package io.github.rameshkumark24.bazaarboss.core.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.GdxRuntimeException;
import io.github.rameshkumark24.bazaarboss.core.platform.Sfx;
import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The game's sounds, each from its own file (PRD F14). One that can't be loaded, or hasn't been yet, isn't heard, and
 * nothing else changes. They load once the first screen has its drawings (Phase 30f): on a slow phone, a player who
 * sees a customer without a face waits for it, and decoding two dozen files would make them wait longer.
 */
public final class GameSounds implements Sfx, Disposable {

    private final Map<SoundId, Sound> sounds = new EnumMap<>(SoundId.class);
    private final Function<SoundId, Sound> files;
    private boolean disposed;

    public GameSounds() {
        this(id -> Gdx.audio.newSound(Gdx.files.internal(id.path())));
    }

    /** With these in place of the files: a test's. */
    GameSounds(Function<SoundId, Sound> files) {
        this.files = files;
    }

    /**
     * Loads them, in {@link SoundId}'s order.
     *
     * @param whenIdle runs what it's given once nothing waits to be drawn
     * @param post     hands it on to the render thread, where they're loaded and played
     */
    public void load(Executor whenIdle, Consumer<Runnable> post) {
        for (SoundId id : SoundId.values()) {
            whenIdle.execute(() -> post.accept(() -> load(id)));
        }
    }

    private void load(SoundId id) {
        if (disposed) {
            return;
        }
        try {
            sounds.put(id, files.apply(id));
        } catch (GdxRuntimeException e) {
            Gdx.app.error("BazaarBoss", "no sound for " + id, e);
        }
    }

    @Override
    public void play(SoundId sound, float pitch) {
        Sound loaded = sounds.get(sound);
        if (loaded != null) {
            loaded.play(sound.volume(), pitch, 0);
        }
    }

    @Override
    public void stopAll() {
        for (Sound sound : sounds.values()) {
            sound.stop();
        }
    }

    @Override
    public void dispose() {
        disposed = true;
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
        sounds.clear();
    }
}
