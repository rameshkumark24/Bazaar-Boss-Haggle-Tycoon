package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

/**
 * A row's or a tile's tap, and its pressed look. libGDX keeps the look for 0.1 s after a quick tap and asks for no
 * frame when that ends; drawing on demand, it would stay until something else drew (BUILD-PLAN K24). So while the
 * look outlives the finger, whatever draws it gets another frame.
 */
public class TapListener extends ClickListener {

    private final Runnable onTap;

    public TapListener(Runnable onTap) {
        this.onTap = onTap;
    }

    @Override
    public void clicked(InputEvent event, float x, float y) {
        onTap.run();
    }

    @Override
    public boolean isVisualPressed() {
        boolean looksPressed = super.isVisualPressed();
        if (looksPressed && !isPressed()) {
            askForAFrame();
        }
        return looksPressed;
    }

    void askForAFrame() {
        Gdx.graphics.requestRendering();
    }
}
