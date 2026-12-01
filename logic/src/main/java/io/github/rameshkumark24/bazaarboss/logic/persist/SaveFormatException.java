package io.github.rameshkumark24.bazaarboss.logic.persist;

/**
 * The bytes aren't a save this build can read: the header, the CRC, the JSON, a missing or unknown key, a
 * value of the wrong type (LLD §4.3). {@link SaveLoader} turns it into a {@link LoadOutcome}; its message
 * goes into the "lost progress" report, which the player reads before sending.
 */
public final class SaveFormatException extends Exception {

    private static final long serialVersionUID = 1L;

    public SaveFormatException(String message) {
        super(message);
    }

    public SaveFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
