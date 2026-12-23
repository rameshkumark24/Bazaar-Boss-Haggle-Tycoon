package io.github.rameshkumark24.bazaarboss.logic.records;

/**
 * Tells play from a game left open (F18; MS-4): only the time within {@link #NEAR_A_TAP_MS} of the last tap is play, so
 * ten idle minutes are one. It's given the monotonic clock's time (TRD §4.2). The last tap is forgotten when the game
 * goes to the background, and none of this is saved: what it counts is {@link Stats}'s.
 */
public final class PlayClock {

    /** How long after a tap is still play [A: PRD F18]. */
    public static final long NEAR_A_TAP_MS = 60_000L;

    private long lastTapMs;
    /** Whether there's been a tap since the game came on screen: before one, nothing counts. */
    private boolean playing;

    /** A tap: the play since the last one, ms. */
    public long tap(long nowMs) {
        long played = sinceLastTap(nowMs);
        lastTapMs = nowMs;
        playing = true;
        return played;
    }

    /** The game goes to the background: the play since the last tap, ms. Nothing more counts until the next one. */
    public long leave(long nowMs) {
        long played = sinceLastTap(nowMs);
        playing = false;
        return played;
    }

    private long sinceLastTap(long nowMs) {
        return playing ? Math.max(0, Math.min(NEAR_A_TAP_MS, nowMs - lastTapMs)) : 0;
    }
}
