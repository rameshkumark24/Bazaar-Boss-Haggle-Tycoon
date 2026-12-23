package io.github.rameshkumark24.bazaarboss.tools.content;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * The two content tasks (TRD §4.4):
 * <ul>
 * <li>{@code validate <content>}: tools:validateContent, part of {@code check} and run before every release
 * build. A voice's missing line is an error.</li>
 * <li>{@code build <content> <assets>}: tools:buildContent, run before every debug build and the desktop
 * window. It validates first, with a voice's missing line only a warning (the game shows the English), then
 * writes assets/content and assets/strings.</li>
 * </ul>
 * Either one prints every problem and exits with 1 on an error, which fails the Gradle task.
 */
public final class ContentTool {

    private ContentTool() {
    }

    public static void main(String[] args) throws IOException {
        boolean build = args.length == 3 && args[0].equals("build");
        if (!build && !(args.length == 2 && args[0].equals("validate"))) {
            throw new IllegalArgumentException("usage: validate <content> | build <content> <assets>");
        }
        Path content = Paths.get(args[1]);
        ContentValidator.Mode mode = build ? ContentValidator.Mode.DEBUG : ContentValidator.Mode.RELEASE;
        ContentValidator.Result result = ContentValidator.validate(ContentSources.fromDir(content), mode);
        Problems licenceProblems = new Problems();
        String credits = Licences.build(content, ContentValidator.bakedFont(), licenceProblems);
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8.name());
        for (Problems.Problem problem : result.problems().all()) {
            out.println(problem);
        }
        for (Problems.Problem problem : licenceProblems.all()) {
            out.println(problem);
        }
        int errors = result.problems().count(true) + licenceProblems.count(true);
        int warnings = result.problems().count(false);
        out.println("Content: " + result.rows().size() + " lines, " + errors + " error" + (errors == 1 ? "" : "s")
                + ", " + warnings + " warning" + (warnings == 1 ? "" : "s") + " (" + mode.name().toLowerCase(Locale.ROOT)
                + " rules).");
        if (errors > 0) {
            System.exit(1);
        }
        if (build) {
            ContentBuilder.write(result, Paths.get(args[2]));
            ContentBuilder.write(Paths.get(args[2]).resolve(Licences.FOLDER).resolve(Licences.FILE), credits);
            out.println("Content: wrote pack.json and the three voices' strings to " + args[2]);
        }
    }
}
