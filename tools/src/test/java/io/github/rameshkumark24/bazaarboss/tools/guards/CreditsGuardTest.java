package io.github.rameshkumark24.bazaarboss.tools.guards;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** F16 AC3's guard: a shipped library no credit covers is named. android's checkCredits runs it on the real ones. */
class CreditsGuardTest {

    private static final List<String> COVERED = Arrays.asList("androidx.", "org.jetbrains");

    @Test
    void aCreditedGroup_orOneUnderADot_passes() {
        assertEquals(Collections.<String>emptyList(), CreditsGuard.uncredited(
                Arrays.asList("androidx.core:core", "androidx.arch.core:core-common", "org.jetbrains:annotations"),
                COVERED));
    }

    @Test
    void anyOther_isNamed_evenOneThatOnlyStartsTheSame() {
        assertEquals(Arrays.asList("org.jetbrains.kotlin:kotlin-stdlib", "com.example:ads"), CreditsGuard.uncredited(
                Arrays.asList("org.jetbrains.kotlin:kotlin-stdlib", "androidx.core:core", "com.example:ads"),
                COVERED));
    }
}
