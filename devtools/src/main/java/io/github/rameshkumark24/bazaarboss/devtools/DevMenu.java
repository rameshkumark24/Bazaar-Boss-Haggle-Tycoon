package io.github.rameshkumark24.bazaarboss.devtools;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.app.DevContext;
import io.github.rameshkumark24.bazaarboss.core.app.DevTools;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;

/**
 * The dev menu, opened by a long press on the cash (LLD §1): switch the voice characters speak in, as Settings
 * does (F13); open the text test, the haggle lab, the face sheet or the item sheet (Phase 15); play the golden
 * replays, printing their hashes; and crash the game, to see the note it leaves (F19; Phase 25). It says the render
 * time on the CPU, and logs it. Debug builds and the desktop window only, so its words are written here rather than in
 * strings.csv, which holds what players see.
 */
public final class DevMenu implements DevTools {

    @Override
    public void open(DevContext game) {
        Styles styles = game.styles();
        String frames = DevText.frameTime(game.frameTimes());
        Gdx.app.log("BazaarBoss", "dev menu: " + frames);
        // The choices scroll: at XL text on a 316 dp phone the card is taller than the screen, and the layer
        // keeps a card inside the safe area, so this row is the one that gives way. Only buttons scroll here:
        // wrapped text in a scroll pane inside the card lost its first letters to the clip.
        Table options = new Table();
        for (Voice voice : Voice.values()) {
            GameButton use = GameButton.labelled(styles, GameButton.Kind.SECONDARY, "Switch to " + DevText.name(voice))
                    .onTap(() -> game.useVoice(voice));
            use.setDisabled(voice == game.voice());
            options.add(use).growX().padBottom(Space.S8).row();
        }
        option(options, styles, "Open the text test", () -> game.show(new TextTestScreen(game), true));
        option(options, styles, "Open the haggle lab", () -> game.show(new LabScreen(game), true));
        option(options, styles, "Open the face sheet", () -> game.show(new FaceSheetScreen(game), true));
        option(options, styles, "Open the item sheet", () -> game.show(new ItemSheetScreen(game), true));
        option(options, styles, "Play the golden replays", () -> game.show(new ReplayScreen(game), true));
        option(options, styles, "Crash the game", () -> {
            throw new IllegalStateException("crashed from the dev menu");
        });
        ScrollPane scroll = new ScrollPane(options);
        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, true);
        ModalCard card = new ModalCard(styles, "Dev menu")
                .line("Characters speak " + DevText.name(game.voice()) + ".", Type.BODY, Palette.TEXT_MUTED)
                .line(frames, Type.BODY, Palette.TEXT_MUTED)
                .content(scroll)
                .action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, "Close").onTap(game::close))
                .onBack(game::close)
                .done();
        ModalLayer layer = new ModalLayer(styles);
        layer.show(card);
        game.show(new Overlay(game, layer), false);
    }

    private static void option(Table options, Styles styles, String label, Runnable open) {
        options.add(GameButton.labelled(styles, GameButton.Kind.SECONDARY, label).onTap(open)).growX()
                .padBottom(Space.S8).row();
    }

    /** What the hook logs, so a debug build shows the dev tools are plugged in. */
    public static String describe() {
        return "dev menu: a long press on the cash opens it";
    }

    /** The card's layer, kept inside the safe area as the screens are (DV-3). */
    private static final class Overlay extends WidgetGroup {
        private final DevContext game;
        private final ModalLayer layer;

        Overlay(DevContext game, ModalLayer layer) {
            this.game = game;
            this.layer = layer;
            setFillParent(true);
            addActor(layer);
        }

        @Override
        public void layout() {
            float d = game.styles().density;
            Insets insets = game.safeInsets();
            layer.setSafeArea(insets.left / d, insets.bottom / d, insets.right / d, insets.top / d);
            layer.setBounds(0, 0, getWidth(), getHeight());
            layer.validate();
        }
    }
}
