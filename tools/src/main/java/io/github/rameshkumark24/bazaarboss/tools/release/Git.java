package io.github.rameshkumark24.bazaarboss.tools.release;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Runs the git command in one repository. The release checks only ask it questions. */
final class Git {

    private final Path root;

    Git(Path root) {
        this.root = root;
    }

    /** The command's output, as text. Git's own words go to the build's output when it fails. */
    String run(String... arguments) throws IOException {
        List<String> command = new ArrayList<>(Arrays.asList("git", "-C", root.toString()));
        command.addAll(Arrays.asList(arguments));
        ProcessBuilder builder = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.INHERIT);
        // Inside a git hook, such as the pre-push check, git's own variables would point it somewhere else.
        builder.environment().keySet().removeIf(name -> name.startsWith("GIT_"));
        Process process = builder.start();
        process.getOutputStream().close();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = process.getInputStream()) {
            byte[] buffer = new byte[8_192];
            for (int read = in.read(buffer); read >= 0; read = in.read(buffer)) {
                out.write(buffer, 0, read);
            }
        }
        try {
            int exit = process.waitFor();
            if (exit != 0) {
                throw new IOException("git " + String.join(" ", arguments) + " failed with " + exit);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted while git ran", e);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    /** The same, a line each, without blank ones. */
    List<String> lines(String... arguments) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String line : run(arguments).split("\r?\n")) {
            if (!line.trim().isEmpty()) {
                lines.add(line);
            }
        }
        return lines;
    }
}
