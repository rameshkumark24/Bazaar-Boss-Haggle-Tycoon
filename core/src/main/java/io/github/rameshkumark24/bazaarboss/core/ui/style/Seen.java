package io.github.rameshkumark24.bazaarboss.core.ui.style;

import java.util.HashSet;
import java.util.Set;

/**
 * What the player has been shown already, so that an effect which says "this is new" says it once (PRD F23; Phase 30e):
 * the cash, the goal's fill, the day whose accounts have come, the customers who have. Every screen made with the same
 * styles shares one. A game just opened, or whose screens are made again, has shown nothing yet: its cash and its goal are
 * simply there.
 */
public final class Seen {

    private static final long NOTHING = -1;

    private long cash = NOTHING;
    private int goal = -1;
    private float filled;
    private int accounts = -1;
    private final Set<Long> callers = new HashSet<>();

    /** The cash on screen from now on. Returns what was there before, or the same when nothing was. */
    public long cash(long now) {
        long before = cash == NOTHING ? now : cash;
        cash = now;
        return before;
    }

    /**
     * How full this goal's bar is from now on, 0 to 1. Returns how full it was before, or the same when another goal's bar
     * was there, or none.
     *
     * @param kind which goal it is, by a number of its own
     */
    public float goal(int kind, float now) {
        float before = goal == kind ? filled : now;
        goal = kind;
        filled = now;
        return before;
    }

    /** Whether this day's accounts are on screen for the first time. */
    public boolean firstAccounts(int day) {
        boolean first = day != accounts;
        accounts = day;
        return first;
    }

    /** Whether this customer, by their visit, is at the stall for the first time. */
    public boolean firstCall(long visitId) {
        return callers.add(visitId);
    }
}
