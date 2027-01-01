package io.github.rameshkumark24.bazaarboss.tools.release;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** No release goes below the last one, and no shipped save fixture changes (EDGE-CASES OP-1; TRD §6). */
class ReleaseRulesTest {

    private static final String TAG = "v0.2.0-5";
    private static final Release LAST = new Release(5, 2, 7, fixtures("v1.json", "a", "v2.json", "b"));

    @Test
    void theSameNumbersOrHigherPass() {
        assertEquals(Collections.emptyList(), ReleaseRules.problems(TAG, LAST, LAST));
        assertEquals(Collections.emptyList(), ReleaseRules.problems(TAG, LAST,
                new Release(6, 3, 8, fixtures("v1.json", "a", "v2.json", "b", "v3.json", "c"))));
    }

    @Test
    void aLowerNumberFails_eachOfThem() {
        one(new Release(4, 2, 7, LAST.fixtures), "versionCode is 4, below v0.2.0-5's 5", "OP-1");
        one(new Release(5, 1, 7, LAST.fixtures), "formatVersion is 1, below v0.2.0-5's 2", "OP-1");
        one(new Release(5, 2, 6, LAST.fixtures), "contentVersion is 6, below v0.2.0-5's 7", "OP-1");
    }

    @Test
    void aHigherVersionCodeDoesntExcuseALowerFormat() {
        one(new Release(9, 1, 9, LAST.fixtures), "formatVersion is 1");
    }

    @Test
    void aShippedFixtureThatChangedOrWentFails() {
        one(new Release(6, 2, 7, fixtures("v1.json", "other", "v2.json", "b")), "v1.json has changed since v0.2.0-5");
        one(new Release(6, 2, 7, fixtures("v2.json", "b")), "v1.json shipped with v0.2.0-5 and is gone");
    }

    @Test
    void everyFormatUpToThisOneHasItsFixture() {
        assertEquals(Collections.emptyList(), ReleaseRules.missingFixtures(LAST));
        List<String> problems = ReleaseRules.missingFixtures(new Release(5, 3, 7, fixtures("v1.json", "a", "v3.json", "c")));
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).contains("save format 2 has no fixture"), problems.get(0));
    }

    @Test
    void theNewestReleaseHasTheHighestVersionCode_whateverTheOrderOrTheName() {
        assertEquals("v0.1.0-10", ReleaseTag.newest(Arrays.asList("v0.9.0-9", "v0.1.0-10", "v1.0.0-2", "g1-build")).name);
        assertEquals(10, ReleaseTag.newest(Arrays.asList("v0.1.0-10", "v0.9.0-9")).versionCode);
    }

    @Test
    void noReleaseYetIsNoTag() {
        assertNull(ReleaseTag.newest(Collections.<String>emptyList()));
        assertNull(ReleaseTag.newest(Arrays.asList("g1-build", "before-the-rework")));
    }

    /** Passed over in silence, it would leave the build compared with an older release. */
    @Test
    void aTagThatOnlyLooksLikeAReleaseStopsTheBuild() {
        for (String tag : Arrays.asList("v0.2.0", "0.2.0-5", "v0.2.0-beta", "V0.2.0-5")) {
            assertThrows(IllegalArgumentException.class, () -> ReleaseTag.newest(Arrays.asList("v0.1.0-4", tag)), tag);
        }
    }

    private static void one(Release now, String... says) {
        List<String> problems = ReleaseRules.problems(TAG, LAST, now);
        assertEquals(1, problems.size(), problems.toString());
        for (String text : says) {
            assertTrue(problems.get(0).contains(text), problems.get(0));
        }
    }

    private static Map<String, String> fixtures(String... namesAndHashes) {
        Map<String, String> fixtures = new HashMap<>();
        for (int i = 0; i < namesAndHashes.length; i += 2) {
            fixtures.put(namesAndHashes[i], namesAndHashes[i + 1]);
        }
        return fixtures;
    }
}
