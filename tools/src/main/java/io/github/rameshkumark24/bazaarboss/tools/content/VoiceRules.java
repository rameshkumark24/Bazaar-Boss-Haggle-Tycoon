package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.List;

/**
 * Each line has its English, and every line a character says exists in all three voices (F13 AC1). A debug
 * build may run with a voice's line missing, since the game shows the English (F13 "When it fails"); a
 * release build can't. The game's own words are English in every voice, so their other cells stay empty.
 */
final class VoiceRules {

    private VoiceRules() {
    }

    static void check(List<StringRow> rows, ContentValidator.Mode mode, Problems problems) {
        for (StringRow row : rows) {
            if (row.en.isEmpty()) {
                problems.error(row.where(Voice.ENGLISH), "is empty. Every line has its English.");
            }
            boolean englishOnly = Families.ENGLISH_ONLY.contains(row.family());
            for (Voice voice : new Voice[] {Voice.TANGLISH, Voice.HINGLISH}) {
                boolean empty = row.text(voice).isEmpty();
                if (englishOnly && !empty) {
                    problems.error(row.where(voice), "is filled in, but " + row.family() + "_ lines are the game’s own"
                            + " words, English in every voice (F13). Leave the tanglish and hinglish cells empty.");
                } else if (!englishOnly && empty) {
                    String message = "is missing. A character’s line needs all three voices (F13 AC1).";
                    if (mode == ContentValidator.Mode.RELEASE) {
                        problems.error(row.where(voice), message + " A release build stops here.");
                    } else {
                        problems.warning(row.where(voice), message + " This debug build shows the English.");
                    }
                }
            }
        }
    }
}
