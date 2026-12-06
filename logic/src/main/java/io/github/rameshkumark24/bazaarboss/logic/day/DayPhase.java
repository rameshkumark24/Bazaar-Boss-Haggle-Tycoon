package io.github.rameshkumark24.bazaarboss.logic.day;

/** Where the in-game day stands (TRD §4.5). The slice trades all day: the day loop arrives in Phase 14. */
public enum DayPhase {
    MORNING("morning"),
    TRADING("trading"),
    EVENING("evening");

    private final String id;

    DayPhase(String id) {
        this.id = id;
    }

    /** The fixed name the save uses, never a lowercased enum name (DV-1). */
    public String id() {
        return id;
    }

    public static DayPhase fromId(String id) {
        for (DayPhase phase : values()) {
            if (phase.id.equals(id)) {
                return phase;
            }
        }
        return null;
    }
}
