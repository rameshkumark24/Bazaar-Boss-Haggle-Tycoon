package io.github.rameshkumark24.bazaarboss.tools.guards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The app icon and the launch screen take every colour from palette.json (DESIGN §2.3), as the game's Java does
 * (PaletteGuardTest). docs/design/app_icon.py writes the files; this catches one changed by hand, and a palette
 * changed without drawing the icon again.
 */
class IconColoursTest {

    private static final Path RES = Repo.root().resolve("android/src/main/res");
    private static final Pattern NAMED = Pattern.compile("<color name=\"(\\w+)\">(#\\w+)</color>");
    private static final Pattern LITERAL = Pattern.compile("\"(#[0-9A-Fa-f]{3,8})\"|>(#[0-9A-Fa-f]{3,8})<");

    @Test
    void everyNamedColourIsThePalettesRole() {
        JsonValue palette = new JsonReader().parse(Repo.read(Repo.root().resolve("docs/design/palette.json")));
        Matcher colour = NAMED.matcher(Repo.read(RES.resolve("values/icon_colors.xml")));
        int found = 0;
        while (colour.find()) {
            String role = colour.group(1).replace('_', '-');
            assertTrue(palette.has(role), role + " isn't a role in palette.json");
            assertEquals(palette.getString(role), colour.group(2), role + ": run docs/design/app_icon.py again");
            found++;
        }
        assertTrue(found >= 4, "icon_colors.xml should name the icon's four colours, found " + found);
    }

    /** A colour written out anywhere else in the resources is off the palette's path. */
    @Test
    void noOtherResourceWritesAColourOut() throws IOException {
        List<Path> files;
        try (Stream<Path> all = Files.walk(RES)) {
            files = all.filter(file -> file.toString().endsWith(".xml")).collect(Collectors.toList());
        }
        assertFalse(files.isEmpty());
        for (Path file : files) {
            String name = file.getFileName().toString();
            if (name.equals("icon_colors.xml")) {
                continue;
            }
            Matcher literal = LITERAL.matcher(Repo.read(file));
            while (literal.find()) {
                String value = literal.group(1) != null ? literal.group(1) : literal.group(2);
                // The themed icon's white is a stand-in: the launcher puts its own colour there.
                assertTrue(name.equals("ic_launcher_monochrome.xml") && value.equals("#FFFFFFFF"),
                        name + " writes out " + value + ": name a role in icon_colors.xml instead");
            }
        }
    }

    /** Android 7 has no adaptive icon, so it needs a picture for every density. */
    @Test
    void android7HasAPictureForEveryDensity() {
        for (String density : new String[] {"mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"}) {
            assertTrue(Files.isRegularFile(RES.resolve("mipmap-" + density + "/ic_launcher.png")), density);
        }
    }
}
