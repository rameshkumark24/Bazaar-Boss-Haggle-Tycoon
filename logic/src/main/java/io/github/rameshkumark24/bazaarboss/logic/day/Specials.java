package io.github.rameshkumark24.bazaarboss.logic.day;

import io.github.rameshkumark24.bazaarboss.logic.content.SpecialDef;
import java.util.List;

/**
 * Today's special (PRD F6 AC4, DR26): one for each day of the phone's calendar, whether or not yesterday was played.
 * Which one, and whether it can still be claimed, come from the dates alone, so neither is stored.
 */
public final class Specials {

    /** A date further back than this is a clock put right, not a trick or a flight west (DR26; TC-3). */
    public static final int CLOCK_SLACK_DAYS = 2;

    private Specials() {
    }

    /** The special of this calendar day: the pack's, each in turn, so a restart never changes it. */
    public static SpecialDef of(long today, List<SpecialDef> specials) {
        return specials.get((int) Math.floorMod(today, (long) specials.size()));
    }

    /**
     * Whether today's can still be claimed. On a date before the last one seen, by a day or two, nothing new comes
     * until the date is back where it was; further back is a correction, and {@link #corrected} has moved the dates.
     *
     * @param lastSpecial the calendar day of the last special claimed, −1 for never
     * @param lastSeen the latest calendar day the game has seen
     */
    public static boolean open(long today, long lastSpecial, long lastSeen) {
        return today >= lastSeen && today > lastSpecial;
    }

    /** Whether the phone's date has been put right: it's more than two days before the last one seen (DR26). */
    public static boolean corrected(long today, long lastSeen) {
        return today < lastSeen - CLOCK_SLACK_DAYS;
    }
}
