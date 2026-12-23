package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What a launch shows first, from the load's outcome alone, never from settings (APP-FLOW §1.3; SV-9): the voice picker
 * with no save, the block with a newer one, or the game, with these cards in this order before anything else.
 */
final class LaunchRouter {

    /** The screen a launch opens on. */
    enum First {
        /** No save: a first launch, or its settings came back without it. A voice is tapped, and the game starts (F1). */
        VOICE_PICKER,
        /** The save is from a newer version: play is blocked, so it can't be overwritten (F15 AC7). */
        NEWER_SAVE,
        /** Where the save says, or a new game in place of one nobody can read. */
        GAME
    }

    /** The launch cards, in the order they show. */
    enum Card {
        /** "Couldn't read your save; restored your backup from <time>." (F15 AC3) */
        RESTORED_BACKUP,
        /** "Couldn't read your save or its backups, so a new game has started." (TRD §4.10 step 3) */
        UNREADABLE,
        /** "Welcome back. Your progress from <date> is here.", once, after Android's restore (step 5) */
        WELCOME_BACK
    }

    private LaunchRouter() {
    }

    static First first(LoadOutcome.Kind kind) {
        switch (kind) {
            case FIRST_LAUNCH:
                return First.VOICE_PICKER;
            case NEWER_SAVE:
                return First.NEWER_SAVE;
            default:
                return First.GAME;
        }
    }

    /**
     * The cards before the game. {@code seenSave}: the seen-save marker was there before this launch, so a save
     * that loads without it came through Android's restore.
     */
    static List<Card> cards(LoadOutcome.Kind kind, boolean seenSave) {
        List<Card> cards = new ArrayList<>();
        switch (kind) {
            case RESTORED_FROM_BACKUP:
                cards.add(Card.RESTORED_BACKUP);
                break;
            case UNREADABLE:
                cards.add(Card.UNREADABLE);
                return Collections.unmodifiableList(cards);
            case LOADED:
            case REPAIRED:
                break;
            default:
                return Collections.emptyList();
        }
        if (!seenSave) {
            cards.add(Card.WELCOME_BACK);
        }
        return Collections.unmodifiableList(cards);
    }
}
