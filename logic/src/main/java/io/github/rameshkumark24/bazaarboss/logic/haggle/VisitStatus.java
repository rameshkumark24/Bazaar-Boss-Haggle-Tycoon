package io.github.rameshkumark24.bazaarboss.logic.haggle;

/** Where a visit stands (TRD §4.5). */
public enum VisitStatus {
    WAITING("waiting"),
    HAGGLING("haggling"),
    /** A deal was made. */
    DONE("done"),
    /** Someone walked away. */
    LEFT("left");

    private final String id;

    VisitStatus(String id) {
        this.id = id;
    }

    /** The fixed name the save uses, never a lowercased enum name (DV-1). */
    public String id() {
        return id;
    }

    public static VisitStatus fromId(String id) {
        for (VisitStatus status : values()) {
            if (status.id.equals(id)) {
                return status;
            }
        }
        return null;
    }
}
