package io.github.rameshkumark24.bazaarboss.tools.release;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What this build owes the last release (TRD §6; EDGE-CASES OP-1). A build with a lower number would find its
 * players' saves "from a newer version" and block them, though they have the newest version there is. So a release
 * that went wrong is fixed by going forward, never by going back.
 */
final class ReleaseRules {

    private ReleaseRules() {
    }

    /** What's wrong with this build beside the last release; empty when nothing is. */
    static List<String> problems(String tag, Release last, Release now) {
        List<String> problems = new ArrayList<>();
        lower(problems, "versionCode", now.versionCode, last.versionCode, tag);
        lower(problems, "formatVersion", now.formatVersion, last.formatVersion, tag);
        lower(problems, "contentVersion", now.contentVersion, last.contentVersion, tag);
        for (Map.Entry<String, String> shipped : last.fixtures.entrySet()) {
            String hash = now.fixtures.get(shipped.getKey());
            if (hash == null) {
                problems.add("the save fixture " + shipped.getKey() + " shipped with " + tag + " and is gone. Put it"
                        + " back: every format a player's save may be in stays tested (TRD §6.3).");
            } else if (!hash.equals(shipped.getValue())) {
                problems.add("the save fixture " + shipped.getKey() + " has changed since " + tag + ". Put it back: a"
                        + " change to the save is a new formatVersion, with its migration and its own fixture (TRD §6.3).");
            }
        }
        return problems;
    }

    /** Every format up to this build's has its fixture, whether or not there has been a release. */
    static List<String> missingFixtures(Release now) {
        List<String> problems = new ArrayList<>();
        for (int format = 1; format <= now.formatVersion; format++) {
            if (!now.fixtures.containsKey("v" + format + ".json")) {
                problems.add("save format " + format + " has no fixture, saves/v" + format + ".json (TRD §6.3).");
            }
        }
        return problems;
    }

    private static void lower(List<String> problems, String number, int now, int last, String tag) {
        if (now < last) {
            problems.add(number + " is " + now + ", below " + tag + "'s " + last + ". Players already have saves from "
                    + tag + ", which this build would block. Fix forward: never ship a lower number (OP-1).");
        }
    }
}
