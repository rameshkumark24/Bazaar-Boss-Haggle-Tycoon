package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter.Kind;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * APP-FLOW §1.7, row for row (Phase 23): the rows are read from the document itself, and back is pressed on each one's
 * real screen. A row with no check here fails, a check with no row fails, and so does a screen back was never pressed on.
 */
class BackTableTest {

    @TempDir
    File folder;

    private WholeApp app;
    /** The screens back has been pressed on. */
    private final Set<Kind> pressedOn = EnumSet.noneOf(Kind.class);

    @BeforeEach
    void aPhone() {
        Content.useVoice(Voice.ENGLISH);
        app = new WholeApp(folder);
    }

    @AfterEach
    void afterwards() {
        app.close();
    }

    @Test
    void everyRow_isWhatBackDoes_onEveryScreen() {
        Map<String, Runnable> checks = new LinkedHashMap<>();
        checks.put("Voice picker (first launch)", this::theVoicePicker);
        checks.put("First haggle (before the stall exists)", this::theFirstHaggle);
        checks.put("Stall", this::theStall);
        checks.put("Haggle", this::aHaggle);
        checks.put("Inspect", this::inspect);
        checks.put("Auction, during the peek or bidding", this::theAuction);
        checks.put("Auction, after the hammer", this::theHammer);
        checks.put("Reveal", this::theReveal);
        checks.put("Sort", this::sort);
        checks.put("Godown", this::theGodown);
        checks.put("Day end (kanakku)", this::theKanakku);
        checks.put("Settings, and its sub-pages", this::settings);
        checks.put("Any modal", this::anyCard);
        checks.put("Start over's cards (Phase 25)", this::startingOver);
        checks.put("Newer-save block", this::theNewerSave);
        checks.put("Pause", this::pause);
        checks.put("Window too small (split screen; Phase 23a)", this::theSmallWindow);

        assertEquals(rows(), new ArrayList<>(checks.keySet()), "APP-FLOW §1.7's rows, in order");
        checks.values().forEach(Runnable::run);
        assertEquals(EnumSet.allOf(Kind.class), pressedOn, "every screen the router can hold");
    }

    private void theVoicePicker() {
        app.launch();
        int before = app.exits();
        press(Kind.VOICE_PICKER);
        assertEquals(before + 1, app.exits(), "it leaves the app");
        assertFalse(app.cardUp(), "with no question");
    }

    private void theFirstHaggle() {
        app.launch();
        app.tap(Strings.choice(Voice.ENGLISH.id()));
        press(Kind.HAGGLE);
        assertPaused();
    }

    private void theStall() {
        app.holding(Saves.stall()).launch();
        int before = app.exits();
        press(Kind.STALL);
        app.says(UiLine.LEAVE_TITLE);
        app.back();
        assertFalse(app.cardUp(), "back on the question is Stay");
        assertEquals(before, app.exits(), "back alone never leaves");
        press(Kind.STALL);
        app.tap(Strings.text(UiLine.LEAVE_GAME));
        assertEquals(before + 1, app.exits());
    }

    private void aHaggle() {
        app.holding(Saves.haggle()).launch();
        press(Kind.HAGGLE);
        assertPaused();
    }

    /** From the haggle, from Sort and from the godown: each time, back to where it was opened. */
    private void inspect() {
        app.holding(Saves.haggle()).launch();
        app.tap(Strings.text(UiLine.INSPECT));
        press(Kind.INSPECT);
        assertEquals(Kind.HAGGLE, app.top());
        assertFalse(app.cardUp());

        app.holding(Saves.sort()).launch();
        app.flows().sort.frame(1);
        app.flows().sort.inspect(app.flows().sort.shown().items().get(0).id());
        press(Kind.ITEM);
        assertEquals(Kind.SORT, app.top());

        app.holding(Saves.stall()).launch();
        app.flows().stall.goToGodown();
        app.flows().godown.choose(app.flows().godown.shown().godown().items().get(0));
        app.flows().godown.inspect();
        press(Kind.ITEM);
        assertEquals(Kind.GODOWN, app.top());
    }

    /** "Leave the auction?", the auction paused under it: in the peek, and once bidding is open. */
    private void theAuction() {
        for (byte[] save : new byte[][] {Saves.peek(), Saves.bidding()}) {
            app.holding(save).launch();
            app.says(UiLine.PAUSED);
            app.back();
            assertTrue(app.flows().auction.running(), "a restart comes back paused, and back on Pause is Resume");
            press(Kind.AUCTION);
            app.says(UiLine.LEAVE_AUCTION_TITLE);
            assertFalse(app.flows().auction.running());
            assertEquals(Kind.AUCTION, app.top());
            app.back();
            assertFalse(app.cardUp(), "back on the question is Stay");
            assertTrue(app.flows().auction.running());
        }
    }

    private void theHammer() {
        app.holding(Saves.lostLot()).launch();
        press(Kind.AUCTION);
        assertEquals(Kind.STALL, app.top());
        assertFalse(app.cardUp());

        app.holding(Saves.wonLot()).launch();
        press(Kind.AUCTION);
        assertEquals(Kind.REVEAL, app.top(), "the bag is owed");
    }

    private void theReveal() {
        app.holding(Saves.halfRevealed()).launch();
        assertFalse(app.flows().reveal.shown().allOut());
        press(Kind.REVEAL);
        assertEquals(Kind.REVEAL, app.top(), "hurried, not left");
        assertTrue(app.flows().reveal.shown().allOut(), "every item at once");
    }

    /** Whatever was marked for scrap is kept. */
    private void sort() {
        app.holding(Saves.sort()).launch();
        app.flows().sort.frame(1);
        int items = app.flows().sort.shown().items().size();
        app.flows().sort.toggle(app.flows().sort.shown().items().get(0).id());
        press(Kind.SORT);
        assertEquals(Kind.STALL, app.top());
        assertEquals(items, app.flows().stall.shown().held(), "everything is kept");
    }

    private void theGodown() {
        app.holding(Saves.stall()).launch();
        app.flows().stall.goToGodown();
        press(Kind.GODOWN);
        assertEquals(Kind.STALL, app.top());
    }

    private void theKanakku() {
        app.holding(Saves.kanakku()).launch();
        press(Kind.KANAKKU);
        assertEquals(Kind.STALL, app.top());
        assertTrue(app.flows().stall.shown().evening(), "the day stays finished");
    }

    /** Credits, then Settings, then the screen it was opened from: a haggle still paused, or the stall. */
    private void settings() {
        app.holding(Saves.haggle()).launch();
        app.back();
        app.tap(Strings.text(UiLine.SETTINGS));
        app.tap(Strings.text(UiLine.CREDITS));
        press(Kind.CREDITS);
        press(Kind.SETTINGS);
        assertEquals(Kind.HAGGLE, app.top());
        assertPaused();

        app.holding(Saves.stall()).launch();
        app.tap(Strings.text(UiLine.SETTINGS));
        press(Kind.SETTINGS);
        assertEquals(Kind.STALL, app.top());
        assertFalse(app.cardUp());
    }

    /** Continue on a result, Cancel on a confirmation, Close on a preview: never what can't be undone. */
    private void anyCard() {
        app.holding(Saves.dealResult()).launch();
        app.back();
        assertFalse(app.cardUp(), "Continue");
        assertEquals(Kind.STALL, app.top());

        app.holding(Saves.sort()).launch();
        app.flows().sort.frame(1);
        int items = app.flows().sort.shown().items().size();
        app.flows().sort.toggle(app.flows().sort.shown().items().get(0).id());
        app.flows().sort.askScrap();
        assertTrue(app.cardUp());
        app.back();
        assertFalse(app.cardUp(), "Cancel");
        assertEquals(Kind.SORT, app.top());
        assertEquals(items, app.flows().sort.shown().items().size());

        app.holding(Saves.stall()).launch();
        app.tap(Strings.text(UiLine.SETTINGS));
        app.tap(Strings.text(UiLine.SHARE_STATS));
        assertTrue(app.cardUp());
        app.back();
        assertFalse(app.cardUp(), "Close");
        assertEquals(Kind.SETTINGS, app.top());
        assertTrue(app.phone().texts.isEmpty(), "nothing sent");
    }

    /** Cancel on both cards. Once the files are going, back does nothing: the card stays until the voice picker. */
    private void startingOver() {
        app.holding(Saves.stall()).launch();
        app.tap(Strings.text(UiLine.SETTINGS));
        for (String[] taps : new String[][] {{UiLine.START_OVER}, {UiLine.START_OVER, UiLine.START_OVER}}) {
            for (String lineId : taps) {
                app.tap(Strings.text(lineId));
            }
            assertTrue(app.cardUp());
            app.back();
            assertFalse(app.cardUp(), "Cancel");
            assertEquals(Kind.SETTINGS, app.top());
        }
        app.tap(Strings.text(UiLine.START_OVER));
        app.tap(Strings.text(UiLine.START_OVER));
        app.time(Motion.DELETE_RESTS);
        app.tapAlone(Strings.text(UiLine.DELETE_MY_GAME));
        app.backAlone();
        app.says(UiLine.FOR_GOOD_TITLE);
        assertEquals(Kind.SETTINGS, app.top());
        app.settle();
        assertEquals(Kind.VOICE_PICKER, app.top());
    }

    private void theNewerSave() {
        app.holding(Saves.fromANewerApp()).launch();
        int before = app.exits();
        press(Kind.NEWER_SAVE);
        assertEquals(before + 1, app.exits(), "nothing else is possible until an update");
    }

    private void pause() {
        app.holding(Saves.haggle()).launch();
        app.back();
        assertPaused();
        app.back();
        assertFalse(app.cardUp());
        assertFalse(app.flows().haggle.isPaused());
        assertEquals(Kind.HAGGLE, app.top());
    }

    /** Not even the Pause card under it is resumed. */
    private void theSmallWindow() {
        app.holding(Saves.haggle()).launch();
        app.window(true);
        int before = app.exits();
        app.back();
        assertTrue(app.smallWindowUp());
        assertEquals(before, app.exits());
        app.window(false);
        assertPaused();
    }

    /** Paused on the haggle, never walked away from. */
    private void assertPaused() {
        assertEquals(Kind.HAGGLE, app.top());
        assertTrue(app.cardUp());
        assertTrue(app.flows().haggle.isPaused());
        assertNotNull(app.flows().haggle.shown().haggle(), "the customer is still there");
    }

    private void press(Kind on) {
        assertEquals(on, app.top());
        pressedOn.add(on);
        app.back();
    }

    /** The first column of §1.7's table, less what's marked for a later release. */
    private static List<String> rows() {
        String doc = Content.text("docs/APP-FLOW.md");
        String part = doc.substring(doc.indexOf("### 1.7 "), doc.indexOf("### 1.8 "));
        List<String> rows = new ArrayList<>();
        for (String line : part.split("\r?\n")) {
            if (!line.startsWith("| ") || line.startsWith("| Screen |") || line.startsWith("| *Purchases:*")) {
                continue;
            }
            rows.add(line.substring(2, line.indexOf(" |", 2)).replace("*", ""));
        }
        return rows;
    }
}
