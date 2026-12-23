package io.github.rameshkumark24.bazaarboss.tools.guards;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * TRD §4.7, flag 1: another app can read the deal cards in {@code cache/share/} and nothing else, one at a time, once
 * the player shares it. A path added to share_paths.xml, such as {@code files/}, where the save is, fails here.
 */
class FileProviderGuardTest {

    private static final String PATHS = "android/src/main/res/xml/share_paths.xml";
    private static final String MANIFEST = "android/src/main/AndroidManifest.xml";

    @Test
    void onlyTheSharedCardsCanBeRead() throws IOException {
        assertEquals(Collections.singletonList("cache-path name=share path=share/"), exposed(read(PATHS)));
    }

    /** The paths file is the one the provider uses, and there's one provider of files. */
    @Test
    void theProviderIsPrivate_grantsEachRead_andFollowsTheApplicationId() throws IOException {
        NodeList providers = read(MANIFEST).getElementsByTagName("provider");
        assertEquals(1, providers.getLength());
        Element provider = (Element) providers.item(0);
        assertEquals("androidx.core.content.FileProvider", android(provider, "name"));
        assertEquals("false", android(provider, "exported"));
        assertEquals("true", android(provider, "grantUriPermissions"));
        assertEquals("${applicationId}.share", android(provider, "authorities"), "never written out (BR-5)");
        NodeList data = provider.getElementsByTagName("meta-data");
        assertEquals(1, data.getLength());
        assertEquals("android.support.FILE_PROVIDER_PATHS", android((Element) data.item(0), "name"));
        assertEquals("@xml/share_paths", android((Element) data.item(0), "resource"));
    }

    /** Proof it bites: the save's folder, or the whole cache, is seen. */
    @Test
    void aWiderPathIsSeen() throws IOException {
        Document wide = ManifestGuard.parse("<paths><cache-path name=\"share\" path=\"share/\"/>"
                + "<files-path name=\"all\" path=\".\"/></paths>");
        assertEquals(2, exposed(wide).size());
        assertEquals("files-path name=all path=.", exposed(wide).get(1));
    }

    private static List<String> exposed(Document paths) {
        List<String> found = new ArrayList<>();
        NodeList children = paths.getDocumentElement().getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i).getNodeType() == Node.ELEMENT_NODE) {
                Element path = (Element) children.item(i);
                found.add(path.getTagName() + " name=" + path.getAttribute("name") + " path=" + path.getAttribute("path"));
            }
        }
        return found;
    }

    private static Document read(String file) throws IOException {
        return ManifestGuard.parse(Repo.root().resolve(file).toFile());
    }

    private static String android(Element element, String attribute) {
        return element.getAttributeNS(ManifestGuard.ANDROID_NS, attribute);
    }
}
