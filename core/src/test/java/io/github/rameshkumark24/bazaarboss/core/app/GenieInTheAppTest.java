package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieMoment;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Deepu, the genie, in the whole app (PRD F22; Phase 30d): one at a time wherever the game speaks, out of the way of
 * every tap but its own, and gone when it's turned off.
 */
class GenieInTheAppTest {

    /** The owner's phone, less Android's bars. */
    private static final int WIDTH = 411;
    private static final int HEIGHT = 842;

    @TempDir
    File folder;
    @TempDir
    File other;

    private WholeApp app;

    @BeforeEach
    void aPhone() {
        app = new WholeApp(folder, TextSize.M);
    }

    @AfterEach
    void afterwards() {
        app.close();
        Content.useVoice(Voice.ENGLISH);
    }

    private void on(byte[] save) {
        app.holding(save).launch();
        app.size(WIDTH, HEIGHT);
    }

    /** One genie, never two: a hint or a card that has it takes it from its corner. */
    @Test
    void everyPlaceWithWords_showsOneGenie_andNeverTwo() {
        List<String> wrong = new ArrayList<>();
        List<byte[]> places = new ArrayList<>(Saves.withLines(other));
        for (String hint : Saves.HINTS) {
            places.add(Saves.onlyHint(hint));
        }
        places.add(Saves.evening());
        for (int i = 0; i < places.size(); i++) {
            on(places.get(i));
            int genies = app.genies().size();
            boolean none = app.top() == ScreenRouter.Kind.REVEAL || app.top() == ScreenRouter.Kind.SORT
                    || app.cardUp() && genies == 0 && !resultUp();
            if (genies != (none ? 0 : 1)) {
                wrong.add(i + ": " + genies + " on " + app.top() + (app.cardUp() ? " under " + app.cardWords() : ""));
            }
        }
        assertEquals(Collections.<String>emptyList(), wrong);
    }

    /** A card that says how something ended: those have the genie. */
    private boolean resultUp() {
        String title = app.cardWords().get(0);
        return title.equals(Strings.text(UiLine.DEAL_DONE)) || title.equals(Strings.text(UiLine.NO_DEAL))
                || title.equals(Strings.text(UiLine.TIER_UP));
    }

    @Test
    void theFirstScreen_isWhereItSaysWhoItIs() {
        app.launch();
        app.size(WIDTH, HEIGHT);
        assertEquals(ScreenRouter.Kind.VOICE_PICKER, app.top());
        assertEquals(1, app.genies().size());
        assertTrue(app.voicedLines().containsKey("genie_hello"), app.voicedLines().toString());
    }

    /** The slider moves, and it answers at once: over the market price is a warning, and it's gone once it isn't. */
    @Test
    void theHaggle_itAnswersTheSlider() {
        on(Saves.firstOfferMade());
        dismissHints();
        HaggleFlow haggle = app.flows().haggle;
        long market = haggle.shown().haggle().marketPrice();
        String careful = GenieMoment.OVER_MARKET.say(0).lineId();
        choose(haggle, market + 50);
        assertTrue(app.voicedLines().containsKey(careful), app.voicedLines().toString());
        choose(haggle, market - 50);
        assertFalse(app.voicedLines().containsKey(careful), app.voicedLines().toString());
    }

    private void choose(HaggleFlow haggle, long price) {
        haggle.choose(price);
        app.rebuild();
        app.size(WIDTH, HEIGHT);
    }

    /** F22: a tap on it opens its tips and changes nothing in the haggle; back closes them. */
    @Test
    void aTapOnIt_opensItsTips_andBackClosesThem() {
        on(Saves.firstOfferMade());
        dismissHints();
        List<String> before = app.words();
        assertTrue(app.tapGenie());
        app.says(UiLine.GENIE_TIPS);
        app.says(LineId.HINT_BUYING);
        app.says(LineId.HINT_LAST_PRICE);
        assertEquals(1, app.genies().size(), "it's on the card now");
        app.back();
        assertFalse(app.cardUp());
        assertEquals(before, app.words(), "the haggle is as it was");
        on(Saves.evening());
        dismissHints();
        assertTrue(app.tapGenie());
        app.says(UiLine.GENIE_TIPS);
        app.tap(Strings.text(UiLine.CLOSE));
        assertFalse(app.cardUp());
    }

    /** The time is running at the auction: a tap on the genie does nothing there. */
    @Test
    void atTheAuction_itTakesNoTap() {
        on(Saves.bidding());
        assertEquals(0, app.genies().size(), "paused: the card is over the auction");
        app.tap(Strings.text(UiLine.RESUME));
        dismissHints();
        assertEquals(1, app.genies().size());
        assertFalse(app.tapGenie());
    }

    /** F16: turned off, it's nowhere, and the hints are still there without it. */
    @Test
    void turnedOff_itsGone_andTheHintsStay() {
        app.launch();
        app.settings().setGenie(false);
        for (byte[] save : Saves.withLines(other)) {
            on(save);
            assertEquals(0, app.genies().size(), app.top().toString());
            for (String line : app.voicedLines().keySet()) {
                assertFalse(line.startsWith("genie_"), line + " on " + app.top());
            }
        }
        on(Saves.firstHaggle());
        assertTrue(app.voicedLines().containsKey(LineId.HINT_BUYING));
        on(Saves.dealResult());
        app.says(LineId.HINT_GOAL);
    }

    /** F13: every line it can say is there in all three voices. */
    @Test
    void everyMomentHasItsWords_inEveryVoice() {
        List<String> missing = new ArrayList<>();
        for (Voice voice : Voice.values()) {
            Map<String, String> table = Content.table(voice);
            for (GenieMoment moment : GenieMoment.values()) {
                for (int turn = 0; turn < moment.lines(); turn++) {
                    String id = moment.say(turn).lineId();
                    if (table.get(id) == null || table.get(id).isEmpty()) {
                        missing.add(id + " in " + voice.id());
                    }
                }
            }
        }
        assertEquals(Collections.<String>emptyList(), missing);
    }

    private void dismissHints() {
        for (int i = 0; i < 5 && app.words().contains(Strings.text(UiLine.GOT_IT)); i++) {
            app.tap(Strings.text(UiLine.GOT_IT));
        }
        app.size(WIDTH, HEIGHT);
    }
}
