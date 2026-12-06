package io.github.rameshkumark24.bazaarboss.tools.guards;

import static io.github.rameshkumark24.bazaarboss.tools.guards.Guards.assertNone;
import static io.github.rameshkumark24.bazaarboss.tools.guards.Guards.assertProblem;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The merged-manifest guard's settings (TRD §4.11; Phase 8a), on fixtures shaped like the real merged manifest:
 * each check with a manifest that fails it and one that passes.
 */
class ManifestSettingsTest {

    private static final String LAUNCHER = "io.github.rameshkumark24.bazaarboss.android.AndroidLauncher";
    private static final String GAME = "android:appCategory=\"game\"";
    private static final String BACK = "android:enableOnBackInvokedCallback=\"true\"";
    private static final String SINGLE_TASK = "android:launchMode=\"singleTask\"";

    @Test
    void todaysDebugAndReleaseShapesPass() throws IOException {
        assertNone(check("debug", GAME + " " + BACK + " android:debuggable=\"true\"", SINGLE_TASK));
        assertNone(check("release", GAME + " " + BACK, SINGLE_TASK));
    }

    @Test
    void aLauncherThatIsntSingleTaskIsRefused() throws IOException {
        assertProblem(check("debug", GAME + " " + BACK, ""), "without launchMode=\"singleTask\"");
        assertProblem(check("release", GAME + " " + BACK, "android:launchMode=\"singleTop\""),
                "without launchMode=\"singleTask\"");
    }

    @Test
    void aManifestWithoutTheLauncherIsRefused() throws IOException {
        List<String> problems = ManifestGuard.settingProblems(ManifestGuard.parse(
                "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\"><application " + GAME + " "
                        + BACK + "/></manifest>"), "debug");
        assertProblem(problems, "has no " + LAUNCHER);
    }

    @Test
    void anApplicationWithoutTheBackCallbackIsRefused() throws IOException {
        assertProblem(check("debug", GAME, SINGLE_TASK), "lacks enableOnBackInvokedCallback=\"true\"");
        assertProblem(check("release", GAME + " android:enableOnBackInvokedCallback=\"false\"", SINGLE_TASK),
                "lacks enableOnBackInvokedCallback=\"true\"");
    }

    @Test
    void anApplicationThatIsntAGameIsRefused() throws IOException {
        assertProblem(check("debug", BACK, SINGLE_TASK), "lacks appCategory=\"game\"");
        assertProblem(check("release", BACK + " android:appCategory=\"productivity\"", SINGLE_TASK),
                "lacks appCategory=\"game\"");
    }

    @Test
    void aDebuggableReleaseIsRefused_aDebuggableDebugBuildIsnt() throws IOException {
        assertProblem(check("release", GAME + " " + BACK + " android:debuggable=\"true\"", SINGLE_TASK),
                "is a release build marked debuggable");
        assertNone(check("debug", GAME + " " + BACK + " android:debuggable=\"true\"", SINGLE_TASK));
    }

    private static List<String> check(String buildType, String applicationAttributes, String launcherAttributes)
            throws IOException {
        String xml = "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n<application "
                + applicationAttributes + ">\n<activity android:name=\"" + LAUNCHER + "\" android:exported=\"true\" "
                + launcherAttributes + "><intent-filter><action android:name=\"android.intent.action.MAIN\"/>"
                + "</intent-filter></activity>\n</application>\n</manifest>\n";
        return ManifestGuard.settingProblems(ManifestGuard.parse(xml), buildType);
    }
}
