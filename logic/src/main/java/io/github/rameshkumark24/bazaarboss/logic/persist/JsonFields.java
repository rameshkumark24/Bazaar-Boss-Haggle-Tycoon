package io.github.rameshkumark24.bazaarboss.logic.persist;

import com.badlogic.gdx.utils.JsonValue;
import java.util.ArrayList;
import java.util.List;

/**
 * One JSON object of the save, read strictly (SV-1). It must hold exactly the keys named: a missing key, an
 * unknown one or a repeated one is a damaged save, never a default. So a field renamed on disk fails loudly
 * instead of coming back as 0.
 */
final class JsonFields {

    private final JsonValue object;
    private final String where;

    private JsonFields(JsonValue object, String where) {
        this.object = object;
        this.where = where;
    }

    static JsonFields of(JsonValue value, String where, String... keys) throws SaveFormatException {
        if (value == null || !value.isObject()) {
            throw new SaveFormatException(where + " isn't an object");
        }
        for (String key : keys) {
            if (value.get(key) == null) {
                throw new SaveFormatException(where + " has no \"" + key + "\"");
            }
        }
        for (JsonValue child = value.child(); child != null; child = child.next()) {
            if (!named(keys, child.name())) {
                throw new SaveFormatException(where + " has an unknown \"" + child.name() + "\"");
            }
        }
        if (value.size != keys.length) {
            throw new SaveFormatException(where + " repeats a key");
        }
        return new JsonFields(value, where);
    }

    String where(String key) {
        return where + "." + key;
    }

    long longValue(String key) throws SaveFormatException {
        JsonValue value = object.get(key);
        if (!value.isLong()) {
            throw new SaveFormatException(where(key) + " isn't a whole number");
        }
        return value.asLong();
    }

    int intValue(String key) throws SaveFormatException {
        return checkedInt(longValue(key), where(key));
    }

    /** A whole number that must fit an int: refused when it doesn't, never wrapped into another number. */
    /** A list of text, such as an item's clue ids; anything else in it is refused. */
    static List<String> strings(JsonValue list, String where) throws SaveFormatException {
        List<String> strings = new ArrayList<>();
        for (JsonValue value = list.child(); value != null; value = value.next()) {
            if (!value.isString()) {
                throw new SaveFormatException(where + " holds something that isn't text");
            }
            strings.add(value.asString());
        }
        return strings;
    }

    static int checkedInt(long value, String where) throws SaveFormatException {
        if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            throw new SaveFormatException(where + " is out of range");
        }
        return (int) value;
    }

    Long nullableLong(String key) throws SaveFormatException {
        return object.get(key).isNull() ? null : longValue(key);
    }

    boolean bool(String key) throws SaveFormatException {
        JsonValue value = object.get(key);
        if (!value.isBoolean()) {
            throw new SaveFormatException(where(key) + " isn't true or false");
        }
        return value.asBoolean();
    }

    String string(String key) throws SaveFormatException {
        JsonValue value = object.get(key);
        if (!value.isString()) {
            throw new SaveFormatException(where(key) + " isn't text");
        }
        return value.asString();
    }

    String nullableString(String key) throws SaveFormatException {
        return object.get(key).isNull() ? null : string(key);
    }

    JsonValue array(String key) throws SaveFormatException {
        JsonValue value = object.get(key);
        if (!value.isArray()) {
            throw new SaveFormatException(where(key) + " isn't a list");
        }
        return value;
    }

    JsonValue object(String key) throws SaveFormatException {
        JsonValue value = object.get(key);
        if (!value.isObject()) {
            throw new SaveFormatException(where(key) + " isn't an object");
        }
        return value;
    }

    /** The object, or null when the save holds null. */
    JsonValue nullableObject(String key) throws SaveFormatException {
        return object.get(key).isNull() ? null : object(key);
    }

    /** A field whose feature this build doesn't have yet: it must be null. */
    void requireNull(String key, String arrivesWith) throws SaveFormatException {
        if (!object.get(key).isNull()) {
            throw new SaveFormatException(where(key) + " holds something this build can't read yet: " + arrivesWith);
        }
    }

    /** A list or map whose feature this build doesn't have yet: it must be empty. */
    void requireEmpty(String key, String arrivesWith) throws SaveFormatException {
        JsonValue value = object.get(key);
        if (!(value.isArray() || value.isObject()) || value.size != 0) {
            throw new SaveFormatException(where(key) + " holds something this build can't read yet: " + arrivesWith);
        }
    }

    private static boolean named(String[] keys, String name) {
        for (String key : keys) {
            if (key.equals(name)) {
                return true;
            }
        }
        return false;
    }
}
