package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void aFirstLaunch_showsNoCard_andMarksTheInstall() {
        assertEquals(Collections.emptyList(), LaunchRouter.cards(Kind.FIRST_LAUNCH, false));
        assertTrue(LaunchRouter.marksSeen(Kind.FIRST_LAUNCH));
        assertFalse(LaunchRouter.blocks(Kind.FIRST_LAUNCH));
    }

    @Test
    void aNewerSave_blocks_withNoCard_andLeavesTheMarkerAlone() {
        assertTrue(LaunchRouter.blocks(Kind.NEWER_SAVE));
        assertFalse(LaunchRouter.marksSeen(Kind.NEWER_SAVE));
        assertEquals(Collections.emptyList(), LaunchRouter.cards(Kind.NEWER_SAVE, false));
    }
}
