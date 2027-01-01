package io.github.rameshkumark24.bazaarboss.tools.release;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** What a release promised the saves it left on players' phones: its numbers, and the save fixtures it shipped with. */
final class Release {

    final int versionCode;
    final int formatVersion;
    final int contentVersion;
    /** Each fixture's file name, such as v1.json, with the hash git gives its bytes. */
    final Map<String, String> fixtures;

    Release(int versionCode, int formatVersion, int contentVersion, Map<String, String> fixtures) {
        this.versionCode = versionCode;
        this.formatVersion = formatVersion;
        this.contentVersion = contentVersion;
        this.fixtures = Collections.unmodifiableMap(new TreeMap<>(fixtures));
    }
}
