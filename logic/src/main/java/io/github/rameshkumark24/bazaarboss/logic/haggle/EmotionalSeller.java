package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Money;

/**
 * The emotional seller, who punishes insulting lowballs (F3): an insult costs mood and extra patience, and
 * enough of them and they leave. Creeping up annoys them; a fair move warms them. The thresholds for the mood
 * words are placeholders, like every number in the slice (Phase 6, decision A).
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
    private final int walkAtMood;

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
        walkAtMood = def.param("walkAtMood");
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
        return Math.max(1_000, Math.min(9_000, concedeBp + mood * concedePerMoodBp));
    }

    @Override
    public boolean leavesAt(int mood) {
        return mood <= walkAtMood;
    }

    @Override
    public String moodWordId(int mood) {
        if (mood >= 40) {
            return LineId.MOOD_PLEASED;
        }
        if (mood >= 10) {
            return LineId.MOOD_HOPEFUL;
        }
        if (mood >= -15) {
            return LineId.MOOD_FIRM;
        }
        return mood >= -45 ? LineId.MOOD_ANNOYED : LineId.MOOD_HURT;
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
