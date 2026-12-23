package io.github.rameshkumark24.bazaarboss.core.settings;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.ListMiddle;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * Credits & licences (F16 AC3; Phase 22), from Settings: each font, icon set and library with its licence and whose it
 * is, then each licence whole. One long list, so it draws only the paragraphs in view (LLD §6 row 6). Nothing on it is
 * tapped but the back arrow, which goes to Settings as back does.
 */
public final class CreditsScreen extends ScreenFrame implements ScreenRouter.Screen {

    /** @param back what the arrow does: one level up, as back does */
    public CreditsScreen(Styles styles, Credits credits, Runnable back) {
        super(styles);
        top.add(GameButton.icon(styles, Icons.BACK, Strings.text(UiLine.BACK)).onTap(back)).left();
        top.add(line(Strings.text(UiLine.CREDITS), Type.TITLE, Palette.TEXT)).growX().padLeft(Space.S8);

        Table list = new Table();
        list.top().left();
        float gap = 0;
        for (Credits.Entry entry : credits.entries) {
            list.add(line(entry.name, Type.LABEL, Palette.TEXT)).growX().padTop(gap).row();
            list.add(line(entry.licence, Type.CAPTION, Palette.TEXT)).growX().padTop(Space.S4).row();
            list.add(line(entry.by, Type.CAPTION, Palette.TEXT_MUTED)).growX().padTop(Space.S4).row();
            gap = Space.S16;
        }
        for (Credits.Text text : credits.texts) {
            list.add(line(text.title, Type.TITLE, Palette.TEXT)).growX().padTop(Space.S32).row();
            for (String paragraph : text.paragraphs) {
                list.add(line(paragraph, Type.CAPTION, Palette.TEXT_MUTED)).growX().padTop(Space.S8).row();
            }
        }
        Table middle = new ListMiddle(list);
        middle.top().left();
        middle.add(list).growX().padTop(Space.S8).padBottom(Space.S32).row();
        middle(middle);
        panel.setVisible(false);
    }

    private DfLabel line(String text, Type type, Color colour) {
        DfLabel label = new DfLabel(styles, text, type, colour);
        label.setWrap(true, Align.left);
        return label;
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.CREDITS;
    }

    /** Nothing goes over it. */
    @Override
    public void shown() {
    }
}
