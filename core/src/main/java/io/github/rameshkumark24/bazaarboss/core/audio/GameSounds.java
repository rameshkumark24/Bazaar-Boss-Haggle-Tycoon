package io.github.rameshkumark24.bazaarboss.core.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.GdxRuntimeException;
import io.github.rameshkumark24.bazaarboss.core.platform.Sfx;
import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import java.util.EnumMap;
import java.util.Map;

/**
 * The game's sounds, through libGDX (PRD F14): all loaded as the game starts, so the first one plays at once. A phone
 * that can't load one plays the game without it: a sound is never worth a crash.
 */
public final class GameSounds implements Sfx, Disposable {

    private final Map<SoundId, Sound> sounds = new EnumMap<>(SoundId.class);

    public GameSounds() {
        for (SoundId id : SoundId.values()) {
            try {
                sounds.put(id, Gdx.audio.newSound(Gdx.files.internal(id.path())));
            } catch (GdxRuntimeException e) {
                Gdx.app.error("BazaarBoss", "no sound for " + id, e);
            }
        }
    }

    @Override
    public void play(SoundId sound) {
        Sound loaded = sounds.get(sound);
        if (loaded != null) {
            loaded.play(sound.volume());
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
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
        sounds.clear();
    }
}
