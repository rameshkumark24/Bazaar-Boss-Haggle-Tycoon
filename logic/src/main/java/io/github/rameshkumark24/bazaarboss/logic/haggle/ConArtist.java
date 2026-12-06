package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import java.util.List;

/**
 * The con artist, who punishes skipping inspection (F3). Until Inspect and fakes arrive (Phase 15), they punish
 * accepting without knowing what an item is worth: they open very high and come down fast, but never sell below
 * about its worth, so a quick deal that looks like a bargain still overpays (decided by the owner 2026-12-06).
 * The habit is in their numbers. They only sell.
 */
final class ConArtist extends BasePersonality {

    static final String ID = "con_artist";

    ConArtist(PersonalityDef def) {
        super(def, Direction.SELLS);
    }

    static List<String> problems(PersonalityDef def) {
        return BasePersonality.problems(def, Direction.SELLS);
    }
}
