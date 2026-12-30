package io.github.rameshkumark24.bazaarboss.core.settings;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/** Start over's cards (PRD F17; DESIGN §7; Phase 25): it asks twice, and back is Cancel both times. */
public final class StartOverCards {

    private static final String SAFE = "safe";

    private StartOverCards() {
    }

    /** What would go. */
    public static ModalCard first(Styles styles, Runnable next, Runnable cancel) {
        return new ModalCard(styles, Strings.text(UiLine.START_OVER_TITLE))
                .line(Strings.text(UiLine.START_OVER_BODY), Type.BODY, Palette.TEXT)
                .action(button(styles, GameButton.Kind.TEXT, UiLine.CANCEL, cancel))
                .action(button(styles, GameButton.Kind.PRIMARY, UiLine.START_OVER, next))
                .onBack(cancel).done();
    }

    /**
     * That it can't be undone. Cancel stands where the first card's Start over stood, so a double tap there deletes
     * nothing.
     */
    public static ModalCard second(Styles styles, Runnable delete, Runnable cancel) {
        GameButton deletes = button(styles, GameButton.Kind.SECONDARY, UiLine.DELETE_MY_GAME, delete)
                .busySays(UiLine.DELETING);
        deletes.setName(ModalCard.ACTION);
        GameButton cancels = button(styles, GameButton.Kind.PRIMARY, UiLine.CANCEL, cancel);
        cancels.setName(SAFE);
        return new ModalCard(styles, Strings.text(UiLine.FOR_GOOD_TITLE))
                .line(Strings.text(UiLine.FOR_GOOD), Type.BODY, Palette.TEXT)
                .action(deletes).action(cancels).onBack(cancel).done();
    }

    /** The files are going: until the voice picker comes, the second card takes no taps, and back does nothing. */
    public static void deleting(ModalCard second) {
        ((GameButton) second.findActor(ModalCard.ACTION)).setBusy(true, true);
        ((GameButton) second.findActor(SAFE)).setBusy(true, false);
        second.onBack(null);
    }

    /** The phone kept a file (F17's failure): the game carries on with what's left. */
    public static ModalCard notDeleted(Styles styles, Runnable close) {
        return new ModalCard(styles, Strings.text(UiLine.NOT_DELETED_TITLE))
                .line(Strings.text(UiLine.NOT_DELETED), Type.BODY, Palette.TEXT)
                .action(button(styles, GameButton.Kind.PRIMARY, UiLine.CLOSE, close)).onBack(close).done();
    }

    private static GameButton button(Styles styles, GameButton.Kind kind, String lineId, Runnable onTap) {
        return GameButton.labelled(styles, kind, Strings.text(lineId)).onTap(onTap);
    }
}
