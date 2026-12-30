package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.art.SackArt;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.day.SpecialView;

/**
 * "Today's special" on the stall (PRD F6 AC1, AC4; DR26; Phase 20a): its heading, and its row to tap: the visitor's
 * item or the lot's bag, what it is, and what a tap does. One that can't come now rests and says when it can.
 */
final class SpecialRow extends Table {

    SpecialRow(Styles styles, PlatformServices platform, SpecialView special, Runnable onTap) {
        add(new DfLabel(styles, Strings.text(UiLine.SPECIAL), Type.LABEL, Palette.TEXT)).left()
                .padBottom(Space.S8).row();
        ItemPicture picture = new ItemPicture(styles, platform, ItemPicture.ROW)
                .show(special.lot() ? SackArt.FULL : special.artKit());
        ListRow row = new ListRow(styles, picture, Strings.text(special.lineId()), Strings.text(captionId(special)),
                special.canClaim() ? onTap : null).voiced(special.lineId());
        add(special.canClaim() ? row : row.resting()).growX();
        align(Align.left);
    }

    /** What a tap brings, or when the special comes. */
    static String captionId(SpecialView special) {
        switch (special.when()) {
            case NOW:
                return special.lot() ? UiLine.SPECIAL_LOT : UiLine.SPECIAL_VISITOR;
            case IN_THE_MORNING:
                return UiLine.SPECIAL_MORNING;
            case NO_ROOM:
                return UiLine.SPECIAL_NO_ROOM;
            default:
                return UiLine.SPECIAL_TOMORROW;
        }
    }
}
