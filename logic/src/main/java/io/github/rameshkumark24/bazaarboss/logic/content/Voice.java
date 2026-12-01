package io.github.rameshkumark24.bazaarboss.logic.content;

/** The voice characters speak in (F13). Saved and compared by its fixed id, never by a lowercased name (DV-1). */
public enum Voice {
    ENGLISH("en"),
    TANGLISH("tanglish"),
    HINGLISH("hinglish");

    private final String id;

    Voice(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    /** The voice with this id, or null if there's none. */
    public static Voice fromId(String id) {
        for (Voice voice : values()) {
            if (voice.id.equals(id)) {
                return voice;
            }
        }
        return null;
    }
}
