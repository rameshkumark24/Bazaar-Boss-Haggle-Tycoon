package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;
import java.util.ArrayList;
import java.util.List;

/**
 * The emotional seller, who punishes insulting lowballs (F3): an insult costs mood and extra patience, and
 * enough of them and they leave. Creeping up annoys them; a fair move warms them. Every number they play by
 * is theirs, in content/customers.json (LLD §2.4), so tuning changes content, not code. The numbers are still
 * placeholders, like every number in the slice (Phase 6, decision A), until G1's tuning.
 */
final class EmotionalSeller implements Personality {

    private final int patienceStart;
    private final int moodStart;
    private final int walkAwayBp;
    private final int markupBp;
    private final int insultBelowBp;
    private final int insultMood;
    private final int insultPatience;
    private final int creepBelowBp;
    private final int creepMood;
    private final int fairMoveMood;
    private final int firstOfferMood;
    private final int concedeBp;
    private final int concedePerMoodBp;
    /** How little and how much of the gap one counter closes, whatever the mood. */
    private final int concedeMinBp;
    private final int concedeMaxBp;
    private final int walkAtMood;
    /** The mood each word starts at, falling; below annoyedFromMood the word is "Hurt". */
    private final int pleasedFromMood;
    private final int hopefulFromMood;
    private final int firmFromMood;
    private final int annoyedFromMood;

    /**
     * What's wrong with these numbers for these rules, or nothing, for the content validator (TRD §4.11): one
     * missing, or one outside what the haggle can play. A …Bp is a share, 0 to 10,000, so the opening price is
     * never below the line (DR8); a mood runs −100 to 100, so one move crosses it at most; an insult costs
     * patience, as every round does (DR12); the mood words' steps fall, or a word could never show; and a
     * counter's least share of the gap is no more than its most.
     */
    static List<String> problems(PersonalityDef def) {
        List<String> problems = new ArrayList<>();
        for (String bp : new String[] {"walkAwayBp", "markupBp", "insultBelowBp", "creepBelowBp", "concedeBp",
            "concedePerMoodBp", "concedeMinBp", "concedeMaxBp"}) {
            check(def, bp, 0, Bp.WHOLE, problems);
        }
        String[] steps = {"pleasedFromMood", "hopefulFromMood", "firmFromMood", "annoyedFromMood"};
        for (String mood : new String[] {"moodStart", "walkAtMood", steps[0], steps[1], steps[2], steps[3]}) {
            check(def, mood, -100, 100, problems);
        }
        if (allPresent(def, steps)) {
            for (int i = 1; i < steps.length; i++) {
                if (def.params().get(steps[i]) >= def.params().get(steps[i - 1])) {
                    problems.add(steps[i] + " is " + def.params().get(steps[i]) + ", not below " + steps[i - 1] + "'s "
                            + def.params().get(steps[i - 1]) + ": the mood words' steps fall, or a word could never show");
                }
            }
        }
        if (allPresent(def, "concedeMinBp", "concedeMaxBp")
                && def.params().get("concedeMinBp") > def.params().get("concedeMaxBp")) {
            problems.add("concedeMinBp is " + def.params().get("concedeMinBp") + ", above concedeMaxBp's "
                    + def.params().get("concedeMaxBp"));
        }
        for (String move : new String[] {"insultMood", "creepMood", "fairMoveMood", "firstOfferMood"}) {
            check(def, move, -200, 200, problems);
        }
        check(def, "insultPatience", 1, Integer.MAX_VALUE, problems);
        return problems;
    }

    private static boolean allPresent(PersonalityDef def, String... names) {
        for (String name : names) {
            if (!def.params().containsKey(name)) {
                return false;
            }
        }
        return true;
    }

    private static void check(PersonalityDef def, String name, int min, int max, List<String> problems) {
        Integer value = def.params().get(name);
        if (value == null) {
            problems.add("has no " + name + ", which its rules read");
        } else if (value < min || value > max) {
            problems.add(name + " is " + value + ", but its rules play "
                    + (max == Integer.MAX_VALUE ? min + " or more" : min + " to " + max));
        }
    }

    /** Reads every number now, so a pack missing one fails when the personality is first used. */
    EmotionalSeller(PersonalityDef def) {
        patienceStart = def.patienceStart();
        moodStart = def.param("moodStart");
        walkAwayBp = def.param("walkAwayBp");
        markupBp = def.param("markupBp");
        insultBelowBp = def.param("insultBelowBp");
        insultMood = def.param("insultMood");
        insultPatience = def.param("insultPatience");
        creepBelowBp = def.param("creepBelowBp");
        creepMood = def.param("creepMood");
        fairMoveMood = def.param("fairMoveMood");
        firstOfferMood = def.param("firstOfferMood");
        concedeBp = def.param("concedeBp");
        concedePerMoodBp = def.param("concedePerMoodBp");
        concedeMinBp = def.param("concedeMinBp");
        concedeMaxBp = def.param("concedeMaxBp");
        walkAtMood = def.param("walkAtMood");
        pleasedFromMood = def.param("pleasedFromMood");
        hopefulFromMood = def.param("hopefulFromMood");
        firmFromMood = def.param("firmFromMood");
        annoyedFromMood = def.param("annoyedFromMood");
    }

    @Override
    public Judgement judge(long table, long offer, long lastPlayerOffer) {
        if (offer < Money.applyBp(table, insultBelowBp)) {
            return new Judgement(insultMood, insultPatience, LineId.REASON_INSULT);
        }
        if (lastPlayerOffer < 0) {
            return new Judgement(firstOfferMood, 1, LineId.REASON_FIRST_OFFER);
        }
        if (offer - lastPlayerOffer < Money.applyBp(table, creepBelowBp)) {
            return new Judgement(creepMood, 1, LineId.REASON_CREEP);
        }
        return new Judgement(fairMoveMood, 1, LineId.REASON_FAIR_MOVE);
    }

    @Override
    public int concedeBp(int mood) {
        return Math.max(concedeMinBp, Math.min(concedeMaxBp, concedeBp + mood * concedePerMoodBp));
    }

    @Override
    public boolean leavesAt(int mood) {
        return mood <= walkAtMood;
    }

    @Override
    public String moodWordId(int mood) {
        if (mood >= pleasedFromMood) {
            return LineId.MOOD_PLEASED;
        }
        if (mood >= hopefulFromMood) {
            return LineId.MOOD_HOPEFUL;
        }
        if (mood >= firmFromMood) {
            return LineId.MOOD_FIRM;
        }
        return mood >= annoyedFromMood ? LineId.MOOD_ANNOYED : LineId.MOOD_HURT;
    }

    @Override
    public boolean plays(Direction direction) {
        return direction == Direction.SELLS;
    }

    @Override
    public int patienceStart() {
        return patienceStart;
    }

    @Override
    public int moodStart() {
        return moodStart;
    }

    @Override
    public int walkAwayBp() {
        return walkAwayBp;
    }

    @Override
    public int markupBp() {
        return markupBp;
    }
}
