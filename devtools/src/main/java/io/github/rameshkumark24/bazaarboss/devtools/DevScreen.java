package io.github.rameshkumark24.bazaarboss.devtools;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.DevContext;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * A dev screen over the whole game: its title and Close at the top, and a body that scrolls, inside the safe
 * area (DV-3). The text test, the haggle lab and the face sheet; extracted when the third came (LLD §5).
 */
abstract class DevScreen extends WidgetGroup {

    final DevContext game;
    final Styles styles;
    /** What the screen shows, top left, under its title. */
    final Table body = new Table();
    private final Table top = new Table();
    private final ScrollPane scroll;

    DevScreen(DevContext game, String title) {
        this.game = game;
        this.styles = game.styles();
        setFillParent(true);
        // A screen title that isn't speech: Roboto, not Rozha One (DESIGN §2.2).
        top.add(new DfLabel(styles, title, Type.TITLE, Palette.TEXT)).left().expandX();
        top.add(GameButton.labelled(styles, GameButton.Kind.SECONDARY, "Close").onTap(game::close)).right();
        body.top().left();
        scroll = new ScrollPane(body);
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        addActor(top);
        addActor(scroll);
    }

    @Override
    public void layout() {
        float d = styles.density;
        Insets insets = game.safeInsets();
        float left = insets.left / d + Space.SIDE;
        float right = insets.right / d + Space.SIDE;
        float width = getWidth() - left - right;
        float topHeight = top.getPrefHeight();
        top.setBounds(left, getHeight() - insets.top / d - Space.S16 - topHeight, width, topHeight);
        float bottom = insets.bottom / d + Space.S16;
        scroll.setBounds(left, bottom, width, Math.max(0, top.getY() - Space.S16 - bottom));
        top.validate();
        scroll.validate();
    }

    /** Off the stage: closed, or the game's screens built again. Free what the screen drew for itself. */
    void left() {
    }

    @Override
    protected void setStage(Stage stage) {
        super.setStage(stage);
        if (stage == null) {
            left();
        }
    }

    DfLabel wrapped(String text, Type type, Color color) {
        DfLabel label = new DfLabel(styles, text, type, color);
        label.setWrap(true, Align.left);
        return label;
    }
}
