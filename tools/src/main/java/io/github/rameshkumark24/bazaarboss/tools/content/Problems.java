package io.github.rameshkumark24.bazaarboss.tools.content;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the validator found, in the order it found it. Each problem says where it is (the file, the line, the
 * line ID and the voice) and what to do about it, so the owner can fix it without reading code (IN-2).
 */
public final class Problems {

    /** One finding. An error stops the build; a warning is printed and the build goes on. */
    public static final class Problem {
        private final boolean error;
        private final String where;
        private final String message;

        Problem(boolean error, String where, String message) {
            this.error = error;
            this.where = where;
            this.message = message;
        }

        public boolean isError() {
            return error;
        }

        public String where() {
            return where;
        }

        public String message() {
            return message;
        }

        @Override
        public String toString() {
            return (error ? "error: " : "warning: ") + where + ": " + message;
        }
    }

    private final List<Problem> all = new ArrayList<>();

    void error(String where, String message) {
        all.add(new Problem(true, where, message));
    }

    void warning(String where, String message) {
        all.add(new Problem(false, where, message));
    }

    public List<Problem> all() {
        return Collections.unmodifiableList(all);
    }

    public boolean hasErrors() {
        for (Problem problem : all) {
            if (problem.isError()) {
                return true;
            }
        }
        return false;
    }

    public int count(boolean errors) {
        int count = 0;
        for (Problem problem : all) {
            if (problem.isError() == errors) {
                count++;
            }
        }
        return count;
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (Problem problem : all) {
            text.append(problem).append('\n');
        }
        return text.toString();
    }
}
