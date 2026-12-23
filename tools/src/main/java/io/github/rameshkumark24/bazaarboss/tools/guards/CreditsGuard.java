package io.github.rameshkumark24.bazaarboss.tools.guards;

import io.github.rameshkumark24.bazaarboss.tools.content.Licences;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Every library the release ships is in Credits & licences (PRD F16 AC3; Phase 22). {@code android}'s {@code
 * checkCredits} task runs it on the release's resolved libraries, the ones another library brings included, so a new
 * dependency without its credit fails the build.
 */
public final class CreditsGuard {

    private CreditsGuard() {
    }

    /** Args: content/, then each library as "group:name". Exits with 1 on any problem. */
    public static void main(String[] args) throws IOException {
        List<String> libraries = Arrays.asList(args).subList(1, args.length);
        List<String> missing = uncredited(libraries, Licences.covered(Paths.get(args[0])));
        if (libraries.isEmpty() || !missing.isEmpty()) {
            System.err.println("CreditsGuard: " + (libraries.isEmpty() ? "no libraries to check: the task is broken"
                    : "content/licences/credits.json doesn't cover " + missing));
            System.exit(1);
        }
        System.out.println("CreditsGuard: all " + libraries.size() + " libraries the release ships are credited");
    }

    /** Those of these libraries no credit covers: a group as written, or, ending in a dot, any group under it. */
    static List<String> uncredited(List<String> libraries, List<String> covered) {
        List<String> missing = new ArrayList<>();
        for (String library : libraries) {
            String group = library.substring(0, library.indexOf(':'));
            boolean credited = false;
            for (String cover : covered) {
                credited |= cover.endsWith(".") ? group.startsWith(cover) : group.equals(cover);
            }
            if (!credited) {
                missing.add(library);
            }
        }
        return missing;
    }
}
