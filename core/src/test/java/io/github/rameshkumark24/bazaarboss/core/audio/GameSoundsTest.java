package io.github.rameshkumark24.bazaarboss.core.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.audio.Sound;
import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** When the sounds load: after the first screen's drawings, what a launch needs first, first (Phase 30f). */
class GameSoundsTest {

    private final List<Runnable> idle = new ArrayList<>();
    private final List<Runnable> posted = new ArrayList<>();
    private final List<SoundId> loaded = new ArrayList<>();
    private final List<String> played = new ArrayList<>();
    private final GameSounds sounds = new GameSounds(this::file);

    @Test
    void theyWaitForTheDrawings_thenLoadInTheirOrder_onTheRenderThread() {
        sounds.load(idle::add, posted::add);
        sounds.play(SoundId.OFFER, 1);
        assertEquals(Collections.emptyList(), loaded, "the first screen's drawings come first");
        idle.forEach(Runnable::run);
        assertEquals(Collections.emptyList(), loaded, "the worker only says when");
        posted.get(0).run();
        sounds.play(SoundId.OFFER, 1);
        sounds.play(SoundId.SHOP, 1);
        assertEquals(Collections.singletonList("OFFER play"), played, "one that isn't there yet isn't heard");
        posted.subList(1, posted.size()).forEach(Runnable::run);
        assertEquals(Arrays.asList(SoundId.values()), loaded);
        assertTrue(SoundId.SHOP.ordinal() > SoundId.DEAL.ordinal(), "a haggle can be the first thing a launch shows");
    }

    /** The app closed while they were still to load: nothing is loaded for nobody. */
    @Test
    void afterTheAppHasGone_noneLoads() {
        sounds.load(Runnable::run, posted::add);
        posted.get(0).run();
        sounds.dispose();
        posted.get(1).run();
        assertEquals(Collections.singletonList(SoundId.values()[0]), loaded);
        assertEquals(Collections.singletonList("OFFER dispose"), played);
    }

    private Sound file(SoundId id) {
        loaded.add(id);
        return (Sound) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Sound.class},
                (proxy, method, args) -> {
                    played.add(id + " " + method.getName());
                    return method.getReturnType() == long.class ? (Object) 1L : null;
                });
    }
}
