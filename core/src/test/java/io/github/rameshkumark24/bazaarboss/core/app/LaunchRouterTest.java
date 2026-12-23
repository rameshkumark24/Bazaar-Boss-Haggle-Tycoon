package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rameshkumark24.bazaarboss.core.app.LaunchRouter.Card;
import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome.Kind;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

/** APP-FLOW §1.3's table: the cards before the game, from the load's outcome and the seen-save marker alone. */
class LaunchRouterTest {

    @Test
    void aSaveThatLoads_showsNothing_unlessItCameThroughARestore() {
        for (Kind kind : Arrays.asList(Kind.LOADED, Kind.REPAIRED)) {
            assertEquals(Collections.emptyList(), LaunchRouter.cards(kind, true), kind.name());
            assertEquals(Arrays.asList(Card.WELCOME_BACK), LaunchRouter.cards(kind, false), kind.name());
        }
    }

    @Test
    void aRestoredBackup_saysSoFirst_thenWelcomesBackAfterARestore() {
        assertEquals(Arrays.asList(Card.RESTORED_BACKUP), LaunchRouter.cards(Kind.RESTORED_FROM_BACKUP, true));
        assertEquals(Arrays.asList(Card.RESTORED_BACKUP, Card.WELCOME_BACK),
                LaunchRouter.cards(Kind.RESTORED_FROM_BACKUP, false));
    }

    @Test
    void everyCopyUnreadable_saysANewGameStarted_andNothingElse() {
        assertEquals(Arrays.asList(Card.UNREADABLE), LaunchRouter.cards(Kind.UNREADABLE, true));
        assertEquals(Arrays.asList(Card.UNREADABLE), LaunchRouter.cards(Kind.UNREADABLE, false));
    }

    /** F1 AC1; SV-9: no save is the voice picker, whatever else is there: the rule isn't given the settings to read. */
    @Test
    void noSave_opensTheVoicePicker_withNoCard() {
        assertEquals(LaunchRouter.First.VOICE_PICKER, LaunchRouter.first(Kind.FIRST_LAUNCH));
        assertEquals(Collections.emptyList(), LaunchRouter.cards(Kind.FIRST_LAUNCH, false));
        assertEquals(Collections.emptyList(), LaunchRouter.cards(Kind.FIRST_LAUNCH, true));
    }

    /** F15 AC7: the newer save blocks, and nothing goes over the block. */
    @Test
    void aNewerSave_blocks_withNoCard() {
        assertEquals(LaunchRouter.First.NEWER_SAVE, LaunchRouter.first(Kind.NEWER_SAVE));
        assertEquals(Collections.emptyList(), LaunchRouter.cards(Kind.NEWER_SAVE, false));
    }

    /** F1 AC5: a save opens the game, never the picker again; one nobody can read becomes a new game, with its card. */
    @Test
    void anySave_opensTheGame() {
        for (Kind kind : Arrays.asList(Kind.LOADED, Kind.REPAIRED, Kind.RESTORED_FROM_BACKUP, Kind.UNREADABLE)) {
            assertEquals(LaunchRouter.First.GAME, LaunchRouter.first(kind), kind.name());
        }
    }
}
