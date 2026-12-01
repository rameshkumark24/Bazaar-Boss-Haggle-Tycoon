package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.ArrayList;
import java.util.List;

/**
 * PRD §9's Never lists, in content/banned/ (CR2, DR24). {@code never.txt} holds what no line may say, in any
 * voice, dialogue included: gambling words and their Tanglish and Hinglish equivalents. {@code
 * not-in-menus.txt} holds what only a character may say: money-game words, claims, pressure, and DESIGN §7's
 * "Oops" and "Successfully". An entry is a word or phrase, matched whole and in any case, so "betel box"
 * passes where "bet" doesn't (CL-4). {@code allowed.txt} is the short, reviewed list of phrases that may hold
 * a banned word, such as the deal card's "Game money. No real money."
 */
final class BannedWords {

    static final String NEVER = "never.txt";
    static final String NOT_IN_MENUS = "not-in-menus.txt";
    static final String ALLOWED = "allowed.txt";

    private final List<List<String>> never = new ArrayList<>();
    private final List<List<String>> notInMenus = new ArrayList<>();
    private final List<List<String>> allowed = new ArrayList<>();

    BannedWords(List<String> never, List<String> notInMenus, List<String> allowed) {
        for (String entry : never) {
            this.never.add(Words.of(entry));
        }
        for (String entry : notInMenus) {
            this.notInMenus.add(Words.of(entry));
        }
        for (String entry : allowed) {
            this.allowed.add(Words.of(entry));
        }
    }

    void check(List<StringRow> rows, Problems problems) {
        for (StringRow row : rows) {
            for (Voice voice : Voice.values()) {
                String text = row.text(voice);
                if (text.isEmpty()) {
                    continue;
                }
                List<String> words = Words.of(text);
                boolean[] excused = excused(words);
                report(row, voice, words, excused, never, NEVER, "No line may say it, in any voice (CR2).", problems);
                if (!row.spoken()) {
                    report(row, voice, words, excused, notInMenus, NOT_IN_MENUS, "Only a character may say it: a"
                            + " line a character says has a note starting “Spoken”.", problems);
                }
            }
        }
    }

    /** Which words sit inside an allowed phrase. */
    private boolean[] excused(List<String> words) {
        boolean[] excused = new boolean[words.size()];
        for (List<String> phrase : allowed) {
            for (int start : Words.find(words, phrase)) {
                for (int i = start; i < start + phrase.size(); i++) {
                    excused[i] = true;
                }
            }
        }
        return excused;
    }

    private static void report(StringRow row, Voice voice, List<String> words, boolean[] excused,
            List<List<String>> banned, String file, String why, Problems problems) {
        for (List<String> phrase : banned) {
            for (int start : Words.find(words, phrase)) {
                boolean allowed = true;
                for (int i = start; i < start + phrase.size(); i++) {
                    allowed &= excused[i];
                }
                if (!allowed) {
                    problems.error(row.where(voice), "says “" + String.join(" ", phrase) + "”, which banned/" + file
                            + " lists. " + why);
                }
            }
        }
    }
}
