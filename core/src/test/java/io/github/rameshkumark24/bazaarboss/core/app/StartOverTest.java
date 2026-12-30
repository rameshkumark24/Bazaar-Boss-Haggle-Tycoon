package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter.Kind;
import io.github.rameshkumark24.bazaarboss.core.persist.Settings;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Start over in the whole app (PRD F17; APP-FLOW row 9): it asks twice, then the voice picker, as on a new install. */
class StartOverTest {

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
        Content.useVoice(Voice.ENGLISH);
    }

    /** F17 AC1: twice, and it says it can't be undone. Cancel and back leave everything as it was. */
    @Test
    void itAsksTwice_andCancelOrBackKeepsTheGame() throws IOException {
        toSettings();
        byte[] before = Files.readAllBytes(save().toPath());
        tap(UiLine.START_OVER);
        app.says(UiLine.START_OVER_BODY);
        app.back();
        assertFalse(app.cardUp());
        tap(UiLine.START_OVER);
        tap(UiLine.START_OVER);
        app.says(UiLine.FOR_GOOD_TITLE);
        tap(UiLine.CANCEL);
        assertFalse(app.cardUp());
        assertEquals(Kind.SETTINGS, app.top());
        app.back();
        assertEquals(Kind.STALL, app.top());
        assertEquals(new String(before, "UTF-8"), new String(Files.readAllBytes(save().toPath()), "UTF-8"));
    }

    /**
     * Delete my game rests for its first second. At XL text on a narrow phone it stands where the first card's Start
     * over did, so a double tap there would have deleted the game.
     */
    @Test
    void aDoubleTap_deletesNothing() {
        toSettings();
        tap(UiLine.START_OVER);
        tap(UiLine.START_OVER);
        tap(UiLine.DELETE_MY_GAME);
        app.time(Motion.DELETE_RESTS / 2);
        tap(UiLine.DELETE_MY_GAME);
        app.says(UiLine.FOR_GOOD_TITLE);
        assertEquals(Kind.SETTINGS, app.top());
        assertTrue(save().isFile());
        app.time(Motion.DELETE_RESTS);
        tap(UiLine.DELETE_MY_GAME);
        assertEquals(Kind.VOICE_PICKER, app.top());
    }

    /** F17 AC2, AC3: nothing is left, the settings neither, and the picker comes at once; the next launch agrees. */
    @Test
    void deleted_theVoicePickerAtOnce_andNothingIsLeft() throws IOException {
        toSettings();
        app.settings().setSound(false);
        app.settings().chooseVoice(Voice.TANGLISH);
        app.settings().chooseTextSize(TextSize.L);
        for (String other : new String[] {"files/crash/crash-1.txt", "files/save/broken/game.json",
                "files/save/bak1.json", "cache/share/deal-card-1.png"}) {
            File file = new File(folder, other);
            Files.createDirectories(file.getParentFile().toPath());
            Files.write(file.toPath(), new byte[] {1});
        }
        startOver();
        assertEquals(Kind.VOICE_PICKER, app.top());
        assertFalse(app.cardUp());
        assertNull(app.flows(), "no game until a voice is tapped");
        assertEquals(0, new File(folder, "files").list().length, "the save, its backups and the crash notes");
        assertEquals(0, new File(folder, "cache").list().length, "the shared cards");
        assertFresh(app.settings().now());
        app.launch();
        assertEquals(Kind.VOICE_PICKER, app.top());
        assertFresh(app.settings().now());
    }

    /** F1 AC5: the voice tapped again, a new game begins, and it's the one a relaunch finds. */
    @Test
    void theNextGame_isAsNewAsAnyFirst() {
        toSettings();
        startOver();
        app.tap(Strings.choice(Voice.HINGLISH.id()));
        assertEquals(Kind.HAGGLE, app.top());
        assertEquals(Voice.HINGLISH, app.settings().now().voice());
        app.launch();
        assertEquals(Kind.HAGGLE, app.top());
        assertTrue(app.flows().haggle.active());
    }

    /** LC-4: what the old game still had to save, or saves later, never comes back. */
    @Test
    void aMoveJustBefore_andAnOldFlowAfterwards_changeNothing() {
        toSettings();
        Flows old = app.flows();
        tap(UiLine.START_OVER);
        tap(UiLine.START_OVER);
        app.time(Motion.DELETE_RESTS);
        old.stall.serve(old.stall.shown().waiting().get(0).visitId(), null);
        tap(UiLine.DELETE_MY_GAME);
        old.haggle.accept(null);
        app.settle();
        app.launch();
        assertEquals(Kind.VOICE_PICKER, app.top());
    }

    /** F17's failure: the phone keeps a file, so the card says so, over the game as it still stands. */
    @Test
    void whatThePhoneKeeps_isSaid_andTheGameCarriesOn() throws IOException {
        toSettings();
        File kept = new File(folder, "files/crash/crash-1.txt");
        Files.createDirectories(kept.getParentFile().toPath());
        // Windows, where these tests run, won't delete a file that's open.
        try (RandomAccessFile open = new RandomAccessFile(kept, "rw")) {
            open.write(1);
            startOver();
        }
        assertEquals(Kind.STALL, app.top());
        app.says(UiLine.NOT_DELETED);
        tap(UiLine.CLOSE);
        assertFalse(app.cardUp());
        assertTrue(save().isFile());
        app.rebuild();
        assertFalse(app.cardUp(), "said once");
    }

    private void toSettings() {
        app.holding(Saves.stall()).launch();
        tap(UiLine.SETTINGS);
    }

    private void startOver() {
        tap(UiLine.START_OVER);
        tap(UiLine.START_OVER);
        app.time(Motion.DELETE_RESTS);
        tap(UiLine.DELETE_MY_GAME);
    }

    private static void assertFresh(Settings now) {
        assertFalse(now.voiceChosen());
        assertEquals(Settings.FRESH.voice(), now.voice());
        assertTrue(now.soundOn());
        assertNull(now.textSize());
    }

    private File save() {
        return new File(app.phone().filesDir(), "save/game.json");
    }

    private void tap(String lineId) {
        app.tap(Strings.text(lineId));
    }
}
