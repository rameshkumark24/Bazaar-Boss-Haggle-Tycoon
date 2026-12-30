package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter.Kind;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Report a problem in the whole app (PRD F19; APP-FLOW §1.8): each way in, every word shown first, and every way out. */
class ReportingTest {

    @TempDir
    File folder;

    private WholeApp app;

    @BeforeEach
    void aPhone() {
        Content.useVoice(Voice.ENGLISH);
        app = new WholeApp(folder);
    }

    @AfterEach
    void afterwards() {
        app.close();
    }

    /** F19 AC1, AC2: the reason, then every word, then the email app gets exactly those. */
    @Test
    void fromSettings_everyWordShows_andTheEmailIsThoseWords() {
        toTheReasons();
        app.says(UiLine.REPORT_WHICH);
        tap(UiLine.REASON_BUG);
        assertTrue(app.phone().emails.isEmpty(), "nothing is sent yet");
        List<String> shown = app.cardWords();
        assertTrue(shown.contains(Contact.EMAIL), "our address, whatever the email app does (HO-1)");
        assertFalse(shown.contains(Strings.text(UiLine.CRASH_NOTE)), "it never crashed (AC3)");
        tap(UiLine.SEND_REPORT);
        assertEquals(1, app.phone().emails.size());
        String email = app.phone().emails.get(0);
        assertTrue(email.startsWith(Contact.EMAIL + "\nBazaar Boss: a bug\n\nReason: a bug\n"), email);
        for (String line : email.split("\n")) {
            assertTrue(line.isEmpty() || shown.contains(line), "sent, but not shown: " + line);
        }
    }

    /** An email app with no account loses the report and never says so, so the words and the address stay. */
    @Test
    void afterSending_theMessageIsStillThere_andClosingItIsSettings() {
        toTheReasons();
        tap(UiLine.REASON_BUG);
        tap(UiLine.SEND_REPORT);
        app.says(UiLine.REPORT_HOW);
        tap(UiLine.CLOSE);
        assertFalse(app.cardUp());
        assertEquals(Kind.SETTINGS, app.top());
    }

    @Test
    void backClosesEachCard_andSendsNothing() {
        toTheReasons();
        app.back();
        assertFalse(app.cardUp());
        tap(UiLine.REPORT);
        tap(UiLine.REASON_LOST);
        app.back();
        assertFalse(app.cardUp());
        assertEquals(Kind.SETTINGS, app.top());
        assertTrue(app.phone().emails.isEmpty());
    }

    /** F19 AC5: no email app, so the address by itself; closing it comes back to the message. */
    @Test
    void noEmailApp_showsTheAddress_thenTheMessageAgain() {
        app.phone().noApp = true;
        toTheReasons();
        tap(UiLine.REASON_BUG);
        tap(UiLine.SEND_REPORT);
        app.says(UiLine.NO_EMAIL_TITLE);
        assertTrue(app.cardWords().contains(Contact.EMAIL));
        tap(UiLine.CLOSE);
        app.says(UiLine.REPORT_HOW);
    }

    /** F19 AC3: the crash note is offered, left out until it's ticked, and readable before it's sent. */
    @Test
    void theCrashNote_isLeftOutUntilTicked() throws IOException {
        File note = new File(app.phone().filesDir(), "crash/crash-1.txt");
        Files.createDirectories(note.getParentFile().toPath());
        Files.write(note.toPath(), "Time: 5 (UTC ms)\njava.lang.Error: gone\n  at A.b(A.java:1)\n"
                .getBytes(StandardCharsets.UTF_8));
        toTheReasons();
        tap(UiLine.REASON_BUG);
        app.says(UiLine.CRASH_NOTE_OFF);
        assertFalse(app.cardWords().contains("java.lang.Error: gone"));
        tap(UiLine.CRASH_NOTE);
        app.says(UiLine.CRASH_NOTE_ON);
        assertTrue(app.cardWords().contains("java.lang.Error: gone"));
        tap(UiLine.CRASH_NOTE);
        app.says(UiLine.CRASH_NOTE_OFF);
        tap(UiLine.CRASH_NOTE);
        tap(UiLine.SEND_REPORT);
        assertTrue(app.phone().emails.get(0).contains("java.lang.Error: gone\n  at A.b(A.java:1)"),
                app.phone().emails.get(0));
    }

    /** TRD §4.10 step 3: no copy could be read, so the card offers the report, already at lost progress. */
    @Test
    void fromTheCardThatSaysNothingCouldBeRead_itOpensAtLostProgress() {
        app.holding("not a save".getBytes(StandardCharsets.UTF_8)).launch();
        app.says(UiLine.UNREADABLE);
        tap(UiLine.REPORT);
        List<String> shown = app.cardWords();
        assertTrue(shown.contains("Reason: lost progress"), shown.toString());
        assertTrue(shown.stream().anyMatch(line -> line.startsWith("The load found: ")), shown.toString());
        app.back();
        assertFalse(app.cardUp(), "the card that led here is done with");
        assertEquals(Kind.HAGGLE, app.top());
        assertTrue(app.flows().haggle.active(), "the new game's first seller waits");
    }

    private void toTheReasons() {
        app.holding(Saves.stall()).launch();
        tap(UiLine.SETTINGS);
        tap(UiLine.REPORT);
    }

    private void tap(String lineId) {
        app.tap(Strings.text(lineId));
    }
}
