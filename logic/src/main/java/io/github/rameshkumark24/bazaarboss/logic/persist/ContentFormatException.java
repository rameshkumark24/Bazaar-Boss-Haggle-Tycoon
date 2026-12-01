package io.github.rameshkumark24.bazaarboss.logic.persist;

/**
 * Content this build can't read: a missing or unknown key, a value of the wrong type or out of range, a
 * reference to nothing (TRD §4.4). The validator turns it into a problem with the file and field named; the
 * game never meets one, since the build stops first.
 */
public final class ContentFormatException extends Exception {

    private static final long serialVersionUID = 1L;

    public ContentFormatException(String message) {
        super(message);
    }

    public ContentFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
