package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import java.util.List;

/**
 * The con artist, who punishes skipping inspection (F3): everything they sell is a fake with a giveaway clue
 * (decided by the owner 2026-12-06; Phase 15), at a genuine one's price. They open very high and come down fast,
 * but never sell below about a genuine one's worth, so a quick deal that looks like a bargain buys a fake. That
 * part of the habit is in their numbers. They only sell.
 */
final class ConArtist extends BasePersonality {

    static final String ID = "con_artist";

    ConArtist(PersonalityDef def) {
        super(def, Direction.SELLS);
    }

    @Override
    public boolean sellsFakes() {
        return true;
    }

    static List<String> problems(PersonalityDef def) {
        return BasePersonality.problems(def, Direction.SELLS);
    }
}
