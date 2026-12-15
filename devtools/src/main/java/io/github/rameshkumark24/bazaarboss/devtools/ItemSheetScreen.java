package io.github.rameshkumark24.bazaarboss.devtools;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.rameshkumark24.bazaarboss.core.app.DevContext;
import io.github.rameshkumark24.bazaarboss.core.art.CanvasTextureData;
import io.github.rameshkumark24.bazaarboss.core.art.ItemKit;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleLab;
import java.util.ArrayList;
import java.util.List;

/**
 * The item sheet (Phase 15): every item in content, drawn by the item kit at the haggle's size and at a list
 * row's, each beside its name and art kit, so all 40 can be judged in one scroll. Drawn on the render thread
 * as the sheet opens: a dev screen's wait, never the game's.
 */
final class ItemSheetScreen extends DevScreen {

    /** The haggle's and the Inspect screen's drawing. */
    static final float LARGE = 72;
    /** A list row's drawing (DESIGN §2.7, component 11). */
    static final float SMALL = 40;

    private final List<Texture> textures = new ArrayList<>();

    ItemSheetScreen(DevContext game) {
        super(game, "Item sheet");
        body.add(wrapped("Every item at the haggle's size and a list row's, with its art kit.", Type.CAPTION,
                Palette.TEXT_MUTED)).growX().left().row();
        ContentPack pack = game.pack();
        for (String itemId : HaggleLab.itemIds(pack)) {
            String artKit = HaggleLab.itemArtKit(pack, itemId);
            Table row = new Table();
            row.add(picture(artKit, LARGE)).size(LARGE).left();
            row.add(picture(artKit, SMALL)).size(SMALL).left().padLeft(Space.S16);
            Table words = new Table();
            words.add(wrapped(Strings.text(HaggleLab.itemLineId(pack, itemId)), Type.LABEL, Palette.TEXT)).growX()
                    .left().row();
            words.add(wrapped(artKit, Type.CAPTION, Palette.TEXT_MUTED)).growX().left();
            row.add(words).growX().left().padLeft(Space.S16);
            body.add(row).growX().left().padTop(Space.S16).row();
        }
    }

    @Override
    void left() {
        for (Texture texture : textures) {
            texture.dispose();
        }
        textures.clear();
    }

    private Image picture(String artKit, float size) {
        int pixels = Math.round(size * styles.density);
        // Redraws itself after a lost context, as the game's drawings do (K15).
        Texture texture = new Texture(CanvasTextureData.of(() -> ItemKit.draw(artKit, pixels)));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        textures.add(texture);
        return new Image(new TextureRegionDrawable(texture));
    }
}
