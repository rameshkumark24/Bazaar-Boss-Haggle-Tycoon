package io.github.rameshkumark24.bazaarboss.core.report;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.app.Contact;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.RowsCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import java.util.function.Consumer;

/** A report's two cards (PRD F19; APP-FLOW §1.8): why the player writes, then every word that would be sent. */
final class ReportCards {

    private ReportCards() {
    }

    /** The reasons this version has (F19 AC1). */
    static ModalCard reasons(Styles styles, Consumer<Report.Reason> choose, Runnable close) {
        Table rows = new Table();
        for (Report.Reason reason : Report.Reason.values()) {
            rows.add(new ListRow(styles, Strings.text(reason.lineId), null, () -> choose.accept(reason))).growX().row();
        }
        ModalCard card = new ModalCard(styles, Strings.text(UiLine.REPORT))
                .line(Strings.text(UiLine.REPORT_WHICH), Type.BODY, Palette.TEXT_MUTED);
        return RowsCard.of(styles, card, rows, close);
    }

    /**
     * The whole message before the email app opens (F19 AC2), with our address beside it whatever happens next: an
     * email app with no account loses a report, and the game isn't told (HO-1; AC5). It stays up after Send report, so
     * the player comes back to both.
     *
     * @param onCrashNote puts the crash note in or takes it out, or null when the game has never crashed (AC3)
     */
    static ModalCard message(Styles styles, String titleId, Report report, boolean withCrashNote, Runnable onCrashNote,
            Runnable send, Runnable close) {
        ModalCard card = new ModalCard(styles, Strings.text(titleId))
                .line(Strings.text(UiLine.REPORT_HOW), Type.BODY, Palette.TEXT)
                .line(Contact.EMAIL, Type.LABEL, Palette.TEXT);
        if (onCrashNote != null) {
            card.content(new ListRow(styles, Strings.text(UiLine.CRASH_NOTE),
                    Strings.text(withCrashNote ? UiLine.CRASH_NOTE_ON : UiLine.CRASH_NOTE_OFF), onCrashNote)
                    .selected(withCrashNote));
        }
        card.line(Strings.text(UiLine.REPORT_MESSAGE), Type.LABEL, Palette.TEXT)
                .lines(report.subject() + "\n" + report.body(), Type.CAPTION, Palette.TEXT_MUTED);
        return card.action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CLOSE)).onTap(close))
                .action(GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.SEND_REPORT))
                        .onTap(send))
                .onBack(close).done();
    }
}
