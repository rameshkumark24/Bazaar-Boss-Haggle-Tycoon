package io.github.rameshkumark24.bazaarboss.tools.guards;

import static io.github.rameshkumark24.bazaarboss.tools.guards.Guards.assertNone;
import static io.github.rameshkumark24.bazaarboss.tools.guards.Guards.assertProblem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * PRD CR13 and §8.5, in the code that ships (the final check, 2027-01-01). ManifestGuard refuses the INTERNET
 * permission; this refuses the code that would use it, and the code that reads who the player is or which phone they
 * hold. What leaves the phone leaves through Android's own screens, opened in one file, where the player sees it first.
 */
class NothingIsSentGuardTest {

    /** The one file that hands anything to another app (LLD §3.1). */
    private static final String HAND_OFFS =
            "android/src/main/java/io/github/rameshkumark24/bazaarboss/android/AndroidPlatformServices.java";
    private static final List<String> SHIPPED = Arrays.asList("logic", "core", "android");

    private static final Pattern NETWORK = Pattern.compile("\\b(java\\.net|javax\\.net|android\\.net\\.(?!Uri\\b)\\w+"
            + "|android\\.webkit|Gdx\\.net|getNet\\s*\\(|com\\.badlogic\\.gdx\\.net|URLConnection|HttpURLConnection"
            + "|Socket|WebView|DownloadManager)\\b");
    private static final Pattern WHO = Pattern.compile("\\b(Settings\\.Secure|ANDROID_ID|android\\.accounts"
            + "|AccountManager|TelephonyManager|ContactsContract|android\\.location|LocationManager|ClipboardManager"
            + "|AdvertisingIdClient|Build\\.(?!VERSION\\b|VERSION_CODES\\b)[A-Z_]+|getSerial)\\b");
    private static final Pattern HAND_OFF = Pattern.compile("\\b(startActivity\\w*|sendBroadcast|startService"
            + "|bindService|startForegroundService)\\s*\\(");

    @Test
    void theShippedCode_opensNoConnection_andReadsNobodysIdentity() {
        List<SourceFile> files = Repo.productionSources(SHIPPED);
        Guards.assertScanned(files);
        List<String> problems = new ArrayList<>();
        for (SourceFile file : files) {
            problems.addAll(check(file));
        }
        assertNone(problems);
    }

    @Test
    void aConnectionIsCaught() {
        for (String code : new String[] {"new java.net.URL(u).openStream();", "Gdx.net.sendHttpRequest(r, l);",
                "HttpURLConnection c = open();", "new Socket(host, 80);", "android.webkit.WebView v;",
                "android.net.ConnectivityManager m;"}) {
            assertProblem(check(fixture(code)), "opens a connection");
        }
        assertNone(check(fixture("android.net.Uri.parse(url);")));
    }

    @Test
    void whoThePlayerIsOrWhichPhoneTheyHold_isCaught() {
        for (String code : new String[] {"Settings.Secure.getString(r, k);", "String s = Build.MODEL;",
                "AccountManager.get(c);", "TelephonyManager t;", "String s = android.os.Build.FINGERPRINT;"}) {
            assertProblem(check(fixture(code)), "reads who the player is");
        }
        assertNone(check(fixture("if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) { f(); }")));
    }

    @Test
    void aHandOffAnywhereElseIsCaught() {
        assertProblem(check(fixture("app.startActivity(intent);")), "hands something to another app");
        assertProblem(check(fixture("app.sendBroadcast(intent);")), "hands something to another app");
        assertNone(check(SourceFile.fixture(HAND_OFFS, "class A { void m() { app.startActivity(intent); } }")));
    }

    private static List<String> check(SourceFile file) {
        List<String> problems = new ArrayList<>();
        find(NETWORK, file, "opens a connection", problems);
        find(WHO, file, "reads who the player is, or which phone they hold", problems);
        if (!file.path.equals(HAND_OFFS)) {
            find(HAND_OFF, file, "hands something to another app: only AndroidPlatformServices does", problems);
        }
        return problems;
    }

    private static void find(Pattern pattern, SourceFile file, String what, List<String> problems) {
        Matcher m = pattern.matcher(file.code);
        while (m.find()) {
            problems.add(file.at(m.start(), m.group(1) + " " + what + " (PRD §8.5, CR13). Change the data table first"));
        }
    }

    private static SourceFile fixture(String code) {
        return SourceFile.fixture("core/src/main/java/io/github/rameshkumark24/bazaarboss/core/app/Fixture.java",
                "class Fixture { void m() { " + code + " } }");
    }
}
