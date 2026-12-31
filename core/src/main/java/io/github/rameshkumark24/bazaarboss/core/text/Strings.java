package io.github.rameshkumark24.bazaarboss.core.text;

import com.badlogic.gdx.Gdx;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.kernel.Check;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import io.github.rameshkumark24.bazaarboss.logic.persist.ContentPackReader;
import java.util.Collections;
import java.util.Map;

/**
 * Every word on screen, by line ID (LLD §5), from content/strings.csv as tools:buildContent wrote it to
 * assets/strings. Only the chosen voice and English are loaded (TRD §12). A line the voice lacks is the
 * English one: that's how the game's own words, English in every voice (F13), appear, and how a debug build
 * shows a character's line not yet written in the voice. A release build can't lack one (the validator).
 * The UI's own IDs are in {@link UiLine}; the rules' are in logic's LineId. A line about the customer is a .m
 * and .f pair, and the screen gets the customer's row from the view ({@code aboutCustomer}), never handling a gender.
 * Placeholders: {price} (₹ and Indian grouping), {n} (a count, or a signed change), {item}, {percent}, and
 * {total} (a count, beside {n}).
 */
public final class Strings {

    /** How many condition words there are: ui_condition_1, the worst, to ui_condition_5 (F2; Phase 12a). */
    public static final int CONDITIONS = 5;

    private static Voice voice = Voice.ENGLISH;
    private static Map<String, String> english = Collections.emptyMap();
    private static Map<String, String> chosen = Collections.emptyMap();

    private Strings() {
    }

    /** Loads English and this voice from assets/strings, on the render thread. */
    public static void load(Voice next) {
        Map<String, String> englishLines = read(Voice.ENGLISH);
        use(next, englishLines, next == Voice.ENGLISH ? englishLines : read(next));
    }

    /** These tables from now on: the build's, or a test's. */
    public static void use(Voice next, Map<String, String> englishLines, Map<String, String> voiceLines) {
        voice = next;
        english = englishLines;
        chosen = voiceLines;
    }

    public static Voice voice() {
        return voice;
    }

    /** The line in the chosen voice, or in English if the voice lacks it, placeholders still in. */
    public static String text(String id) {
        String text = chosen.get(id);
        if (text == null) {
            text = english.get(id);
        }
        Check.state(text != null, "no line " + id + " in strings.csv");
        return text;
    }

    /** The line with {price} filled: ₹ and Indian grouping (TRD §4.2). */
    public static String price(String id, long rupees) {
        return fill(text(id), "price", IndianNumberFormat.rupees(rupees));
    }

    /** "+₹80 profit", or "−₹50 loss" with a true minus sign: money never goes without its word (DESIGN §2.3). */
    public static String profit(long profit) {
        return profit < 0 ? price(UiLine.LOSS, -profit) : price(UiLine.PROFIT, profit);
    }

    /** The line with {n} filled. */
    public static String count(String id, long n) {
        return fill(text(id), "n", Long.toString(n));
    }

    /** A count of items in words that fit one or more: "Scrap 1 item", "Scrap 3 items" (Phase 18). */
    public static String items(String oneId, String someId, long n) {
        return n == 1 ? text(oneId) : count(someId, n);
    }

    /** The line with {n} filled as a change: "+1", or "−3" with a true minus sign (DESIGN §2.7). */
    public static String signed(String id, long n) {
        return fill(text(id), "n", (n < 0 ? IndianNumberFormat.MINUS : "+") + Math.abs(n));
    }

    /** The quick-offer chip's label, "−10%": a true minus sign (U+2212), never a hyphen (DESIGN §2.7). */
    public static String quick(int percent) {
        String signed = (percent < 0 ? IndianNumberFormat.MINUS : "+") + Math.abs(percent);
        return fill(text(UiLine.QUICK), "percent", signed);
    }

    /** An item's condition in words, 1 the worst to {@link #CONDITIONS} the best: "Good condition". */
    public static String condition(int condition) {
        Check.arg(condition >= 1 && condition <= CONDITIONS, "a condition is 1 to " + CONDITIONS + ": " + condition);
        return text("ui_condition_" + condition);
    }

    /** A clue's kind in words, from its id: "weight" is "Weight" (F4 AC1; Phase 15). */
    public static String clueKind(String kindId) {
        return text("ui_clue_" + kindId);
    }

    /** A choice's name in Settings, from its id: a voice's, "tanglish" is "Tanglish", or a text size's (F16). */
    public static String choice(String choiceId) {
        return text("ui_choice_" + choiceId);
    }

    /**
     * The voice picker's sample, in this voice whichever is chosen (F1 AC1). It reads that voice's table for its one
     * line: only on the first launch, before a voice is chosen.
     */
    public static String sample(Voice in) {
        String line = read(in).get(UiLine.VOICE_SAMPLE);
        return line == null ? english.get(UiLine.VOICE_SAMPLE) : line;
    }

    /** The line with {rival} filled: the rival's name, from its name line (Phase 17). */
    public static String rival(String id, String rivalNameLineId) {
        return fill(text(id), "rival", text(rivalNameLineId));
    }

    /** Someone's words after their name, "Murugan: “₹550. Write it down.”", where no face says whose they are (Phase 27). */
    public static String said(String speakerNameLineId, String words) {
        return text(speakerNameLineId) + ": “" + words + "”";
    }

    /** "Found 3 of 40 items" (F4 AC4; Phase 15). */
    public static String found(int found, int of) {
        return of(UiLine.FOUND, found, of);
    }

    /** The line with {n} and {total} filled. */
    public static String of(String id, long n, long total) {
        return fill(count(id, n), "total", Long.toString(total));
    }

    /** "Godown: 12 of 60", the stall's way in (Phase 18). */
    public static String godown(int held, int limit) {
        return fill(count(UiLine.GODOWN_HOLDS, held), "total", Integer.toString(limit));
    }

    /** "12 of 60 items", or, with no room left, "60 of 60 items: full" (F9; HE-8; Phase 18). */
    public static String held(int held, int limit, boolean full) {
        return fill(count(full ? UiLine.HELD_FULL : UiLine.HELD, held), "total", Integer.toString(limit));
    }

    public static String fill(String text, String placeholder, String value) {
        return text.replace("{" + placeholder + "}", value);
    }

    /** assets/strings/&lt;voice&gt;.json, which tools:buildContent wrote. */
    private static Map<String, String> read(Voice table) {
        return ContentPackReader.readBuiltStrings(Gdx.files.internal("strings/" + table.id() + ".json").readString("UTF-8"));
    }
}
