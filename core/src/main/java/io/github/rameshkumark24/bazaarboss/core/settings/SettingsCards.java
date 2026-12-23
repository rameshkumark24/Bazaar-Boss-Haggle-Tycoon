package io.github.rameshkumark24.bazaarboss.core.settings;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.RowsCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.function.Consumer;

/** Settings' two choices, each a card of rows with the one in use bordered (F13, F16; Phase 22). */
final class SettingsCards {

    private SettingsCards() {
    }

    static ModalCard voice(Styles styles, Voice now, Consumer<Voice> choose, Runnable close) {
        Table rows = new Table();
        for (Voice voice : Voice.values()) {
            rows.add(new ListRow(styles, Strings.choice(voice.id()), null, () -> choose.accept(voice))
                    .selected(voice == now)).growX().row();
        }
        return RowsCard.of(styles, new ModalCard(styles, Strings.text(UiLine.VOICE)), rows, close);
    }

    static ModalCard textSize(Styles styles, TextSize now, Consumer<TextSize> choose, Runnable close) {
        Table rows = new Table();
        for (TextSize size : TextSize.values()) {
            rows.add(new ListRow(styles, Strings.choice(size.id), null, () -> choose.accept(size))
                    .selected(size == now)).growX().row();
        }
        return RowsCard.of(styles, new ModalCard(styles, Strings.text(UiLine.TEXT_SIZE)), rows, close);
    }
}
