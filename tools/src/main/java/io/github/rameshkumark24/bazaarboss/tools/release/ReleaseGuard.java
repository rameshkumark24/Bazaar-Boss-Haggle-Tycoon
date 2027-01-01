package io.github.rameshkumark24.bazaarboss.tools.release;

import com.badlogic.gdx.utils.JsonReader;
import io.github.rameshkumark24.bazaarboss.logic.persist.SaveFormat;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Compares this build with the last release, the git tag with the highest versionCode (EDGE-CASES OP-1). {@code
 * android}'s {@code checkRelease} runs it in {@code check} and before every release build; {@code checkReleaseBundle}
 * runs it again, more strictly, for a bundle, which is what goes to Play. With no tag yet there is nothing to compare
 * with, and it says so.
 */
public final class ReleaseGuard {

    static final String SAVE_FORMAT =
            "logic/src/main/java/io/github/rameshkumark24/bazaarboss/logic/persist/SaveFormat.java";
    static final String MARKET = "content/market.json";
    static final String FIXTURES = "logic/src/test/resources/saves/";
    private static final Pattern CURRENT = Pattern.compile("\\bCURRENT = (\\d+);");

    private final Path root;
    private final Git git;

    ReleaseGuard(Path root) {
        this.root = root;
        this.git = new Git(root);
    }

    /** Args: the repository's folder, this build's versionCode, and "build" or "bundle". Exits with 1 on a problem. */
    public static void main(String[] args) throws IOException {
        if (args.length != 3 || !(args[2].equals("build") || args[2].equals("bundle"))) {
            throw new IllegalArgumentException("usage: <repository> <versionCode> build|bundle");
        }
        ReleaseGuard guard = new ReleaseGuard(Paths.get(args[0]));
        ReleaseTag tag = null;
        List<String> problems = new ArrayList<>();
        try {
            tag = ReleaseTag.newest(guard.git.lines("tag", "--list"));
            problems.addAll(guard.problems(tag, Integer.parseInt(args[1]), SaveFormat.CURRENT, args[2].equals("bundle")));
        } catch (IllegalArgumentException e) {
            problems.add(e.getMessage());
        }
        for (String problem : problems) {
            System.err.println("ReleaseGuard: " + problem);
        }
        if (!problems.isEmpty()) {
            System.exit(1);
        }
        System.out.println("ReleaseGuard: " + (tag == null ? "no release tag yet, so there is nothing to compare with"
                : "versionCode " + args[1] + ", save format " + SaveFormat.CURRENT + " and the saves it shipped with"
                        + " are safe after " + tag.name));
    }

    /** What's wrong with this build; a bundle also needs a versionCode of its own. */
    List<String> problems(ReleaseTag tag, int versionCode, int formatVersion, boolean bundle) throws IOException {
        Release now = new Release(versionCode, formatVersion, contentVersion(text(MARKET)), fixturesHere());
        List<String> problems = new ArrayList<>(ReleaseRules.missingFixtures(now));
        if (tag == null) {
            return problems;
        }
        Release last = new Release(tag.versionCode, formatVersion(tag), contentVersion(shown(tag, MARKET)),
                fixturesOf(tag));
        problems.addAll(ReleaseRules.problems(tag.name, last, now));
        if (bundle && versionCode == tag.versionCode && !isExactly(tag)) {
            problems.add("versionCode " + versionCode + " was released as " + tag.name + ", and this isn't that build."
                    + " Play takes each versionCode once: raise it in android/build.gradle (TRD §6.2).");
        }
        return problems;
    }

    /** The same commit as the tag's, with nothing changed since. */
    private boolean isExactly(ReleaseTag tag) throws IOException {
        return git.run("rev-parse", "HEAD").equals(git.run("rev-parse", tag.name + "^{commit}"))
                && git.lines("status", "--porcelain", "--untracked-files=no").isEmpty();
    }

    private int formatVersion(ReleaseTag tag) throws IOException {
        Matcher matcher = CURRENT.matcher(shown(tag, SAVE_FORMAT));
        if (!matcher.find()) {
            throw new IllegalArgumentException(tag.name + "'s SaveFormat has no CURRENT, so its save format is unknown");
        }
        return Integer.parseInt(matcher.group(1));
    }

    private static int contentVersion(String market) {
        return new JsonReader().parse(market).getInt("contentVersion");
    }

    private String shown(ReleaseTag tag, String path) throws IOException {
        return git.run("show", tag.name + ":" + path);
    }

    private String text(String path) throws IOException {
        return new String(Files.readAllBytes(root.resolve(path)), StandardCharsets.UTF_8);
    }

    private Map<String, String> fixturesOf(ReleaseTag tag) throws IOException {
        Map<String, String> fixtures = new TreeMap<>();
        for (String line : git.lines("ls-tree", tag.name, FIXTURES)) { // <mode> blob <hash>\t<path>
            String[] parts = line.split("[ \t]+", 4);
            fixtures.put(parts[3].substring(FIXTURES.length()), parts[2]);
        }
        return fixtures;
    }

    private Map<String, String> fixturesHere() throws IOException {
        Map<String, String> fixtures = new TreeMap<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(root.resolve(FIXTURES))) {
            for (Path file : files) {
                fixtures.put(file.getFileName().toString(),
                        git.run("hash-object", "--no-filters", file.toAbsolutePath().toString()).trim());
            }
        }
        return fixtures;
    }
}
