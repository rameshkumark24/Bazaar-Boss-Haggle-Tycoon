package io.github.rameshkumark24.bazaarboss.tools.guards;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 * The merged-manifest guard (TRD §4.11; EDGE-CASES BR-1). {@code android}'s {@code check<Variant>MergedManifest}
 * tasks run it on each variant's merged manifest, so a library that merges in a permission or an exported
 * component fails the build (IDEA H4-1). Phase 6 built the allowlists ({@link #problems}); Phase 8a the settings
 * that already exist ({@link #settingProblems}): the launcher's {@code singleTask}, the back callback, the game
 * category, and a release build that isn't debuggable; Phase 25 the backups, which follow the rules in both files.
 * The files those point at have tests of their own: FileProviderGuardTest (Phase 21) and BackupRulesTest (Phase 25).
 */
public final class ManifestGuard {

    static final String ANDROID_NS = "http://schemas.android.com/apk/res/android";
    /** The code's package. The applicationId differs: debug builds add ".dev" (BR-5). */
    static final String NAMESPACE = "io.github.rameshkumark24.bazaarboss";
    static final String LAUNCHER = NAMESPACE + ".android.AndroidLauncher";
    /** AndroidX's, exported but reachable only by callers holding the system's DUMP permission (TD-30). */
    static final String PROFILE_INSTALL_RECEIVER = "androidx.profileinstaller.ProfileInstallReceiver";
    static final String DUMP = "android.permission.DUMP";

    private static final List<String> PERMISSION_REQUESTS = Arrays.asList(
            "uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m");
    private static final List<String> COMPONENTS = Arrays.asList(
            "activity", "activity-alias", "service", "receiver", "provider");

    private ManifestGuard() {
    }

    /**
     * Args: the variant's name, its applicationId, its build type and its merged manifest. Exits with 1 on any
     * problem.
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 4) {
            throw new IllegalArgumentException(
                    "usage: ManifestGuard <variant> <applicationId> <buildType> <merged manifest>");
        }
        Document manifest = parse(new File(args[3]));
        List<String> problems = problems(manifest, args[1]);
        problems.addAll(settingProblems(manifest, args[2]));
        if (problems.isEmpty()) {
            System.out.println("ManifestGuard: the " + args[0] + " manifest passes: its permissions and exports"
                    + " are on the allowlists, and the launcher, back, category and backup settings hold (TRD §4.11)");
            return;
        }
        for (String problem : problems) {
            System.err.println("ManifestGuard, " + args[0] + ": " + problem);
        }
        System.exit(1);
    }

    /**
     * The permissions v1 may ask for (PRD CR13; TRD §4.11): VIBRATE for the haptics (F14), and the signature-level
     * permission AndroidX Core declares for the app's own receivers, which grants nothing (TD-24). It's named
     * after the applicationId, so it differs between debug and release.
     */
    static Set<String> allowedPermissions(String applicationId) {
        return new HashSet<>(Arrays.asList(
                "android.permission.VIBRATE", applicationId + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"));
    }

    public static List<String> problems(Document manifest, String applicationId) {
        List<String> problems = new ArrayList<>();
        Set<String> allowed = allowedPermissions(applicationId);
        for (String tag : PERMISSION_REQUESTS) {
            NodeList requests = manifest.getElementsByTagName(tag);
            for (int i = 0; i < requests.getLength(); i++) {
                String name = android((Element) requests.item(i), "name");
                if (!allowed.contains(name)) {
                    problems.add("asks for " + name + ", which is off the permission allowlist."
                            + " Change PRD §8.5's data table first (CR13; TRD §4.11)");
                }
            }
        }
        for (String tag : COMPONENTS) {
            NodeList components = manifest.getElementsByTagName(tag);
            for (int i = 0; i < components.getLength(); i++) {
                Element component = (Element) components.item(i);
                if (!isExported(component)) {
                    continue;
                }
                String name = qualified(android(component, "name"));
                if (tag.equals("activity") && name.equals(LAUNCHER)) {
                    continue;
                }
                if (tag.equals("receiver") && name.equals(PROFILE_INSTALL_RECEIVER)) {
                    if (!DUMP.equals(android(component, "permission"))) {
                        problems.add("ProfileInstallReceiver is exported without DUMP, so any app could reach it"
                                + " (TRD §4.7; BR-1)");
                    }
                    continue;
                }
                problems.add("exports the " + tag + " " + name + ". Only the launcher, and AndroidX's"
                        + " ProfileInstallReceiver behind DUMP, may be exported (TRD §4.7; BR-1)");
            }
        }
        return problems;
    }

    /**
     * The settings TRD §4.11 holds that the manifest has today: one game per task (LC-1), in a task no other app can
     * join (SECURITY S-1), back through the
     * launcher's own callback on Android 13+ (TD-35), the portrait lock kept on large screens, which Android 16
     * does only for games (TRD §11), backups on, by the rules in both files (TRD §4.7, flag 2), and no debuggable
     * release (a release's build type is "release").
     */
    public static List<String> settingProblems(Document manifest, String buildType) {
        List<String> problems = new ArrayList<>();
        Element application = (Element) manifest.getElementsByTagName("application").item(0);
        if (application == null) {
            problems.add("has no <application>");
            return problems;
        }
        if (!"true".equals(android(application, "enableOnBackInvokedCallback"))) {
            problems.add("lacks enableOnBackInvokedCallback=\"true\" on <application>, so back on Android 13+"
                    + " wouldn't reach the launcher's callback (TD-35; TRD §4.11)");
        }
        if (!"game".equals(android(application, "appCategory"))) {
            problems.add("lacks appCategory=\"game\" on <application>, so Android 16 would drop the portrait lock"
                    + " on large screens (TRD §11, §4.11)");
        }
        if (!"true".equals(android(application, "allowBackup"))) {
            problems.add("lacks allowBackup=\"true\" on <application>, so a player's game wouldn't come back on a new"
                    + " phone (PRD F15 AC5; TRD §4.11)");
        }
        if (!"@xml/data_extraction_rules".equals(android(application, "dataExtractionRules"))) {
            problems.add("lacks dataExtractionRules=\"@xml/data_extraction_rules\" on <application>, so Android 12+"
                    + " would back up everything, crash notes too (BR-2; TRD §4.7, §4.11)");
        }
        if (!"@xml/backup_rules".equals(android(application, "fullBackupContent"))) {
            problems.add("lacks fullBackupContent=\"@xml/backup_rules\" on <application>, so Android 11 and older"
                    + " would back up everything, crash notes too (TRD §4.7, §4.11)");
        }
        if ("release".equals(buildType) && "true".equals(android(application, "debuggable"))) {
            problems.add("is a release build marked debuggable, so anyone could attach to it and read its files"
                    + " (TRD §4.11)");
        }
        Element launcher = null;
        NodeList activities = manifest.getElementsByTagName("activity");
        for (int i = 0; i < activities.getLength(); i++) {
            Element activity = (Element) activities.item(i);
            if (qualified(android(activity, "name")).equals(LAUNCHER)) {
                launcher = activity;
            }
        }
        if (launcher == null) {
            problems.add("has no " + LAUNCHER);
            return problems;
        }
        if (!"singleTask".equals(android(launcher, "launchMode"))) {
            problems.add("launches the launcher without launchMode=\"singleTask\", so a second copy of the game"
                    + " could write the save beside the first (LC-1; TRD TD-28, §4.11)");
        }
        if (!launcher.hasAttributeNS(ANDROID_NS, "taskAffinity") || !android(launcher, "taskAffinity").isEmpty()) {
            problems.add("gives the launcher a task affinity: it needs taskAffinity=\"\", or another app's page could"
                    + " open in place of the game when its icon is tapped (SECURITY S-1; TRD §4.11)");
        }
        return problems;
    }

    /**
     * Whether other apps can reach a component. Only an explicit "false" counts as private: a value from a
     * resource can't be judged here. With no flag, a filter means exported, except for a provider, which has
     * been private by default since API 17 (minSdk is 24).
     */
    static boolean isExported(Element component) {
        String exported = android(component, "exported");
        if (!exported.isEmpty()) {
            return !exported.equals("false");
        }
        if (component.getTagName().equals("provider")) {
            return false;
        }
        return component.getElementsByTagName("intent-filter").getLength() > 0;
    }

    public static Document parse(File manifest) throws IOException {
        return parse(new InputSource(manifest.toURI().toString()), manifest.getPath());
    }

    public static Document parse(String xml) throws IOException {
        return parse(new InputSource(new StringReader(xml)), "the manifest");
    }

    private static Document parse(InputSource source, String what) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            return factory.newDocumentBuilder().parse(source);
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Couldn't read " + what + ": " + e.getMessage(), e);
        }
    }

    private static String android(Element element, String attribute) {
        return element.getAttributeNS(ANDROID_NS, attribute);
    }

    /** A class name in full: the merger writes them so, but a relative one is resolved against the namespace. */
    private static String qualified(String name) {
        if (name.startsWith(".")) {
            return NAMESPACE + name;
        }
        return name.contains(".") ? name : NAMESPACE + "." + name;
    }
}
