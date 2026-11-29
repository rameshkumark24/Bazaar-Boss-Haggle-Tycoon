package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;

/**
 * The game. For now it shows the type specimen, the proof of the baked fonts (Phase 6, checkpoint 5); the
 * haggle screen, the save and the shell arrive in checkpoint 6. The stage's units are dp.
 */
public class BazaarBossGame extends ApplicationAdapter {

    private final PlatformServices platform;
    private Fonts fonts;
    private Stage stage;

    public BazaarBossGame(PlatformServices platform) {
        this.platform = platform;
    }

    @Override
    public void create() {
        fonts = new Fonts(Gdx.files.internal("fonts"));
        ScreenViewport viewport = new ScreenViewport();
        viewport.setUnitsPerPixel(1f / platform.density());
        stage = new Stage(viewport);
        stage.addActor(TypeSpecimen.build(fonts, platform));
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void render() {
        ScreenUtils.clear(Palette.SURFACE);
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
        fonts.dispose();
    }
}
