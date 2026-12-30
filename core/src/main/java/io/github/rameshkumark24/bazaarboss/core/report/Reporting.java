package io.github.rameshkumark24.bazaarboss.core.report;

import com.badlogic.gdx.Gdx;
import io.github.rameshkumark24.bazaarboss.core.app.Contact;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.AddressCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.io.IOException;

/**
 * Report a problem and Report this line (PRD F19), from the first tap to the phone's email app: the reason, the whole
 * message, then the app. Nothing leaves the phone until the player presses send there, and the game never hears whether
 * they did. Made again with the screens; a report being read when they are goes with its card, and nothing is lost.
 */
public final class Reporting {

    /** While the email app comes up, a second tap would open a second message over it. */
    static final long APP_OPENS_MS = 1_000L;

    private final Styles styles;
    private final PlatformServices platform;
    private final ModalQueue modals;
    private final String found;
    private final Runnable closed;
    private boolean opened;
    private long openedAtMs;

    /**
     * @param found what the loader found wrong at this launch, or null (LLD §4.3)
     * @param closed what a closed report does: the top screen shows its own card again, if it has one
     */
    public Reporting(Styles styles, PlatformServices platform, ModalQueue modals, String found, Runnable closed) {
        this.styles = styles;
        this.platform = platform;
        this.modals = modals;
        this.found = found;
        this.closed = closed;
    }

    /** Settings' row: why first (F19 AC1). */
    public void choose() {
        modals.show(ReportCards.reasons(styles, this::about, this::close));
        Gdx.graphics.requestRendering();
    }

    /** A report for this reason, every word of it on the card. */
    public void about(Report.Reason reason) {
        show(UiLine.REPORT, reason, null, null, false);
    }

    /** A long press on a line: it's filled in, with its ID (F19 AC4). */
    public void line(String lineId, String words) {
        show(UiLine.REPORT_LINE, Report.Reason.LINE, lineId, words, false);
    }

    private void show(String titleId, Report.Reason reason, String lineId, String words, boolean withCrashNote) {
        String note = newestCrashNote();
        Report report = new Report(reason, platform.versions(), Game.saveFormat()).found(found)
                .crashNote(withCrashNote ? note : null);
        if (lineId != null) {
            report.line(lineId, words);
        }
        modals.show(ReportCards.message(styles, titleId, report, withCrashNote,
                note == null ? null : () -> show(titleId, reason, lineId, words, !withCrashNote),
                () -> send(report, () -> show(titleId, reason, lineId, words, withCrashNote)), this::close));
        Gdx.graphics.requestRendering();
    }

    /** To the email app; with none, the address by itself, and closing that comes back to the message (F19 AC5). */
    private void send(Report report, Runnable again) {
        long now = System.nanoTime() / 1_000_000L;
        if (opened && now - openedAtMs < APP_OPENS_MS) {
            return;
        }
        opened = true;
        openedAtMs = now;
        platform.composeEmail(Contact.EMAIL, report.subject(), report.body(), () -> modals.show(
                AddressCard.of(styles, UiLine.NO_EMAIL_TITLE, UiLine.NO_EMAIL, Contact.EMAIL, again)));
    }

    /** The newest crash note, or null: with none there's nothing to tick (F19 AC3). */
    private String newestCrashNote() {
        try {
            return new CrashNotes(platform.filesDir()).newest();
        } catch (IOException e) {
            // A note that can't be read isn't offered; the report goes without it.
            Gdx.app.error("BazaarBoss", "couldn't read the crash note", e);
            return null;
        }
    }

    private void close() {
        modals.hide();
        closed.run();
        Gdx.graphics.requestRendering();
    }
}
