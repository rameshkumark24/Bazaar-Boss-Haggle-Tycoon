package io.github.rameshkumark24.bazaarboss.core.ui;

import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * No app on this phone took a hand-off (F16's and F19 AC5's failure; TRD §5.3): the address, to use on another device.
 * Settings and the newer-save block each wrote it out until the reports needed it too (Phase 25; LLD §5).
 */
public final class AddressCard {

    private AddressCard() {
    }

    /** Its title, why it's here, and the address. Close is back's choice too: nothing was sent or opened. */
    public static ModalCard of(Styles styles, String titleId, String bodyId, String address, Runnable close) {
        return new ModalCard(styles, Strings.text(titleId))
                .line(Strings.text(bodyId), Type.BODY, Palette.TEXT)
                .line(address, Type.LABEL, Palette.TEXT)
                .action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.CLOSE)).onTap(close))
                .onBack(close).done();
    }
}
