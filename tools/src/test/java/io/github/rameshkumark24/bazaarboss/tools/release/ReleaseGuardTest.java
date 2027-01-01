package io.github.rameshkumark24.bazaarboss.tools.release;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.tools.guards.Repo;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The two release checks that read git, on a small repository of their own. */
class ReleaseGuardTest {

    @TempDir
    Path repo;
    private Git git;

    @BeforeEach
    void aReleasedRepository() throws IOException {
        git = new Git(repo);
        git.run("init", "--quiet");
        git.run("config", "core.autocrlf", "false");
        write(ReleaseGuard.SAVE_FORMAT, "public static final int CURRENT = 1;\n");
        write(ReleaseGuard.MARKET, "{\"contentVersion\": 3}\n");
        write(ReleaseGuard.FIXTURES + "v1.json", "BBSAVE 1\n{}");
        // As in the real repository: a fixture's bytes are never converted.
        write(".gitattributes", "/" + ReleaseGuard.FIXTURES + "* -text\n");
        commit("a release");
    }

    @Test
    void withNoTagThereIsNothingToCompareWith() throws IOException {
        assertEquals(Collections.emptyList(), problems(1, 1, true));
    }

    @Test
    void theReleaseItselfPasses_andSoDoesTheNextOne() throws IOException {
        git.run("tag", "v0.1.0-2");
        assertEquals(Collections.emptyList(), problems(2, 1, true));
        write(ReleaseGuard.MARKET, "{\"contentVersion\": 4}\n");
        write(ReleaseGuard.FIXTURES + "v2.json", "BBSAVE 2\n{}");
        assertEquals(Collections.emptyList(), problems(3, 2, true));
    }

    @Test
    void aLowerNumberOrAChangedFixtureFails_onACommitAfterTheTag() throws IOException {
        git.run("tag", "v0.1.0-2");
        write(ReleaseGuard.MARKET, "{\"contentVersion\": 2}\n");
        write(ReleaseGuard.FIXTURES + "v1.json", "BBSAVE 1\n{\"changed\": 1}");
        commit("going back");
        String problems = String.join("\n", problems(1, 1, false));
        assertTrue(problems.contains("versionCode is 1, below v0.1.0-2's 2"), problems);
        assertTrue(problems.contains("contentVersion is 2, below v0.1.0-2's 3"), problems);
        assertTrue(problems.contains("v1.json has changed since v0.1.0-2"), problems);
    }

    /** Play takes each versionCode once. Until the next bundle, the same number is only a build on the PC. */
    @Test
    void aBundleNeedsAVersionCodeOfItsOwn() throws IOException {
        git.run("tag", "v0.1.0-2");
        write("notes.txt", "one line\n");
        commit("one more change");
        assertEquals(Collections.emptyList(), problems(2, 1, false));
        List<String> problems = problems(2, 1, true);
        assertEquals(1, problems.size(), problems.toString());
        assertTrue(problems.get(0).contains("versionCode 2 was released as v0.1.0-2"), problems.get(0));
        assertEquals(Collections.emptyList(), problems(3, 1, true));
    }

    @Test
    void newIdsAreWrittenDown_andStopTheReleaseUntilTheyreCommitted() throws Exception {
        copyContent();
        assertTrue(RecordShippedIds.record(repo).contains("isn't committed"));
        String list = new String(Files.readAllBytes(repo.resolve(RecordShippedIds.FILE)), StandardCharsets.UTF_8);
        assertTrue(list.contains("\nitem brass_lamp\n"), list);
        commit("the release's IDs");
        assertNull(RecordShippedIds.record(repo));
    }

    private List<String> problems(int versionCode, int formatVersion, boolean bundle) throws IOException {
        return new ReleaseGuard(repo).problems(ReleaseTag.newest(git.lines("tag", "--list")), versionCode, formatVersion,
                bundle);
    }

    private void commit(String message) throws IOException {
        git.run("add", "--all");
        git.run("-c", "user.name=test", "-c", "user.email=test@example.invalid", "-c", "commit.gpgsign=false", "commit",
                "--quiet", "--message", message);
    }

    private void write(String path, String text) throws IOException {
        Path file = repo.resolve(path);
        Files.createDirectories(file.getParent());
        Files.write(file, text.getBytes(StandardCharsets.UTF_8));
    }

    /** The real content/, without the list and the fonts and sounds the check doesn't read. */
    private void copyContent() throws IOException {
        Path content = Repo.root().resolve("content");
        List<Path> files;
        try (Stream<Path> all = Files.walk(content)) {
            files = all.filter(file -> file.toString().matches(".*\\.(json|csv|txt)")).collect(Collectors.toList());
        }
        for (Path file : files) {
            Path to = repo.resolve("content").resolve(content.relativize(file).toString());
            Files.createDirectories(to.getParent());
            Files.write(to, Files.readAllBytes(file));
        }
        Files.deleteIfExists(repo.resolve(RecordShippedIds.FILE));
    }
}
