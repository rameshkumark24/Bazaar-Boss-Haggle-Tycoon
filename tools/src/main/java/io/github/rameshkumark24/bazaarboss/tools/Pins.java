package io.github.rameshkumark24.bazaarboss.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The SHA-256 pins of the files that came from elsewhere, the fonts (Phase 6, decision C) and the sounds (Phase 23):
 * a {@code SHA256SUMS} beside them, in sha256sum's format. Every one must be pinned and match its pin, so a swapped
 * or damaged file can't reach the app.
 */
public final class Pins {

    private static final Pattern LINE = Pattern.compile("([0-9a-f]{64}) [ *](\\S+)");

    private Pins() {
    }

    /** Fails unless every file with this ending (".ttf") is pinned in the folder's SHA256SUMS and matches its pin. */
    public static void check(Path folder, String ending) throws IOException {
        Map<String, String> pins = new TreeMap<>();
        for (String line : Files.readAllLines(folder.resolve("SHA256SUMS"), StandardCharsets.US_ASCII)) {
            if (line.trim().isEmpty()) {
                continue;
            }
            Matcher m = LINE.matcher(line.trim());
            if (!m.matches()) {
                throw new IOException("SHA256SUMS has a line that isn't \"<sha-256> <file>\": " + line);
            }
            pins.put(m.group(2), m.group(1));
        }
        try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*" + ending)) {
            for (Path file : files) {
                String name = file.getFileName().toString();
                String pin = pins.get(name);
                if (pin == null) {
                    throw new IOException(name + " has no SHA-256 pin in SHA256SUMS");
                }
                String actual = sha256(Files.readAllBytes(file));
                if (!actual.equals(pin)) {
                    throw new IOException(name + " doesn't match its pin: SHA-256 " + actual + ", pinned " + pin);
                }
            }
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) {
                hex.append(Character.forDigit((b >> 4) & 0xf, 16)).append(Character.forDigit(b & 0xf, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("every JVM has SHA-256", e);
        }
    }
}
