package io.github.rameshkumark24.bazaarboss.tools.fonts;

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
 * The fonts' SHA-256 pins (Phase 6, decision C): {@code content/fonts/SHA256SUMS}, in sha256sum's format. Every
 * font file must be pinned and match its pin, so a swapped or damaged font can't reach an atlas.
 */
final class Pins {

    private static final Pattern LINE = Pattern.compile("([0-9a-f]{64}) [ *](\\S+)");

    private Pins() {
    }

    /** Fails unless every .ttf in the folder is pinned in SHA256SUMS and matches its pin. */
    static void check(Path folder) throws IOException {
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
        try (DirectoryStream<Path> fonts = Files.newDirectoryStream(folder, "*.ttf")) {
            for (Path font : fonts) {
                String name = font.getFileName().toString();
                String pin = pins.get(name);
                if (pin == null) {
                    throw new IOException(name + " has no SHA-256 pin in SHA256SUMS");
                }
                String actual = sha256(Files.readAllBytes(font));
                if (!actual.equals(pin)) {
                    throw new IOException(name + " doesn't match its pin: SHA-256 " + actual + ", pinned " + pin);
                }
            }
        }
    }

    static String sha256(byte[] bytes) {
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
