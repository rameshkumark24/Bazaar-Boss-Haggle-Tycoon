package io.github.rameshkumark24.bazaarboss.tools.release;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A release's tag in git: {@code v<versionName>-<versionCode>}, such as v0.1.0-2 (TRD §1.3, Ship). */
final class ReleaseTag {

    private static final Pattern FORM = Pattern.compile("v\\d+(\\.\\d+)*-(\\d{1,9})");

    final String name;
    final int versionCode;

    private ReleaseTag(String name, int versionCode) {
        this.name = name;
        this.versionCode = versionCode;
    }

    /**
     * The release with the highest versionCode among git's tags, or null when there is none. A tag that looks like a
     * version and isn't in the form stops the build, rather than being passed over for an older release.
     */
    static ReleaseTag newest(List<String> tags) {
        ReleaseTag newest = null;
        for (String tag : tags) {
            if (!tag.matches("[vV]?\\d.*")) {
                continue;
            }
            Matcher matcher = FORM.matcher(tag);
            if (!matcher.matches()) {
                throw new IllegalArgumentException("the tag " + tag + " looks like a release but isn't"
                        + " v<versionName>-<versionCode>, such as v0.1.0-2. Name it again (TRD §1.3, Ship).");
            }
            int versionCode = Integer.parseInt(matcher.group(2));
            if (newest == null || versionCode > newest.versionCode) {
                newest = new ReleaseTag(tag, versionCode);
            }
        }
        return newest;
    }
}
