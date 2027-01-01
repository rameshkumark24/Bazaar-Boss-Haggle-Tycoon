package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.ContentPack;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.content.LongestFills;
import io.github.rameshkumark24.bazaarboss.logic.content.PersonalityDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleRules;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentFormatException;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import io.github.rameshkumark24.bazaarboss.tools.fonts.FontBaker;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * tools:validateContent (TRD §4.4, §4.11): checks content/ before a build uses it, and says where each problem
 * is. The pack goes through {@link ContentPackReader}, the parser the game itself uses (LLD §5), so the two
 * can't disagree. Every rule here has a fixture that fails and one that passes (tools' content tests).
 */
public final class ContentValidator {

    /** What a voice's missing line does: stop a release build, or let a debug build show the English. */
    public enum Mode {
        RELEASE,
        DEBUG
    }

    /** What the validator found, and what the builder writes when nothing stops it. */
    public static final class Result {
        private final Problems problems;
        private final List<StringRow> rows;
        private final String pack;

        Result(Problems problems, List<StringRow> rows, String pack) {
            this.problems = problems;
            this.rows = rows;
            this.pack = pack;
        }

        public Problems problems() {
            return problems;
        }

        public List<StringRow> rows() {
            return rows;
        }

        /** assets/content/pack.json's text; null when the sources don't make a pack. */
        public String pack() {
            return pack;
        }
    }

    private ContentValidator() {
    }

    public static Result validate(ContentSources sources, Mode mode) {
        Problems problems = new Problems();
        String pack = null;
        ContentPack parsed = null;
        try {
            pack = ContentPackReader.assemble(sources.items, sources.customers, sources.rivals, sources.teasers,
                    sources.specials, sources.market, sources.tuning);
            parsed = ContentPackReader.read(pack);
        } catch (ContentFormatException e) {
            problems.error("content/*.json", e.getMessage());
            pack = null;
        }
        if (parsed != null) {
            // Parsing checks the shapes; only a personality's rules know which numbers they read, and their range.
            for (PersonalityDef personality : parsed.personalities()) {
                for (String problem : HaggleRules.contentProblems(personality, parsed)) {
                    problems.error("customers.json, personality " + personality.id(), problem);
                }
            }
            // And only they know which ways they trade: a customer type can't buy from a personality who only sells.
            for (CustomerTypeDef type : parsed.customerTypes()) {
                for (String problem : HaggleRules.contentProblems(type, parsed.personality(type.personalityId()))) {
                    problems.error("customers.json, customer type " + type.id(), problem);
                }
            }
        }
        String csv = TextFiles.decode(sources.strings, StringTable.FILE, problems);
        List<StringRow> rows = csv == null ? Collections.<StringRow>emptyList() : StringTable.read(csv, problems);

        IdRules.checkRows(rows, problems);
        if (csv != null) {
            // A file that can't be read has no rows: every reference would fail, and say nothing new.
            IdRules.checkReferences(rows, IdRules.wanted(parsed, sources.codeLineIds), problems);
        }
        ShippedIds.check(TextFiles.entries(sources.idsEverShipped), parsed, sources.codeLineIds, problems);
        VoiceRules.check(rows, mode, problems);
        GenderRules.check(rows, problems);
        Placeholders.check(rows, fills(rows), problems);
        new BannedWords(TextFiles.entries(sources.never), TextFiles.entries(sources.notInMenus),
                TextFiles.entries(sources.allowed)).check(rows, problems);
        TextRules.check(rows, sources.font, problems);
        TextRules.checkNumbers(sources.font, problems);
        return new Result(problems, rows, pack);
    }

    /** The baked font's characters (FontBaker.TEXT): every text face has the same set. */
    public static Set<Integer> bakedFont() {
        Set<Integer> font = new HashSet<>();
        for (int i = 0; i < FontBaker.TEXT.length(); ) {
            int c = FontBaker.TEXT.codePointAt(i);
            font.add(c);
            i += Character.charCount(c);
        }
        return Collections.unmodifiableSet(font);
    }

    /** The line IDs logic hands out: every String constant of {@link LineId}. */
    public static List<String> codeLineIds() {
        List<String> ids = new ArrayList<>();
        for (Field field : LineId.class.getFields()) {
            int modifiers = field.getModifiers();
            if (Modifier.isStatic(modifiers) && Modifier.isFinal(modifiers) && field.getType() == String.class) {
                try {
                    ids.add((String) field.get(null));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("LineId." + field.getName() + " can't be read", e);
                }
            }
        }
        return ids;
    }

    /**
     * The longest fills, made from the three voices' tables exactly as the builder writes them, and as devtools'
     * text test reads them back: so both fill each line alike (CL-2).
     */
    static LongestFills fills(List<StringRow> rows) {
        return LongestFills.of(StringTable.table(rows, Voice.ENGLISH), StringTable.table(rows, Voice.TANGLISH),
                StringTable.table(rows, Voice.HINGLISH));
    }
}
