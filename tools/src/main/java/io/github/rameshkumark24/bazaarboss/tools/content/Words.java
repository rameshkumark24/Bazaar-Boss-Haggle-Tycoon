package io.github.rameshkumark24.bazaarboss.tools.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A line split into words for matching: letters and digits, with apostrophes kept inside a word ("don’t"),
 * lowercased with {@code Locale.ROOT} (DV-1). Matching whole words is what lets "betel box" and the Tamil
 * "sattai" through while "bet" and "satta" are stopped (CL-4).
 */
final class Words {

    private Words() {
    }

    static List<String> of(String text) {
        String folded = text.replace('’', '\'').replace('‘', '\'').toLowerCase(Locale.ROOT);
        List<String> words = new ArrayList<>();
        StringBuilder word = new StringBuilder();
        for (int i = 0; i < folded.length(); ) {
            int c = folded.codePointAt(i);
            if (Character.isLetterOrDigit(c) || c == '\'') {
                word.appendCodePoint(c);
            } else {
                add(words, word);
            }
            i += Character.charCount(c);
        }
        add(words, word);
        return words;
    }

    /** Where {@code phrase} starts in {@code words}, every time it does. */
    static List<Integer> find(List<String> words, List<String> phrase) {
        List<Integer> starts = new ArrayList<>();
        if (phrase.isEmpty()) {
            return starts;
        }
        for (int start = 0; start + phrase.size() <= words.size(); start++) {
            if (words.subList(start, start + phrase.size()).equals(phrase)) {
                starts.add(start);
            }
        }
        return starts;
    }

    private static void add(List<String> words, StringBuilder word) {
        int from = 0;
        int to = word.length();
        while (from < to && word.charAt(from) == '\'') {
            from++;
        }
        while (to > from && word.charAt(to - 1) == '\'') {
            to--;
        }
        if (from < to) {
            words.add(word.substring(from, to));
        }
        word.setLength(0);
    }
}
