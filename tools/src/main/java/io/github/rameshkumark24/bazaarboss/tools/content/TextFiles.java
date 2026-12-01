package io.github.rameshkumark24.bazaarboss.tools.content;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The owner's text files, read as UTF-8 and nothing else (IN-2). Excel on Windows saves a CSV in the Windows
 * code page unless told otherwise, and ₹ comes out as "?": so a file that isn't UTF-8 stops the build, at the
 * first bad byte, instead of being guessed at. A byte-order mark in front is dropped.
 */
final class TextFiles {

    private TextFiles() {
    }

    /** The text, or null if it isn't UTF-8: then the problem says where and how to save it. */
    static String decode(byte[] bytes, String file, Problems problems) {
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        ByteBuffer in = ByteBuffer.wrap(bytes);
        // UTF-8 never decodes to more chars than it has bytes.
        CharBuffer out = CharBuffer.allocate(bytes.length + 1);
        CoderResult result = decoder.decode(in, out, true);
        if (result.isError()) {
            int at = in.position();
            problems.error(file + " line " + lineOf(bytes, at), String.format(Locale.ROOT,
                    "isn’t UTF-8: byte %d (0x%02X) can’t be read. In Excel, save it again with Save As and the"
                            + " type “CSV UTF-8 (Comma delimited)”.", at, bytes[at] & 0xFF));
            return null;
        }
        decoder.flush(out);
        out.flip();
        String text = out.toString();
        return text.startsWith("\uFEFF") ? text.substring(1) : text;
    }

    /** The lines of a list file: one entry each, without blank lines or # comments. */
    static List<String> entries(String text) {
        if (text == null) {
            return Collections.emptyList();
        }
        List<String> entries = new ArrayList<>();
        for (String line : text.split("\r?\n|\r", -1)) {
            String entry = line.trim();
            if (!entry.isEmpty() && !entry.startsWith("#")) {
                entries.add(entry);
            }
        }
        return entries;
    }

    private static int lineOf(byte[] bytes, int offset) {
        int line = 1;
        for (int i = 0; i < offset; i++) {
            if (bytes[i] == '\n') {
                line++;
            }
        }
        return line;
    }
}
