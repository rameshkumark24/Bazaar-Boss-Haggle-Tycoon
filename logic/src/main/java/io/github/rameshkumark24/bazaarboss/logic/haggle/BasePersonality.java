package io.github.rameshkumark24.bazaarboss.logic.haggle;

import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Bp;
import java.util.ArrayList;
import java.util.List;

/**
 * What every personality shares (F3; DR11): mood words, a concession that grows with mood, and a judgement of
 * each offer as an insult, a creep or a fair move. Each personality is its own class over this one (LLD §9),
 * and changes the part that punishes its habit. Every number is the personality's own, in
 * content/customers.json (LLD §2.4), so tuning changes content, not code.
 */
abstract class BasePersonality implements Personality {

    /** The numbers every personality reads. */
    private static final String[] SHARES = {"insultGapBp", "creepBelowBp", "concedeBp", "concedePerMoodBp",
        "concedeMinBp", "concedeMaxBp", "lastPriceBp", "callBackChanceBp", "callBackConcedeBp"};
    private static final String[] MOOD_STEPS = {"pleasedFromMood", "hopefulFromMood", "firmFromMood",
        "annoyedFromMood"};
    private static final String[] MOVES = {"insultMood", "creepMood", "fairMoveMood", "firstOfferMood"};
    private static final String[] COSTS = {"insultPatience", "creepPatience"};

    private final Direction[] directions;
    private final int patienceStart;
    private final int moodStart;
    private final int walkAwayBp;
    private final int markupBp;
    private final int buyWalkAwayBp;
    private final int buyOpenBelowBp;
    final int insultGapBp;
    final int insultMood;
    final int insultPatience;
    private final int creepBelowBp;
    private final int creepMood;
    private final int creepPatience;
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
    private final int lastPriceBp;
    private final int callBackChanceBp;
    private final int callBackConcedeBp;

    /** Reads every number now, so a pack missing one fails when the personality is first used. */
    BasePersonality(PersonalityDef def, Direction... directions) {
        this.directions = directions.clone();
        patienceStart = def.patienceStart();
        moodStart = def.param("moodStart");
        walkAwayBp = plays(Direction.SELLS) ? def.param("walkAwayBp") : 0;
        markupBp = plays(Direction.SELLS) ? def.param("markupBp") : 0;
        buyWalkAwayBp = plays(Direction.BUYS) ? def.param("buyWalkAwayBp") : 0;
        buyOpenBelowBp = plays(Direction.BUYS) ? def.param("buyOpenBelowBp") : 0;
        insultGapBp = def.param("insultGapBp");
        insultMood = def.param("insultMood");
        insultPatience = def.param("insultPatience");
        creepBelowBp = def.param("creepBelowBp");
        creepMood = def.param("creepMood");
        creepPatience = def.param("creepPatience");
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
        lastPriceBp = def.param("lastPriceBp");
        callBackChanceBp = def.param("callBackChanceBp");
        callBackConcedeBp = def.param("callBackConcedeBp");
    }

    /**
     * What's wrong with these numbers for these rules, or nothing, for the content validator (TRD §4.11): one
     * missing, or one outside what the haggle can play. A share is 0 to 10,000 bp; a walk-away price is a share
     * of the item's worth, 1 to 30,000 bp, so a con artist can ask more than it's worth; a seller opens up to
     * five times above it, a buyer below it but at ₹1 or more; a mood runs −100 to 100, so one move crosses it
     * at most; insults and creeps cost patience, as every round does (DR12); the mood words' steps fall, or a
     * word could never show; and a counter's least share of the gap is no more than its most.
     */
    static List<String> problems(PersonalityDef def, Direction... directions) {
        List<String> problems = new ArrayList<>();
        for (String bp : SHARES) {
            check(def, bp, 0, Bp.WHOLE, problems);
        }
        for (Direction direction : directions) {
            if (direction == Direction.SELLS) {
                check(def, "walkAwayBp", 1, 3 * Bp.WHOLE, problems);
                check(def, "markupBp", 0, 5 * Bp.WHOLE, problems);
            } else {
                check(def, "buyWalkAwayBp", 1, 3 * Bp.WHOLE, problems);
                check(def, "buyOpenBelowBp", 0, Bp.WHOLE - 1, problems);
            }
        }
        for (String mood : new String[] {"moodStart", "walkAtMood"}) {
            check(def, mood, -100, 100, problems);
        }
        for (String mood : MOOD_STEPS) {
            check(def, mood, -100, 100, problems);
        }
        if (allPresent(def, MOOD_STEPS)) {
            for (int i = 1; i < MOOD_STEPS.length; i++) {
                int step = def.params().get(MOOD_STEPS[i]);
                int above = def.params().get(MOOD_STEPS[i - 1]);
                if (step >= above) {
                    problems.add(MOOD_STEPS[i] + " is " + step + ", not below " + MOOD_STEPS[i - 1] + "'s " + above
                            + ": the mood words' steps fall, or a word could never show");
                }
            }
        }
        if (allPresent(def, "concedeMinBp", "concedeMaxBp")
                && def.params().get("concedeMinBp") > def.params().get("concedeMaxBp")) {
            problems.add("concedeMinBp is " + def.params().get("concedeMinBp") + ", above concedeMaxBp's "
                    + def.params().get("concedeMaxBp"));
        }
        for (String move : MOVES) {
            check(def, move, -200, 200, problems);
        }
        for (String cost : COSTS) {
            check(def, cost, 1, Integer.MAX_VALUE, problems);
        }
        return problems;
    }

    static boolean allPresent(PersonalityDef def, String... names) {
        for (String name : names) {
            if (!def.params().containsKey(name)) {
                return false;
            }
        }
        return true;
    }

    static void check(PersonalityDef def, String name, int min, int max, List<String> problems) {
        Integer value = def.params().get(name);
        if (value == null) {
            problems.add("has no " + name + ", which its rules read");
        } else if (value < min || value > max) {
            problems.add(name + " is " + value + ", but its rules play "
                    + (max == Integer.MAX_VALUE ? min + " or more" : min + " to " + max));
        }
    }

    @Override
    public final boolean plays(Direction direction) {
        for (Direction played : directions) {
            if (played == direction) {
                return true;
            }
        }
        return false;
    }

    /** An insult, a first offer, a creep or a fair move, in that order; each personality changes its own part. */
    @Override
    public Judgement judge(Round round) {
        if (round.beyond(insultGapBp)) {
            return insult(round);
        }
        if (round.first()) {
            return new Judgement(firstOfferMood, 1, LineId.REASON_FIRST_OFFER);
        }
        if (round.movedLessThan(creepBelowBp)) {
            return new Judgement(creepMood, creepPatience, LineId.REASON_CREEP);
        }
        return new Judgement(fairMoveMood, 1, LineId.REASON_FAIR_MOVE);
    }

    /** An offer further from the table than {@code insultGapBp}. */
    Judgement insult(Round round) {
        return new Judgement(insultMood, insultPatience, LineId.REASON_INSULT);
    }

    @Override
    public int concedeBp(int mood) {
        return Math.max(concedeMinBp, Math.min(concedeMaxBp, concedeBp + mood * concedePerMoodBp));
    }

    @Override
    public boolean sellsFakes() {
        return false;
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
    public int patienceStart() {
        return patienceStart;
    }

    @Override
    public int moodStart() {
        return moodStart;
    }

    @Override
    public int walkAwayBp(Direction direction, boolean loved) {
        return direction == Direction.SELLS ? walkAwayBp : buyWalkAwayBp;
    }

    @Override
    public int openingGapBp(Direction direction) {
        return direction == Direction.SELLS ? markupBp : buyOpenBelowBp;
    }

    @Override
    public int lastPriceBp() {
        return lastPriceBp;
    }

    @Override
    public int callBackChanceBp() {
        return callBackChanceBp;
    }

    @Override
    public int callBackConcedeBp() {
        return callBackConcedeBp;
    }
}
