package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import java.util.List;

/**
 * The tough bargainer, who punishes creeping up in small steps (F3): a move smaller than their creep share
 * costs much mood and extra patience, and they give up little of the gap. A big, honest move gets a deal. They
 * buy and sell. The habit is in their numbers, the base's rules played hard on creeps.
 */
final class ToughBargainer extends BasePersonality {

    static final String ID = "tough_bargainer";

    ToughBargainer(PersonalityDef def) {
        super(def, Direction.SELLS, Direction.BUYS);
    }

    static List<String> problems(PersonalityDef def) {
        return BasePersonality.problems(def, Direction.SELLS, Direction.BUYS);
    }
}
