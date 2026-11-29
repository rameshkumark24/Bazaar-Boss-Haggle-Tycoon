package io.github.rameshkumark24.bazaarboss.logic.persist;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.SerializationException;
import io.github.rameshkumark24.bazaarboss.logic.game.GameState;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

/**
 * The save file's bytes (TRD §4.5): a header line, {@code BBSAVE <crc32-hex> <byteLength>}, then the JSON. The
 * header lets a damaged file be refused before it's parsed. Pure: bytes in, bytes out, no files (LLD §3.3).
 */
public final class SaveCodec {

    /** The three numbers a launch checks before it reads anything else (TRD §4.10). */
    public static final class Versions {
        private final int formatVersion;
        private final int writtenBy;
        private final int contentVersion;

        Versions(int formatVersion, int writtenBy, int contentVersion) {
            this.formatVersion = formatVersion;
            this.writtenBy = writtenBy;
            this.contentVersion = contentVersion;
        }

        public int formatVersion() {
            return formatVersion;
        }

        public int writtenBy() {
            return writtenBy;
        }

        public int contentVersion() {
            return contentVersion;
        }
    }

    public byte[] encode(GameState state) {
        byte[] json = StateWriter.write(state).getBytes(StandardCharsets.UTF_8);
        String header = SaveFormat.MAGIC + " " + crcHex(json, 0, json.length) + " " + json.length + "\n";
        byte[] head = header.getBytes(StandardCharsets.US_ASCII);
        byte[] document = new byte[head.length + json.length];
        System.arraycopy(head, 0, document, 0, head.length);
        System.arraycopy(json, 0, document, head.length, json.length);
        return document;
    }

    public GameState decode(byte[] document) throws SaveFormatException {
        return StateReader.read(parse(document));
    }

    /** The versions, read without the strict checks: a newer format may hold keys this build doesn't know. */
    public Versions versions(byte[] document) throws SaveFormatException {
        JsonValue root = parse(document);
        if (!root.isObject()) {
            throw new SaveFormatException("the save isn't an object");
        }
        return new Versions(version(root, "formatVersion"), version(root, "writtenBy"), version(root, "contentVersion"));
    }

    private static int version(JsonValue root, String key) throws SaveFormatException {
        JsonValue value = root.get(key);
        if (value == null || !value.isLong() || value.asLong() < 0 || value.asLong() > Integer.MAX_VALUE) {
            throw new SaveFormatException("the save's " + key + " is missing or isn't a version number");
        }
        return (int) value.asLong();
    }

    /** The header checked (the length, then the CRC), and the JSON parsed. */
    private static JsonValue parse(byte[] document) throws SaveFormatException {
        int newline = -1;
        for (int i = 0; i < document.length && i < 64; i++) {
            if (document[i] == '\n') {
                newline = i;
                break;
            }
        }
        if (newline < 0) {
            throw new SaveFormatException("no header line: it isn't a save");
        }
        String[] header = new String(document, 0, newline, StandardCharsets.US_ASCII).split(" ", -1);
        if (header.length != 3 || !header[0].equals(SaveFormat.MAGIC) || !header[1].matches("[0-9a-f]{8}")
                || !header[2].matches("[0-9]{1,9}")) {
            throw new SaveFormatException("the header isn't BBSAVE <crc32-hex> <byteLength>");
        }
        int length = Integer.parseInt(header[2]);
        int start = newline + 1;
        if (document.length - start != length) {
            throw new SaveFormatException("the header says " + length + " bytes, but " + (document.length - start)
                    + " follow it: the file is cut short or padded");
        }
        if (!crcHex(document, start, length).equals(header[1])) {
            throw new SaveFormatException("the CRC doesn't match: the bytes changed after they were written");
        }
        try {
            return new JsonReader().parse(new String(document, start, length, StandardCharsets.UTF_8));
        } catch (SerializationException e) {
            throw new SaveFormatException("the JSON doesn't parse: " + e.getMessage(), e);
        }
    }

    private static String crcHex(byte[] bytes, int offset, int length) {
        CRC32 crc = new CRC32();
        crc.update(bytes, offset, length);
        String hex = Long.toHexString(crc.getValue());
        return "00000000".substring(hex.length()) + hex;
    }
}
