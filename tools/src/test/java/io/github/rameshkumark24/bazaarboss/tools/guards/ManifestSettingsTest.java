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
    private static final String SINGLE_TASK = "android:launchMode=\"singleTask\" android:taskAffinity=\"\"";
    private static final String ALLOW = "android:allowBackup=\"true\"";
    private static final String NEW_RULES = "android:dataExtractionRules=\"@xml/data_extraction_rules\"";
    private static final String OLD_RULES = "android:fullBackupContent=\"@xml/backup_rules\"";
    private static final String BACKUPS = ALLOW + " " + NEW_RULES + " " + OLD_RULES;

    @Test
    void todaysDebugAndReleaseShapesPass() throws IOException {
        assertNone(check("debug", BACKUPS + " " + GAME + " " + BACK + " android:debuggable=\"true\"", SINGLE_TASK));
        assertNone(check("release", BACKUPS + " " + GAME + " " + BACK, SINGLE_TASK));
    }

    @Test
    void aLauncherThatIsntSingleTaskIsRefused() throws IOException {
        assertProblem(check("debug", BACKUPS + " " + GAME + " " + BACK, ""), "without launchMode=\"singleTask\"");
        assertProblem(check("release", BACKUPS + " " + GAME + " " + BACK, "android:launchMode=\"singleTop\""),
                "without launchMode=\"singleTask\"");
    }

    /** With no affinity named, Android gives it the package's name, which any app can claim for a page of its own. */
    @Test
    void aLauncherWhoseTaskAnotherAppCanJoinIsRefused() throws IOException {
        String rest = BACKUPS + " " + GAME + " " + BACK;
        assertProblem(check("release", rest, "android:launchMode=\"singleTask\""), "needs taskAffinity=\"\"");
        assertProblem(check("debug", rest, "android:launchMode=\"singleTask\" android:taskAffinity=\"com.example\""),
                "needs taskAffinity=\"\"");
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
        assertProblem(check("release", BACKUPS + " " + GAME + " " + BACK + " android:debuggable=\"true\"", SINGLE_TASK),
                "is a release build marked debuggable");
        assertNone(check("debug", BACKUPS + " " + GAME + " " + BACK + " android:debuggable=\"true\"", SINGLE_TASK));
    }

    @Test
    void anApplicationThatIsntBackedUpIsRefused() throws IOException {
        String rest = GAME + " " + BACK + " " + NEW_RULES + " " + OLD_RULES;
        assertProblem(check("debug", rest, SINGLE_TASK), "lacks allowBackup=\"true\"");
        assertProblem(check("release", rest + " android:allowBackup=\"false\"", SINGLE_TASK),
                "lacks allowBackup=\"true\"");
    }

    /** Each file has its own Androids: with either missing, some phones would copy crash notes and broken saves. */
    @Test
    void anApplicationWithoutBothBackupRulesIsRefused() throws IOException {
        String rest = GAME + " " + BACK + " " + ALLOW + " ";
        assertProblem(check("release", rest + OLD_RULES, SINGLE_TASK), "lacks dataExtractionRules=");
        assertProblem(check("release", rest + NEW_RULES, SINGLE_TASK), "lacks fullBackupContent=");
        assertProblem(check("release", rest + NEW_RULES + " android:fullBackupContent=\"true\"", SINGLE_TASK),
                "lacks fullBackupContent=");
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
