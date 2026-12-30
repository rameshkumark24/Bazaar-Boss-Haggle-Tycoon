package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.io.File;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A short screen's tight layout (DV-2; BUILD-PLAN K14, K25, K32, K35; Phase 23a): it says everything the ordinary one
 * says, with what the player decides on first. How it looks still takes the emulator.
 */
class ShortScreenTest {

    @TempDir
    File folder;

    private WholeApp app;

    @BeforeEach
    void aPhone() {
        Content.useVoice(Voice.ENGLISH);
        app = new WholeApp(folder);
    }

    @AfterEach
    void close() {
        app.close();
    }

    @Test
    void theHaggle_saysAllOfIt_onAShortScreen() {
        saysTheSameOnAShortScreen(Saves.haggle());
    }

    @Test
    void theAuctionsPeek_saysAllOfIt_andTheLotComesBeforeTheRivals() {
        saysTheSameOnAShortScreen(Saves.peek());
        String lot = Strings.text(UiLine.PRICE_NOW);
        String rival = Strings.text("rival_murugan");

        app.size(360, 640);
        assertTrue(app.heightOf(lot) > app.heightOf(rival), "the price is above the rivals");

        app.size(411, 914);
        assertTrue(app.heightOf(rival) > app.heightOf(lot), "and under them where there's room");
    }

    @Test
    void theBidding_saysAllOfIt_onAShortScreen() {
        saysTheSameOnAShortScreen(Saves.bidding());
    }

    @Test
    void theStall_saysAllOfIt_andTheCustomersComeBeforeTheCounter() {
        saysTheSameOnAShortScreen(Saves.stall());
        String customers = Strings.text(UiLine.WAITING);
        String counter = Strings.text(UiLine.DISPLAY);

        app.size(360, 640);
        assertTrue(app.heightOf(customers) > app.heightOf(counter), "the customers are above the counter");
        assertTrue(app.heightOf(Strings.godown(1, 60)) > app.heightOf(customers), "the way into the godown over both");

        app.size(411, 914);
        assertTrue(app.heightOf(counter) > app.heightOf(customers), "and under it where there's room");
    }

    private void saysTheSameOnAShortScreen(byte[] save) {
        app.holding(save).launch();
        app.size(411, 914);
        List<String> roomy = app.words();

        app.size(360, 640);

        assertEquals(roomy, app.words());
        assertTrue(roomy.size() > 8, "there was something to read: " + roomy);
    }
}
