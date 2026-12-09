package io.github.rameshkumark24.bazaarboss.devtools;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.DevContext;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.MoodFace;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.game.HaggleLab;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import java.util.List;

/**
 * The face sheet (Phase 11): each customer type's face in three moods, each with its mood word under it, as
 * the haggle screen draws them. A look belongs to a visit, never the personality (F3 AC4), so "Other faces"
 * draws every type again as another visit's customer.
 */
final class FaceSheetScreen extends DevScreen {

    /** Three across on a 316 dp screen, with room between. */
    static final float SIZE = 80;
    private static final String[] MOODS = {LineId.MOOD_PLEASED, LineId.MOOD_FIRM, LineId.MOOD_ANNOYED};

    private final ContentPack pack;
    private final DevFaces faces;
    private final Table sheet = new Table();
    private long firstSeed = 1;

    FaceSheetScreen(DevContext game) {
        super(game, "Face sheet");
        pack = game.pack();
        faces = new DevFaces(styles.density);
        body.add(wrapped("Each customer type in three moods. A face comes from the visit, so other visits look"
                + " different.", Type.CAPTION, Palette.TEXT_MUTED)).growX().left().row();
        body.add(GameButton.labelled(styles, GameButton.Kind.SECONDARY, "Other faces").onTap(this::next)).left()
                .padTop(Space.S8).row();
        body.add(sheet).growX().left().row();
        draw();
    }

    @Override
    void left() {
        faces.dispose();
    }

    private void next() {
        firstSeed += HaggleLab.typeIds(pack).size();
        draw();
    }

    private void draw() {
        sheet.clearChildren();
        // The images just cleared were the only ones showing these textures.
        faces.dispose();
        sheet.top().left();
        List<String> types = HaggleLab.typeIds(pack);
        for (int i = 0; i < types.size(); i++) {
            String type = types.get(i);
            long seed = firstSeed + i;
            // The honest habit takes the first price: the opening view is all the sheet needs.
            HaggleView customer = HaggleLab.play(pack, type, HaggleLab.theySell(pack, type),
                    HaggleLab.itemIds(pack).get(0), "honest", seed).opening();
            sheet.add(wrapped(Strings.text(customer.customerLineId()) + ", " + HaggleLab.personalityOf(pack, type)
                    + ", visit " + seed, Type.LABEL, Palette.TEXT)).colspan(MOODS.length).growX().left()
                    .padTop(Space.S16).row();
            for (String mood : MOODS) {
                Table one = new Table();
                Image face = new Image(new TextureRegionDrawable(faces.face(seed, customer.customerIsWoman(),
                        MoodFace.moodOf(mood), SIZE)));
                one.add(face).size(SIZE).row();
                DfLabel word = new DfLabel(styles, Strings.text(customer.aboutCustomer(mood)), Type.CAPTION,
                        Palette.TEXT_MUTED);
                // Left-aligned, as all text is but a button's (DESIGN §10, 4).
                word.setWrap(true, Align.left);
                one.add(word).width(SIZE).left().padTop(Space.S4);
                sheet.add(one).expandX().left().top().padTop(Space.S8);
            }
            sheet.row();
        }
    }
}
