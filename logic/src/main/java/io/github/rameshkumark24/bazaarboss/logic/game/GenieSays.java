package io.github.rameshkumark24.bazaarboss.logic.game;

/** What Deepu, the genie, shows and says now: a mood for its drawing, and its line in strings.csv (PRD F22; Phase 30d). */
public final class GenieSays {

    /** How it feels about it. The line always says the same, so the drawing never carries a meaning alone. */
    public enum Mood {
        CALM,
        HELLO,
        CHEER,
        WORRY,
        OUCH,
        WOW
    }

    private final Mood mood;
    private final String lineId;

    GenieSays(Mood mood, String lineId) {
        this.mood = mood;
        this.lineId = lineId;
    }

    public Mood mood() {
        return mood;
    }

    public String lineId() {
        return lineId;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof GenieSays && ((GenieSays) other).mood == mood
                && ((GenieSays) other).lineId.equals(lineId);
    }

    @Override
    public int hashCode() {
        return lineId.hashCode();
    }

    @Override
    public String toString() {
        return mood + " " + lineId;
    }
}
