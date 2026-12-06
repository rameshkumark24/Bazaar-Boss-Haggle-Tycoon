package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import java.util.List;

/**
 * The rushed buyer, who punishes slow, many-round haggles (F3): every round after the first costs more mood
 * than the one before, they have little patience, and once they've gone they don't call back (HE-3). They pay
 * well for a quick deal. They only buy.
 */
final class RushedBuyer extends BasePersonality {

    static final String ID = "rushed_buyer";

    private final int hurryMood;

    RushedBuyer(PersonalityDef def) {
        super(def, Direction.BUYS);
        hurryMood = def.param("hurryMood");
    }

    /** As the base's, and the rushed buyer never calls back, so the walker's habit loses here (HE-3). */
    static List<String> problems(PersonalityDef def) {
        List<String> problems = BasePersonality.problems(def, Direction.BUYS);
        check(def, "hurryMood", 0, 200, problems);
        check(def, "callBackChanceBp", 0, 0, problems);
        return problems;
    }

    /** After the first round, each round costs {@code hurryMood} more than the last, and says so (DR10). */
    @Override
    public Judgement judge(Round round) {
        Judgement judgement = super.judge(round);
        if (round.before == 0 || judgement.reasonId.equals(LineId.REASON_INSULT)) {
            return judgement;
        }
        return judgement.with(-hurryMood * round.before, LineId.REASON_HURRY);
    }
}
