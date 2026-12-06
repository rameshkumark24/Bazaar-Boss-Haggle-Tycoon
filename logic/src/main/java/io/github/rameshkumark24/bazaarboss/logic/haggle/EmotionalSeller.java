package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import java.util.List;

/**
 * The emotional seller, who punishes insulting lowballs (F3): an insult costs a lot of mood and extra patience,
 * and enough of them and they leave. Creeping up annoys them; a fair move warms them. They only sell. The
 * habit is in their numbers, the base's rules played hard on insults.
 */
final class EmotionalSeller extends BasePersonality {

    static final String ID = "emotional_seller";

    EmotionalSeller(PersonalityDef def) {
        super(def, Direction.SELLS);
    }

    static List<String> problems(PersonalityDef def) {
        return BasePersonality.problems(def, Direction.SELLS);
    }
}
