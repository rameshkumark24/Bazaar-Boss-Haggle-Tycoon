package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;

/**
 * The offers so far, oldest first, each with its reason (F2 AC2): what he asked or offered and said, what you
 * offered or asked and how it landed. Nothing here can name the walk-away price: the view has none (DR7).
 */
final class OfferHistory extends Table {

    private final Styles styles;

    OfferHistory(Styles styles) {
        this.styles = styles;
        top().left();
    }

    void show(HaggleView haggle) {
        clearChildren();
        boolean first = true;
        for (HaggleView.Line line : haggle.offers()) {
            String who = Strings.price(rowId(haggle, line.byPlayer()), line.price());
            String reason = Strings.price(haggle.aboutCustomer(line.reasonId()), line.price());
            if (!line.byPlayer()) {
                reason = "“" + reason + "”";
            }
            DfLabel why = new DfLabel(styles, reason, Type.BODY, Palette.TEXT_MUTED);
            why.setWrap(true, Align.left);
            add(new DfLabel(styles, who, Type.LABEL, Palette.TEXT)).left().padTop(first ? 0 : Space.ROW).row();
            add(why).growX().left().row();
            first = false;
        }
    }

    /** Whose price it was: "He asked" and "You offered" when buying; "He offered" and "You asked" when selling. */
    static String rowId(HaggleView haggle, boolean byPlayer) {
        if (byPlayer) {
            return haggle.buying() ? Strings.YOU_OFFERED : Strings.YOU_ASKED;
        }
        return haggle.aboutCustomer(haggle.buying() ? Strings.ASKED : Strings.OFFERED);
    }
}
