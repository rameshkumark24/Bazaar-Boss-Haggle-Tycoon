package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;

/**
 * The game. For now it shows the component specimen, the proof of Phase 6's checkpoint 6b; the haggle screen,
 * the save and the shell arrive in 6c. The stage's units are dp. A font or display size change rebuilds the
 * styles and the screen without a new activity (LC-2).
 */
public class BazaarBossGame extends ApplicationAdapter {

    private final PlatformServices platform;
    private Fonts fonts;
    private Styles styles;
    private Stage stage;
    private ComponentSpecimen specimen;

    public BazaarBossGame(PlatformServices platform) {
        this.platform = platform;
    }

    @Override
    public void create() {
        fonts = new Fonts(Gdx.files.internal("fonts"));
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        platform.onConfigChange(this::rebuild);
        rebuild();
    }

    /** Styles for today's density and font scale, and the screen built with them. */
    private void rebuild() {
        if (styles != null) {
            styles.dispose();
        }
        styles = new Styles(fonts, platform.density(), TextSize.forFontScale(platform.fontScale()));
        ((ScreenViewport) stage.getViewport()).setUnitsPerPixel(1f / styles.density);
        stage.getViewport().update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        stage.clear();
        specimen = new ComponentSpecimen(styles);
        stage.addActor(specimen);
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void render() {
        specimen.setInsets(platform.safeInsets());
        ScreenUtils.clear(Palette.SURFACE);
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
        styles.dispose();
        fonts.dispose();
    }
}
