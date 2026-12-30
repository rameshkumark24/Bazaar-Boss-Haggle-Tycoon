package io.github.rameshkumark24.bazaarboss.tools.guards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * TRD §4.7, flag 2 (EDGE-CASES BR-2; PRD CR16): Android copies the save, its two backups and the settings off the
 * phone, and nothing else, whichever Android it is and whether to the cloud or to the next phone. Crash notes, broken
 * saves and, at M4, the age and consent record never go. That the manifest uses these files is ManifestGuard's check.
 */
class BackupRulesTest {

    private static final String RULES = "android/src/main/res/xml/data_extraction_rules.xml";
    private static final String OLD_RULES = "android/src/main/res/xml/backup_rules.xml";
    private static final List<String> BACKED_UP = Arrays.asList(
            "include file save/game.json",
            "include file save/bak1.json",
            "include file save/bak2.json",
            "include sharedpref bb-settings.xml");

    /** Android 12 and later: each section is its own list, and one left out would copy everything. */
    @Test
    void theCloudAndTheNextPhoneGetTheSameFourFiles() throws IOException {
        Element rules = read(RULES).getDocumentElement();
        assertEquals("data-extraction-rules", rules.getTagName());
        assertEquals(Arrays.asList("cloud-backup", "device-transfer"), names(rules));
        for (Element section : children(rules)) {
            assertEquals(BACKED_UP, listed(section), section.getTagName());
        }
    }

    /** Android 11 and older. */
    @Test
    void olderAndroidsGetTheSameFourFiles() throws IOException {
        Element rules = read(OLD_RULES).getDocumentElement();
        assertEquals("full-backup-content", rules.getTagName());
        assertEquals(BACKED_UP, listed(rules));
    }

    /** Proof it bites: a crash note added, a backup forgotten, or a whole folder in place of its files. */
    @Test
    void oneMoreOrOneLessIsSeen() throws IOException {
        assertNotEquals(BACKED_UP, listed(section("<include domain=\"file\" path=\"save/game.json\"/>"
                + "<include domain=\"file\" path=\"save/bak1.json\"/>"
                + "<include domain=\"file\" path=\"save/bak2.json\"/>"
                + "<include domain=\"sharedpref\" path=\"bb-settings.xml\"/>"
                + "<include domain=\"file\" path=\"crash/\"/>")));
        assertNotEquals(BACKED_UP, listed(section("<include domain=\"file\" path=\"save/game.json\"/>"
                + "<include domain=\"sharedpref\" path=\"bb-settings.xml\"/>")));
        assertEquals(Collections.singletonList("include file save/"),
                listed(section("<include domain=\"file\" path=\"save/\"/>")));
    }

    private static Element section(String rules) throws IOException {
        return ManifestGuard.parse("<cloud-backup>" + rules + "</cloud-backup>").getDocumentElement();
    }

    private static List<String> listed(Element section) {
        List<String> found = new ArrayList<>();
        for (Element rule : children(section)) {
            found.add(rule.getTagName() + " " + rule.getAttribute("domain") + " " + rule.getAttribute("path"));
        }
        return found;
    }

    private static List<String> names(Element of) {
        List<String> names = new ArrayList<>();
        for (Element child : children(of)) {
            names.add(child.getTagName());
        }
        return names;
    }

    private static List<Element> children(Element of) {
        List<Element> found = new ArrayList<>();
        NodeList children = of.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i).getNodeType() == Node.ELEMENT_NODE) {
                found.add((Element) children.item(i));
            }
        }
        return found;
    }

    private static Document read(String file) throws IOException {
        return ManifestGuard.parse(Repo.root().resolve(file).toFile());
    }
}
