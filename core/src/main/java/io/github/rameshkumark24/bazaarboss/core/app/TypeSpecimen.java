package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * Every style of the type scale and the slice's icons, at the phone's text size: the proof for Phase 6's
 * checkpoint 5 (TD-36, TD-37, LLD U20). Its sample words are test content, not game text; the haggle screen
 * replaces it in checkpoint 6, and the text test screen proper arrives with devtools in Phase 8.
 */
final class TypeSpecimen {

    private TypeSpecimen() {
    }

    static Table build(Fonts fonts, PlatformServices platform) {
        float density = platform.density();
        TextSize size = TextSize.forFontScale(platform.fontScale());
        Table table = new Table();
        table.setFillParent(true);
        table.top().left().pad(16).padTop(56);
        String step = "Text size " + size + " at density " + density + ", font scale " + platform.fontScale();
        row(table, fonts, density, step, Type.CAPTION, size, Palette.TEXT_MUTED);
        row(table, fonts, density, "Walk-in seller", Type.TITLE, size, Palette.TEXT);
        row(table, fonts, density, "“Pure brass, sir. ₹800 only.”", Type.DISPLAY, size, Palette.TEXT);
        row(table, fonts, density, IndianNumberFormat.rupees(125_000) + "  −10%", Type.PRICE, size, Palette.TEXT);
        row(table, fonts, density, IndianNumberFormat.rupees(780), Type.TAG, size, Palette.TEXT);
        row(table, fonts, density, "Offer ₹340", Type.LABEL, size, Palette.TEXT);
        row(table, fonts, density, "Annoyed. You barely moved.", Type.BODY, size, Palette.TEXT);
        row(table, fonts, density, "3 left, Day 3", Type.CAPTION, size, Palette.TEXT_MUTED);
        row(table, fonts, density, "   ", Type.ICON, size, Palette.TEXT);
        return table;
    }

    private static void row(Table table, Fonts fonts, float density, String text, Type type, TextSize size, Color color) {
        table.add(new DfLabel(fonts, density, text, type, size, color)).left().padBottom(8).row();
    }
}
