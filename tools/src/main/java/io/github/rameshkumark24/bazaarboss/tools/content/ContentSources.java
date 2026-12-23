package io.github.rameshkumark24.bazaarboss.tools.content;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Everything the validator reads: content/'s files, the baked font's characters and the line IDs logic hands
 * out. The build reads them from the repository; the tests change one piece at a time, so each fixture is a
 * small change to content that passes.
 */
public final class ContentSources {

    /** strings.csv as bytes, so its encoding is checked too (IN-2). */
    final byte[] strings;
    final String items;
    final String customers;
    final String rivals;
    final String teasers;
    final String specials;
    final String market;
    final String tuning;
    final String never;
    final String notInMenus;
    final String allowed;
    /** content/ids-ever-shipped.txt; null until the first release writes it (BR-4, Phase 30). */
    final String idsEverShipped;
    final Set<Integer> font;
    final List<String> codeLineIds;

    ContentSources(byte[] strings, String items, String customers, String rivals, String teasers, String specials,
            String market, String tuning, String never, String notInMenus, String allowed, String idsEverShipped,
            Set<Integer> font, List<String> codeLineIds) {
        this.strings = strings;
        this.items = items;
        this.customers = customers;
        this.rivals = rivals;
        this.teasers = teasers;
        this.specials = specials;
        this.market = market;
        this.tuning = tuning;
        this.never = never;
        this.notInMenus = notInMenus;
        this.allowed = allowed;
        this.idsEverShipped = idsEverShipped;
        this.font = font;
        this.codeLineIds = codeLineIds;
    }

    /** content/ as it is in the repository, with the baked font and logic's line IDs. */
    public static ContentSources fromDir(Path content) throws IOException {
        Path banned = content.resolve("banned");
        Path shipped = content.resolve("ids-ever-shipped.txt");
        return new ContentSources(Files.readAllBytes(content.resolve(StringTable.FILE)), text(content.resolve("items.json")),
                text(content.resolve("customers.json")), text(content.resolve("rivals.json")),
                text(content.resolve("teasers.json")), text(content.resolve("specials.json")),
                text(content.resolve("market.json")), text(content.resolve("tuning.json")),
                text(banned.resolve(BannedWords.NEVER)), text(banned.resolve(BannedWords.NOT_IN_MENUS)),
                text(banned.resolve(BannedWords.ALLOWED)),
                Files.exists(shipped) ? text(shipped) : null, ContentValidator.bakedFont(),
                ContentValidator.codeLineIds());
    }

    ContentSources withStrings(byte[] csv) {
        return new ContentSources(csv, items, customers, rivals, teasers, specials, market, tuning, never,
                notInMenus, allowed, idsEverShipped, font, codeLineIds);
    }

    ContentSources withItems(String json) {
        return new ContentSources(strings, json, customers, rivals, teasers, specials, market, tuning, never,
                notInMenus, allowed, idsEverShipped, font, codeLineIds);
    }

    ContentSources withTuning(String json) {
        return new ContentSources(strings, items, customers, rivals, teasers, specials, market, json, never,
                notInMenus, allowed, idsEverShipped, font, codeLineIds);
    }

    ContentSources withCustomers(String json) {
        return new ContentSources(strings, items, json, rivals, teasers, specials, market, tuning, never,
                notInMenus, allowed, idsEverShipped, font, codeLineIds);
    }

    ContentSources withTeasers(String json) {
        return new ContentSources(strings, items, customers, rivals, json, specials, market, tuning, never,
                notInMenus, allowed, idsEverShipped, font, codeLineIds);
    }

    ContentSources withSpecials(String json) {
        return new ContentSources(strings, items, customers, rivals, teasers, json, market, tuning, never, notInMenus,
                allowed, idsEverShipped, font, codeLineIds);
    }

    ContentSources withRivals(String json) {
        return new ContentSources(strings, items, customers, json, teasers, specials, market, tuning, never,
                notInMenus, allowed, idsEverShipped, font, codeLineIds);
    }

    ContentSources withShipped(String list) {
        return new ContentSources(strings, items, customers, rivals, teasers, specials, market, tuning, never,
                notInMenus, allowed, list, font, codeLineIds);
    }

    ContentSources withFont(Set<Integer> characters) {
        return new ContentSources(strings, items, customers, rivals, teasers, specials, market, tuning, never,
                notInMenus, allowed, idsEverShipped, characters, codeLineIds);
    }

    ContentSources withCodeLineIds(List<String> ids) {
        return new ContentSources(strings, items, customers, rivals, teasers, specials, market, tuning, never,
                notInMenus, allowed, idsEverShipped, font, ids);
    }

    /** A UTF-8 file, strictly: a malformed byte is an error, not a "?" (IN-2). */
    private static String text(Path path) throws IOException {
        return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(Files.readAllBytes(path))).toString();
    }
}
