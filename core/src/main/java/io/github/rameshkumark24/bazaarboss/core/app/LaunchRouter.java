package io.github.rameshkumark24.bazaarboss.core.app;

import io.github.rameshkumark24.bazaarboss.logic.persist.LoadOutcome;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What a launch shows before the game, from the load's outcome alone, never from settings (APP-FLOW §1.3; SV-9).
 * A newer save blocks with a screen of its own; the rest are cards, shown in this order before anything else.
 */
final class LaunchRouter {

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

    /** A newer save blocks play, so it can't be overwritten (F15 AC7). */
    static boolean blocks(LoadOutcome.Kind kind) {
        return kind == LoadOutcome.Kind.NEWER_SAVE;
    }

    /** Every launch that has a game marks this install as having had a save; a blocked one has none. */
    static boolean marksSeen(LoadOutcome.Kind kind) {
        return !blocks(kind);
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
