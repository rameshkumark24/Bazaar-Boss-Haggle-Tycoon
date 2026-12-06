package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import java.util.List;

/**
 * The collector, who punishes lowballing them on things they love (F3; DR22): an insult on an item in a
 * category they love hurts more, and it's bad faith, which costs reputation when the haggle ends. They value
 * what they love more, both ways: they pay more for it, and ask more for it (decided by the owner 2026-12-06).
 * They buy and sell.
 */
final class Collector extends BasePersonality {

    static final String ID = "collector";

    private final int loveBp;
    private final int lovedInsultMood;

    Collector(PersonalityDef def) {
        super(def, Direction.SELLS, Direction.BUYS);
        loveBp = def.param("loveBp");
        lovedInsultMood = def.param("lovedInsultMood");
    }

    static List<String> problems(PersonalityDef def) {
        List<String> problems = BasePersonality.problems(def, Direction.SELLS, Direction.BUYS);
        check(def, "loveBp", 0, Bp.WHOLE, problems);
        check(def, "lovedInsultMood", -200, 200, problems);
        return problems;
    }

    @Override
    public int walkAwayBp(Direction direction, boolean loved) {
        int bp = super.walkAwayBp(direction, loved);
        return loved ? (int) Money.applyBp(bp, Bp.WHOLE + loveBp) : bp;
    }

    /** An insult on something they love: bad faith (DR22), and it hurts more. */
    @Override
    Judgement insult(Round round) {
        if (!round.loved) {
            return super.insult(round);
        }
        return new Judgement(lovedInsultMood, insultPatience, LineId.REASON_INSULT_LOVED, true);
    }
}
